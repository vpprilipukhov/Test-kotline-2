package ru.sberbank.pdzcheck.service

import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.babyfish.jimmer.sql.kt.KSqlClient
import org.babyfish.jimmer.sql.kt.ast.expression.eq
import org.springframework.stereotype.Service
import ru.sberbank.pdzcheck.entity.*
import java.io.ByteArrayOutputStream

/**
 * Сервис выгрузки (экспорта) файла с результатами проверки.
 *
 * Формирует Excel-файл (.xlsx) с результатами проверки для указанного лида.
 * Формат выходного файла (8 столбцов):
 *
 * | Дата проверки | ИНН | Наименование дебитора | Наименование ДЗО |
 * | банкротство   | ликвидация | инициировано исключение | Последнее сообщение |
 *
 * Значения банкротства/ликвидации/исключения — true/false.
 */
@Service
class FileExportService(
    private val sql: KSqlClient
) {

    /**
     * Генерирует Excel-файл с результатами проверки для указанного лида.
     *
     * @param leadId — идентификатор лида
     * @return массив байт готового .xlsx файла (для отправки через HTTP)
     *
     * Алгоритм:
     * 1. Загружаем все отчёты (PdzDzoReport) для указанного лида
     * 2. Для каждого отчёта загружаем связанную PdzDzo (ИНН, дебитор, ДЗО)
     * 3. Формируем Excel-файл: заголовок + данные
     * 4. Возвращаем файл как массив байт
     */
    fun exportToExcel(leadId: Long): ByteArray {
        // --- Шаг 1: Загружаем отчёты для лида ---
        // Используем tuple-select, чтобы получить отчёт и id связанной PdzDzo одним запросом
        val reportRows = sql.createQuery(PdzDzoReport::class) {
            where(table.leadId eq leadId)
            select(table, table.pdzDzoId)
        }.execute()

        // --- Шаг 2: Создаём новый Excel-файл ---
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Результаты проверки")

        // --- Шаг 3: Создаём заголовок (первая строка) ---
        val headerRow = sheet.createRow(0)
        val headers = listOf(
            "Дата проверки",
            "ИНН",
            "Наименование дебитора",
            "Наименование ДЗО",
            "банкротство",
            "ликвидация",
            "инициировано исключение",
            "Последнее сообщение"
        )

        // Устанавливаем жирный шрифт для заголовков
        val headerStyle = workbook.createCellStyle()
        val font = workbook.createFont()
        font.bold = true
        headerStyle.setFont(font)

        for ((index, header) in headers.withIndex()) {
            val cell = headerRow.createCell(index)
            cell.setCellValue(header)
            cell.cellStyle = headerStyle
        }

        // --- Шаг 4: Заполняем данные ---
        for ((rowIndex, pair) in reportRows.withIndex()) {
            val (report, pdzDzoId) = pair
            val dataRow = sheet.createRow(rowIndex + 1) // +1 потому что строка 0 — заголовок

            // Загружаем связанную PdzDzo для получения ИНН, дебитора, ДЗО
            val pdzDzo = sql.createQuery(PdzDzo::class) {
                where(table.id eq pdzDzoId)
                select(table)
            }.execute().firstOrNull()

            // Заполняем ячейки
            dataRow.createCell(0).setCellValue(report.checkDate.toString())       // Дата проверки
            dataRow.createCell(1).setCellValue(pdzDzo?.inn ?: "")                 // ИНН
            dataRow.createCell(2).setCellValue(pdzDzo?.debtorName ?: "")          // Наименование дебитора
            dataRow.createCell(3).setCellValue(pdzDzo?.dzoName ?: "")             // Наименование ДЗО
            dataRow.createCell(4).setCellValue(report.bankruptcy.toString())       // банкротство (true/false)
            dataRow.createCell(5).setCellValue(report.liquidation.toString())      // ликвидация (true/false)
            dataRow.createCell(6).setCellValue(report.exclusionInitiated.toString()) // исключение (true/false)
            dataRow.createCell(7).setCellValue(report.lastMessage ?: "")          // Последнее сообщение
        }

        // --- Шаг 5: Авторазмер столбцов для красоты ---
        for (i in headers.indices) {
            sheet.autoSizeColumn(i)
        }

        // --- Шаг 6: Записываем в массив байт ---
        val outputStream = ByteArrayOutputStream()
        workbook.write(outputStream)
        workbook.close()

        return outputStream.toByteArray()
    }
}
