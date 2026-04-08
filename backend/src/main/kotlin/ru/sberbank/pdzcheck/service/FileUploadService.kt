package ru.sberbank.pdzcheck.service

import org.apache.poi.ss.usermodel.WorkbookFactory
import org.babyfish.jimmer.sql.kt.KSqlClient
import org.babyfish.jimmer.sql.kt.ast.expression.eq
import org.babyfish.jimmer.sql.kt.ast.expression.and
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import ru.sberbank.pdzcheck.dto.LeadDto
import ru.sberbank.pdzcheck.entity.*
import java.time.LocalDateTime

/**
 * Сервис загрузки файлов.
 *
 * Отвечает за:
 * 1. Приём Excel-файла от пользователя
 * 2. Парсинг файла с помощью Apache POI
 * 3. Создание лида (Lead) в базе данных
 * 4. Создание/поиск записей PdzDzo для каждой строки файла
 * 5. Создание пустых отчётов PdzDzoReport (будут заполнены сервисом проверки)
 *
 * Формат загружаемого файла (3 столбца):
 * | ИНН | Наименование дебитора | Наименование ДЗО |
 *
 * Первая строка — заголовок, данные начинаются со второй строки.
 */
@Service
class FileUploadService(
    private val sql: KSqlClient
) {

    /**
     * Загружает Excel-файл, парсит его и создаёт записи в базе данных.
     *
     * @param file — загруженный Excel-файл (.xlsx)
     * @return id созданного лида для дальнейшей обработки
     *
     * Алгоритм:
     * 1. Открываем файл через Apache POI
     * 2. Создаём запись Lead (лид) в БД
     * 3. Для каждой строки файла (начиная со 2-й):
     *    a. Извлекаем ИНН, наименование дебитора, наименование ДЗО
     *    b. Ищем существующую запись PdzDzo по уникальному ключу (ИНН + дебитор + ДЗО)
     *    c. Если не найдена — создаём новую
     *    d. Создаём PdzDzoReport со ссылками на PdzDzo и Lead (статусы пока пустые)
     */
    fun uploadFile(file: MultipartFile): Long {
        // --- Шаг 1: Парсинг Excel-файла ---
        val rows = parseExcelFile(file)

        // --- Шаг 2: Создание лида ---
        val lead = sql.entities.save(Lead {
            fileName = file.originalFilename ?: "unknown.xlsx"
            uploadedAt = LocalDateTime.now()
        }).modifiedEntity

        // --- Шаг 3: Обработка каждой строки файла ---
        for (row in rows) {
            // Шаг 3a: Ищем существующую запись PdzDzo по уникальной комбинации трёх полей
            val existingPdzDzo = findPdzDzo(row.inn, row.debtorName, row.dzoName)

            // Шаг 3b: Если не нашли — создаём новую запись PdzDzo
            val pdzDzo = existingPdzDzo ?: sql.entities.save(PdzDzo {
                inn = row.inn
                debtorName = row.debtorName
                dzoName = row.dzoName
            }).modifiedEntity

            // Шаг 3c: Создаём пустой отчёт PdzDzoReport — будет заполнен после проверки
            // Используем явные FK-поля pdzDzoId и leadId (через @IdView)
            // вместо присвоения целых объектов-ассоциаций
            sql.entities.save(PdzDzoReport {
                pdzDzoId = pdzDzo.id           // Явный FK на PdzDzo
                leadId = lead.id               // Явный FK на Lead
                checkDate = LocalDateTime.now()
                bankruptcy = false             // Будет обновлено сервисом проверки
                liquidation = false            // Будет обновлено сервисом проверки
                exclusionInitiated = false     // Будет обновлено сервисом проверки
                lastMessage = null             // Будет заполнено сервисом проверки
            })
        }

        return lead.id
    }

    /**
     * Получить список всех лидов (для отображения в таблице на фронте).
     *
     * Возвращает LeadDto с информацией о количестве записей и статусе обработки.
     * Лид считается обработанным, если у ВСЕХ его отчётов заполнено поле lastMessage.
     */
    fun getLeads(): List<LeadDto> {
        // Загружаем лиды вместе со связанными отчётами (жадная загрузка)
        val leads = sql.createQuery(Lead::class) {
            select(table)
        }.execute()

        return leads.map { lead ->
            // Для каждого лида загружаем отчёты отдельным запросом
            val reports = sql.createQuery(PdzDzoReport::class) {
                where(table.leadId eq lead.id)
                select(table)
            }.execute()

            LeadDto(
                id = lead.id,
                fileName = lead.fileName,
                uploadedAt = lead.uploadedAt,
                recordCount = reports.size,
                // Лид обработан, если есть отчёты и у всех заполнен lastMessage
                processed = reports.isNotEmpty() && reports.all { it.lastMessage != null }
            )
        }
    }

    /**
     * Парсинг Excel-файла с помощью Apache POI.
     *
     * Ожидаемый формат (3 столбца):
     * Строка 1 (заголовок): ИНН | Наименование дебитора | Наименование ДЗО
     * Строка 2+: данные
     *
     * @param file — загруженный MultipartFile
     * @return список распарсенных строк
     */
    private fun parseExcelFile(file: MultipartFile): List<ParsedRow> {
        val result = mutableListOf<ParsedRow>()

        // Открываем Excel-файл через Apache POI WorkbookFactory
        // WorkbookFactory автоматически определяет формат (.xls или .xlsx)
        file.inputStream.use { inputStream ->
            val workbook = WorkbookFactory.create(inputStream)

            // Берём первый лист (Sheet) — файл всегда в едином формате
            val sheet = workbook.getSheetAt(0)

            // Перебираем строки, начиная с 1-й (пропускаем заголовок в строке 0)
            for (rowIndex in 1..sheet.lastRowNum) {
                val row = sheet.getRow(rowIndex) ?: continue

                // Извлекаем значения из трёх ячеек
                val inn = getCellValueAsString(row.getCell(0)).trim()
                val debtorName = getCellValueAsString(row.getCell(1)).trim()
                val dzoName = getCellValueAsString(row.getCell(2)).trim()

                // Пропускаем пустые строки (все три поля пустые)
                if (inn.isBlank() && debtorName.isBlank() && dzoName.isBlank()) continue

                result.add(ParsedRow(inn, debtorName, dzoName))
            }

            workbook.close()
        }

        return result
    }

    /**
     * Безопасное извлечение строкового значения из ячейки Excel.
     *
     * Apache POI может хранить значения в разных типах (STRING, NUMERIC, BLANK и т.д.).
     * Этот метод приводит любой тип к строке.
     * Особенно важно для ИНН — если он записан как число, нужно убрать дробную часть.
     */
    private fun getCellValueAsString(cell: org.apache.poi.ss.usermodel.Cell?): String {
        if (cell == null) return ""
        return when (cell.cellType) {
            org.apache.poi.ss.usermodel.CellType.STRING -> cell.stringCellValue
            // ИНН может быть записан как число — убираем ".0" в конце
            org.apache.poi.ss.usermodel.CellType.NUMERIC -> {
                val numValue = cell.numericCellValue
                if (numValue == numValue.toLong().toDouble()) {
                    numValue.toLong().toString()
                } else {
                    numValue.toString()
                }
            }
            org.apache.poi.ss.usermodel.CellType.BOOLEAN -> cell.booleanCellValue.toString()
            org.apache.poi.ss.usermodel.CellType.BLANK -> ""
            else -> ""
        }
    }

    /**
     * Поиск существующей записи PdzDzo по уникальной комбинации трёх полей.
     *
     * Если запись с такой комбинацией ИНН + дебитор + ДЗО уже существует в базе,
     * возвращаем её (новый отчёт будет привязан к существующей записи).
     * Если не существует — возвращаем null (будет создана новая).
     */
    private fun findPdzDzo(inn: String, debtorName: String, dzoName: String): PdzDzo? {
        return sql.createQuery(PdzDzo::class) {
            where(
                and(
                    table.inn eq inn,
                    table.debtorName eq debtorName,
                    table.dzoName eq dzoName
                )
            )
            select(table)
        }.execute().firstOrNull()
    }

    /** Вспомогательный класс для хранения распарсенной строки Excel */
    private data class ParsedRow(
        val inn: String,
        val debtorName: String,
        val dzoName: String
    )
}
