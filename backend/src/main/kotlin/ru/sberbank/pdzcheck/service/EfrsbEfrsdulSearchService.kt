package ru.sberbank.pdzcheck.service

import org.babyfish.jimmer.sql.kt.KSqlClient
import org.babyfish.jimmer.sql.kt.ast.expression.eq
import org.babyfish.jimmer.sql.kt.ast.expression.desc
import org.springframework.stereotype.Service
import ru.sberbank.pdzcheck.dto.CheckResultDto
import ru.sberbank.pdzcheck.entity.*

/**
 * Сервис поиска по ЕФРСБ и ЕФРСДЮЛ.
 *
 * Отвечает за:
 * 1. Поиск сообщений в таблице efrsb_message по ИНН
 * 2. Поиск сообщений в таблице efrsdul_message по ИНН
 * 3. Определение, какие коды/типы событий соответствуют каким флагам
 * 4. Агрегацию результатов из обоих реестров
 *
 * Логика поиска:
 * - Ищем САМОЕ ПОСЛЕДНЕЕ сообщение (по дате) для каждого типа события
 * - Если сообщение найдено — смотрим в справочник, что означает этот код/тип
 * - Проставляем соответствующие флаги (банкротство, ликвидация, исключение)
 * - Если сообщений нет — все флаги = false, последнее сообщение = "Сообщение не найдено"
 */
@Service
class EfrsbEfrsdulSearchService(
    private val sql: KSqlClient
) {

    /**
     * Выполняет полную проверку ИНН по обоим реестрам (ЕФРСБ + ЕФРСДЮЛ).
     *
     * @param inn — ИНН организации для проверки
     * @return CheckResultDto с агрегированными результатами из обоих реестров
     *
     * Алгоритм:
     * 1. Загружаем справочники событий (какие коды за что отвечают)
     * 2. Ищем сообщения в ЕФРСБ по ИНН
     * 3. Ищем сообщения в ЕФРСДЮЛ по ИНН
     * 4. Для каждого найденного сообщения проверяем его код в справочнике
     * 5. Агрегируем результаты: если хотя бы одно сообщение говорит о банкротстве — bankruptcy = true
     */
    fun checkByInn(inn: String): CheckResultDto {
        // --- Шаг 1: Загружаем справочники событий ---
        val efrsbEvents = loadEfrsbEvents()         // Справочник кодов ЕФРСБ
        val efrsdulEvents = loadEfrsdulEvents()      // Справочник типов ЕФРСДЮЛ

        // --- Шаг 2: Поиск сообщений в ЕФРСБ по ИНН ---
        val efrsbMessages = findEfrsbMessagesByInn(inn)

        // --- Шаг 3: Поиск сообщений в ЕФРСДЮЛ по ИНН ---
        val efrsdulMessages = findEfrsdulMessagesByInn(inn)

        // --- Шаг 4: Анализ результатов ЕФРСБ ---
        // Ищем, есть ли среди найденных сообщений ЕФРСБ те, что означают банкротство
        var bankruptcyFromEfrsb = false
        for (msg in efrsbMessages) {
            val event = efrsbEvents[msg.eventCode]
            if (event != null && event.bankruptcy) {
                bankruptcyFromEfrsb = true
                break  // Достаточно одного совпадения
            }
        }

        // --- Шаг 5: Анализ результатов ЕФРСДЮЛ ---
        // Ищем, есть ли среди найденных сообщений ЕФРСДЮЛ те, что означают
        // банкротство, ликвидацию или исключение
        var bankruptcyFromEfrsdul = false
        var liquidation = false
        var exclusion = false
        for (msg in efrsdulMessages) {
            val event = efrsdulEvents[msg.eventType]
            if (event != null) {
                if (event.bankruptcy) bankruptcyFromEfrsdul = true
                if (event.liquidation) liquidation = true
                if (event.exclusion) exclusion = true
            }
        }

        // --- Шаг 6: Определяем последнее сообщение ---
        // Берём самое свежее сообщение из обоих реестров
        val lastMessage = findLastMessage(efrsbMessages, efrsdulMessages)

        // --- Шаг 7: Формируем результат ---
        // Банкротство = true, если найдено хотя бы в одном из реестров
        return CheckResultDto(
            bankruptcy = bankruptcyFromEfrsb || bankruptcyFromEfrsdul,
            liquidation = liquidation,
            exclusionInitiated = exclusion,
            lastMessage = lastMessage
        )
    }

    /**
     * Загружает справочник ЕФРСБ в виде Map (код -> событие).
     * Это позволяет быстро определить, что означает каждый код сообщения.
     */
    private fun loadEfrsbEvents(): Map<String, EfrsbEvent> {
        return sql.createQuery(EfrsbEvent::class) {
            select(table)
        }.execute().associateBy { it.code }
    }

    /**
     * Загружает справочник ЕФРСДЮЛ в виде Map (тип -> событие).
     * Это позволяет быстро определить, что означает каждый тип сообщения.
     */
    private fun loadEfrsdulEvents(): Map<String, EfrsdulEvent> {
        return sql.createQuery(EfrsdulEvent::class) {
            select(table)
        }.execute().associateBy { it.messageType }
    }

    /**
     * Поиск сообщений ЕФРСБ по ИНН, отсортированных по дате (новые сначала).
     *
     * @param inn — ИНН для поиска
     * @return список сообщений ЕФРСБ, отсортированных от новых к старым
     */
    private fun findEfrsbMessagesByInn(inn: String): List<EfrsbMessage> {
        return sql.createQuery(EfrsbMessage::class) {
            where(table.inn eq inn)
            orderBy(table.messageDate.desc())
            select(table)
        }.execute()
    }

    /**
     * Поиск сообщений ЕФРСДЮЛ по ИНН, отсортированных по дате (новые сначала).
     *
     * @param inn — ИНН для поиска
     * @return список сообщений ЕФРСДЮЛ, отсортированных от новых к старым
     */
    private fun findEfrsdulMessagesByInn(inn: String): List<EfrsdulMessage> {
        return sql.createQuery(EfrsdulMessage::class) {
            where(table.inn eq inn)
            orderBy(table.messageDate.desc())
            select(table)
        }.execute()
    }

    /**
     * Определяет текст самого последнего сообщения из обоих реестров.
     *
     * Сравнивает даты самых свежих сообщений из ЕФРСБ и ЕФРСДЮЛ
     * и возвращает текст более нового. Если сообщений нет — "Сообщение не найдено".
     */
    private fun findLastMessage(
        efrsbMessages: List<EfrsbMessage>,
        efrsdulMessages: List<EfrsdulMessage>
    ): String {
        // Берём первое сообщение из каждого списка (они уже отсортированы по дате DESC)
        val lastEfrsb = efrsbMessages.firstOrNull()
        val lastEfrsdul = efrsdulMessages.firstOrNull()

        // Если нет сообщений ни в одном реестре
        if (lastEfrsb == null && lastEfrsdul == null) {
            return "Сообщение не найдено"
        }

        // Если есть только ЕФРСБ
        if (lastEfrsdul == null) {
            return "[ЕФРСБ] ${lastEfrsb!!.messageText ?: "Без текста"}"
        }

        // Если есть только ЕФРСДЮЛ
        if (lastEfrsb == null) {
            return "[ЕФРСДЮЛ] ${lastEfrsdul.messageText ?: "Без текста"}"
        }

        // Если есть оба — возвращаем более свежее
        return if (lastEfrsb.messageDate.isAfter(lastEfrsdul.messageDate)) {
            "[ЕФРСБ] ${lastEfrsb.messageText ?: "Без текста"}"
        } else {
            "[ЕФРСДЮЛ] ${lastEfrsdul.messageText ?: "Без текста"}"
        }
    }
}
