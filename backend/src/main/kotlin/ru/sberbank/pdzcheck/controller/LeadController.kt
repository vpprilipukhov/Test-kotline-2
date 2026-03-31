package ru.sberbank.pdzcheck.controller

import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import ru.sberbank.pdzcheck.dto.LeadDto
import ru.sberbank.pdzcheck.service.FileExportService
import ru.sberbank.pdzcheck.service.FileUploadService
import ru.sberbank.pdzcheck.service.StatusService

/**
 * REST-контроллер для работы с лидами (загрузками файлов).
 *
 * Предоставляет API для фронтенда:
 * - POST /api/leads/upload     — загрузка Excel-файла
 * - GET  /api/leads            — получение списка всех лидов
 * - POST /api/leads/{id}/check — запуск проверки по ЕФРСБ/ЕФРСДЮЛ
 * - GET  /api/leads/{id}/export — скачивание Excel с результатами проверки
 *
 * Все эндпоинты доступны по префиксу /api/leads.
 */
@RestController
@RequestMapping("/api/leads")
class LeadController(
    private val fileUploadService: FileUploadService,
    private val statusService: StatusService,
    private val fileExportService: FileExportService
) {

    /**
     * POST /api/leads/upload — Загрузка Excel-файла.
     *
     * Принимает файл формата .xlsx через multipart/form-data.
     * Создаёт лид, парсит строки из файла, создаёт записи PdzDzo и пустые PdzDzoReport.
     * После загрузки автоматически запускает проверку (StatusService).
     *
     * @param file — Excel-файл (.xlsx) с данными ПДЗ
     * @return id созданного лида
     *
     * Пример запроса:
     * curl -X POST -F "file=@data.xlsx" http://localhost:8080/api/leads/upload
     */
    @PostMapping("/upload")
    fun uploadFile(@RequestParam("file") file: MultipartFile): ResponseEntity<Map<String, Any>> {
        // Шаг 1: Загружаем файл и создаём лид с записями
        val leadId = fileUploadService.uploadFile(file)

        // Шаг 2: Автоматически запускаем проверку статусов по ЕФРСБ/ЕФРСДЮЛ
        // Это можно вынести в асинхронный процесс, если данных много
        statusService.processLead(leadId)

        return ResponseEntity.ok(mapOf("leadId" to leadId, "message" to "Файл загружен и проверка выполнена"))
    }

    /**
     * GET /api/leads — Получение списка всех лидов.
     *
     * Возвращает список лидов с информацией:
     * - id, имя файла, дата загрузки, количество записей, статус обработки
     *
     * Используется фронтендом для отображения таблицы лидов.
     */
    @GetMapping
    fun getLeads(): ResponseEntity<List<LeadDto>> {
        val leads = fileUploadService.getLeads()
        return ResponseEntity.ok(leads)
    }

    /**
     * POST /api/leads/{id}/check — Повторный запуск проверки для лида.
     *
     * Позволяет перезапустить проверку, если данные в ЕФРСБ/ЕФРСДЮЛ обновились.
     * Перезаписывает существующие результаты проверки.
     *
     * @param id — идентификатор лида
     */
    @PostMapping("/{id}/check")
    fun checkLead(@PathVariable id: Long): ResponseEntity<Map<String, String>> {
        statusService.processLead(id)
        return ResponseEntity.ok(mapOf("message" to "Проверка выполнена для лида #$id"))
    }

    /**
     * GET /api/leads/{id}/export — Скачивание Excel-файла с результатами проверки.
     *
     * Генерирует .xlsx файл с результатами и отдаёт его как скачиваемый файл.
     * Формат файла: Дата проверки | ИНН | Дебитор | ДЗО | банкротство | ликвидация | исключение | Сообщение
     *
     * @param id — идентификатор лида
     * @return Excel-файл (.xlsx) для скачивания
     *
     * Пример запроса:
     * curl -O http://localhost:8080/api/leads/1/export
     */
    @GetMapping("/{id}/export")
    fun exportLead(@PathVariable id: Long): ResponseEntity<ByteArray> {
        val excelBytes = fileExportService.exportToExcel(id)

        // Формируем HTTP-ответ с заголовками для скачивания файла
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report_lead_${id}.xlsx")
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(excelBytes)
    }
}
