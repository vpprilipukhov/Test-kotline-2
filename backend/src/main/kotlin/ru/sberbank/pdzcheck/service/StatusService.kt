package ru.sberbank.pdzcheck.service

import org.babyfish.jimmer.sql.kt.KSqlClient
import org.babyfish.jimmer.sql.kt.ast.expression.eq
import org.springframework.stereotype.Service
import ru.sberbank.pdzcheck.entity.*
import java.time.LocalDateTime

/**
 * Сервис выставления статусов записям ПДЗ.
 *
 * Вызывается ОТДЕЛЬНО после того, как лид создан и записи загружены.
 * Проходит по всем отчётам (PdzDzoReport) указанного лида и для каждого:
 * 1. Получает ИНН из связанной записи PdzDzo
 * 2. Вызывает EfrsbEfrsdulSearchService для поиска сообщений по ИНН
 * 3. Обновляет PdzDzoReport с результатами проверки
 *
 * Этот сервис можно вызвать повторно — он перезапишет результаты проверки.
 * Это полезно, если данные в ЕФРСБ/ЕФРСДЮЛ обновились.
 */
@Service
class StatusService(
    private val sql: KSqlClient,
    private val searchService: EfrsbEfrsdulSearchService
) {

    /**
     * Выполняет проверку всех записей указанного лида.
     *
     * @param leadId — идентификатор лида, для которого нужно провести проверку
     *
     * Алгоритм:
     * 1. Загружаем все отчёты (PdzDzoReport) для указанного лида
     * 2. Для каждого отчёта:
     *    a. Загружаем связанную запись PdzDzo (чтобы получить ИНН)
     *    b. Вызываем поиск по ЕФРСБ и ЕФРСДЮЛ по этому ИНН
     *    c. Обновляем отчёт с результатами проверки
     */
    fun processLead(leadId: Long) {
        // --- Шаг 1: Получаем все отчёты для указанного лида ---
        // Благодаря @IdView в PdzDzoReport, поле leadId доступно как обычное свойство таблицы
        val reports = sql.createQuery(PdzDzoReport::class) {
            where(table.leadId eq leadId)
            select(table)
        }.execute()

        // --- Шаг 2: Обрабатываем каждый отчёт ---
        for (report in reports) {
            // Шаг 2a: Загружаем связанную PdzDzo, используя явный FK report.pdzDzoId
            // Благодаря @IdView("pdzDzo") мы обращаемся к FK напрямую без загрузки всей сущности
            val pdzDzo = sql.createQuery(PdzDzo::class) {
                where(table.id eq report.pdzDzoId)
                select(table)
            }.execute().firstOrNull() ?: continue

            // Шаг 2b: Выполняем поиск по ЕФРСБ и ЕФРСДЮЛ
            val checkResult = searchService.checkByInn(pdzDzo.inn)

            // Шаг 2c: Обновляем отчёт с результатами проверки
            // Используем явные FK-поля pdzDzoId и leadId вместо создания объектов-ассоциаций
            sql.entities.save(PdzDzoReport {
                id = report.id                               // Обновляем существующую запись
                pdzDzoId = report.pdzDzoId                   // Явный FK на PdzDzo
                this.leadId = leadId                         // Явный FK на Lead
                checkDate = LocalDateTime.now()              // Обновляем дату проверки
                bankruptcy = checkResult.bankruptcy          // Результат проверки на банкротство
                liquidation = checkResult.liquidation        // Результат проверки на ликвидацию
                exclusionInitiated = checkResult.exclusionInitiated  // Результат проверки на исключение
                lastMessage = checkResult.lastMessage        // Текст последнего сообщения
            })
        }
    }
}
