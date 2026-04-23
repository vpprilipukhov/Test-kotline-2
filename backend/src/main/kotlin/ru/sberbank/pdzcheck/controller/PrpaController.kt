package ru.sberbank.pdzcheck.controller

import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import ru.sberbank.pdzcheck.dto.prpa.*
import ru.sberbank.pdzcheck.service.prpa.UserFormCommandService
import ru.sberbank.pdzcheck.service.prpa.UserFormQueryService

/**
 * REST-контроллер для работы с пользовательскими формами модуля ПРПА.
 *
 * Все эндпоинты по префиксу /api/pcp-prpa.
 *
 * Эндпоинты:
 *   POST /api/pcp-prpa/user-form          — создание записи пользователем
 *   PUT  /api/pcp-prpa/user-form/{id}/leader — дополнение записи лидером
 *   GET  /api/pcp-prpa/user-form/{id}     — получение записи по id
 *   GET  /api/pcp-prpa/clients            — справочник клиентов (mock)
 *   GET  /api/pcp-prpa/employees          — справочник сотрудников (mock)
 *
 * Аутентификация:
 * @PreAuthorize("hasRole('PRPA_USER')") — раскомментировать при подключении Spring Security.
 * Константу роли выделить в PrpaRoles.PRPA_USER = "ROLE_PRPA_USER".
 */
@RestController
@RequestMapping("/api/pcp-prpa")
class PrpaController(
    private val commandService: UserFormCommandService,
    private val queryService: UserFormQueryService
) {

    /**
     * POST /api/pcp-prpa/user-form — Создание записи пользователем.
     *
     * Принимает данные формы, сохраняет в user_form.
     * В той же транзакции выполняет поиск лидера и создание задачи (номинально).
     *
     * Валидация:
     *   - division, dueDate, commentUser — обязательны (@NotBlank/@NotNull на DTO)
     *
     * @param dto данные формы от пользователя
     * @return id созданной записи
     *
     * Пример запроса:
     * POST /api/pcp-prpa/user-form
     * {
     *   "formDate": "2025-04-23",
     *   "clientId": 1, "clientName": "ООО Ромашка", "clientInn": "7707083893",
     *   "employeeId": 10, "employeeIdOrg": "TB-MSK", "employeeName": "Иванов И.И.",
     *   "division": "PRPA",
     *   "dueDate": "2025-05-31",
     *   "commentUser": "Требует срочного рассмотрения"
     * }
     */
    // @PreAuthorize(PrpaRoles.PRPA_USER)
    @PostMapping("/user-form")
    fun submitUserForm(@Valid @RequestBody dto: UserFormCreateDto): ResponseEntity<Map<String, Any>> {
        val id = commandService.submitUserForm(dto)
        return ResponseEntity.ok(mapOf("id" to id, "message" to "Запись создана успешно"))
    }

    /**
     * PUT /api/pcp-prpa/user-form/{id}/leader — Дополнение записи лидером.
     *
     * Лидер получает id записи (например, из задачи TaskManager)
     * и заполняет три поля: уточнение, комментарий, атрибутный состав.
     *
     * @param id  идентификатор записи в user_form
     * @param dto три поля от лидера
     * @return сообщение об успехе или ошибке
     */
    // @PreAuthorize(PrpaRoles.PRPA_LEADER)
    @PutMapping("/user-form/{id}/leader")
    fun updateWithLeaderForm(
        @PathVariable id: Long,
        @RequestBody dto: LeaderFormUpdateDto
    ): ResponseEntity<Map<String, Any>> {
        val updated = commandService.updateWithLeaderForm(id, dto)
        return if (updated > 0) {
            ResponseEntity.ok(mapOf("message" to "Данные лидера сохранены для записи id=$id"))
        } else {
            ResponseEntity.notFound().build()
        }
    }

    /**
     * GET /api/pcp-prpa/user-form/{id} — Получение записи по id.
     *
     * Возвращает все поля user_form: как заполненные пользователем,
     * так и лидером (могут быть null до второго этапа).
     *
     * @param id идентификатор записи
     * @return полные данные записи или 404 если не найдена
     */
    // @PreAuthorize(PrpaRoles.PRPA_USER)
    @GetMapping("/user-form/{id}")
    fun getUserForm(@PathVariable id: Long): ResponseEntity<UserFormResponseDto> {
        val dto = queryService.getById(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(dto)
    }

    /**
     * GET /api/pcp-prpa/clients — Справочник клиентов для Select на форме.
     *
     * Возвращает список клиентов с тремя полями: id, name, inn.
     *
     * TODO: Заменить mock на реальный вызов фасада клиентов
     *       (clientFacadeV2 / ClientPort.findAll()).
     */
    @GetMapping("/clients")
    fun getClients(): ResponseEntity<List<ClientDto>> {
        val mockClients = listOf(
            ClientDto(1L, "ООО «Ромашка»",           "7707083893"),
            ClientDto(2L, "ПАО «Сбербанк»",           "7707083893"),
            ClientDto(3L, "АО «Газпром»",              "7736050003"),
            ClientDto(4L, "ООО «Технологии будущего»", "9999999999"),
            ClientDto(5L, "ЗАО «Инновации»",           "1234567890")
        )
        return ResponseEntity.ok(mockClients)
    }

    /**
     * GET /api/pcp-prpa/employees — Справочник сотрудников для Select на форме.
     *
     * Возвращает список сотрудников с тремя полями: id, idOrg, name.
     *
     * TODO: Заменить mock на реальный вызов сервиса оргструктуры
     *       (OrgStructureService / @sber-uvz/orgstructure).
     */
    @GetMapping("/employees")
    fun getEmployees(): ResponseEntity<List<EmployeeDto>> {
        val mockEmployees = listOf(
            EmployeeDto(10L, "TB-MSK",  "Иванов Иван Иванович"),
            EmployeeDto(11L, "TB-MSK",  "Петрова Мария Сергеевна"),
            EmployeeDto(12L, "TB-SPB",  "Сидоров Алексей Николаевич"),
            EmployeeDto(13L, "TB-EKB",  "Козлова Наталья Дмитриевна"),
            EmployeeDto(14L, "TB-NSK",  "Морозов Дмитрий Александрович")
        )
        return ResponseEntity.ok(mockEmployees)
    }
}
