package ru.sberbank.pdzcheck.service.prpa

import org.babyfish.jimmer.sql.kt.KSqlClient
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.sberbank.pdzcheck.dto.prpa.LeaderFormUpdateDto
import ru.sberbank.pdzcheck.dto.prpa.UserFormCreateDto
import ru.sberbank.pdzcheck.entity.Division
import ru.sberbank.pdzcheck.entity.UserForm
import java.time.LocalDateTime

/**
 * Сервис команд для пользовательской формы (ПРПА).
 *
 * Отвечает за операции записи (CQS — Command side):
 *   - submitUserForm    — создание записи пользователем
 *   - updateWithLeaderForm — дополнение записи лидером
 *
 * Чтение вынесено в UserFormQueryService.
 */
@Service
class UserFormCommandService(
    private val sql: KSqlClient
) {

    private val log = LoggerFactory.getLogger(UserFormCommandService::class.java)

    /**
     * Создаёт запись из пользовательской формы.
     *
     * В одной транзакции:
     *   1. Валидирует обязательные поля (division, dueDate, commentUser)
     *   2. Сохраняет данные в user_form
     *   3. Ищет лидера (номинально)
     *   4. Создаёт задачу для лидера (номинально)
     *
     * @param dto данные, отправленные пользователем
     * @return id созданной записи
     */
    @Transactional
    fun submitUserForm(dto: UserFormCreateDto): Long {
        // Валидация обязательных полей
        requireNotNull(dto.formDate)             { "Дата формы обязательна" }
        requireNotNull(dto.clientId)             { "Клиент не выбран" }
        require(!dto.clientName.isNullOrBlank()) { "Наименование клиента обязательно" }
        require(!dto.clientInn.isNullOrBlank())  { "ИНН клиента обязателен" }
        requireNotNull(dto.employeeId)           { "Сотрудник не выбран" }
        require(!dto.employeeIdOrg.isNullOrBlank()) { "ID организации сотрудника обязателен" }
        require(!dto.employeeName.isNullOrBlank())  { "ФИО сотрудника обязательно" }
        require(!dto.division.isNullOrBlank())   { "Подразделение обязательно" }
        requireNotNull(dto.dueDate)              { "Срок обязателен" }
        require(!dto.commentUser.isNullOrBlank()) { "Комментарий обязателен" }

        // Проверяем что division является допустимым значением enum
        val division = try {
            Division.valueOf(dto.division)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Недопустимое подразделение: ${dto.division}. Допустимые: PRPA, CUZ, PSIP")
        }

        // ── Шаг 1: Сохранение записи ─────────────────────────────────────────

        val saved = sql.entities.save(UserForm {
            formDate           = dto.formDate
            clientId           = dto.clientId
            clientName         = dto.clientName
            clientInn          = dto.clientInn
            employeeId         = dto.employeeId
            employeeIdOrg      = dto.employeeIdOrg
            employeeName       = dto.employeeName
            this.division      = division.name  // Храним как строку
            dueDate            = dto.dueDate
            commentUser        = dto.commentUser
            commentLeader      = null
            value              = null
            clarification      = null
            attributeComposition = null
            createdAt          = LocalDateTime.now()
        }).modifiedEntity

        log.info("UserForm saved: id={}, division={}, employeeId={}",
            saved.id, saved.division, saved.employeeId)

        // ── Шаг 2: Поиск лидера ──────────────────────────────────────────────
        // TODO: Заменить на OrgStructureService.findLeaderByEmployee(employeeId)
        val leader = findLeaderNominal(dto.employeeId)
        log.info("Leader found (nominal): leader={}, formId={}", leader, saved.id)

        // ── Шаг 3: Создание задачи ────────────────────────────────────────────
        // TODO: Подключить TaskManager аналогично NSRTaskType.REASSIGN_LEAD_TASK
        createTaskNominal(saved.id, leader, dto.dueDate.toString())

        return saved.id
    }

    /**
     * Дополняет запись тремя полями лидера.
     *
     * Использует Jimmer partial save: при установке только нужных полей + id
     * Jimmer генерирует UPDATE только для этих полей, остальные остаются без изменений.
     *
     * @param id  id записи user_form
     * @param dto три поля от лидера
     * @return 1 если обновлено, 0 если запись не найдена
     */
    @Transactional
    fun updateWithLeaderForm(id: Long, dto: LeaderFormUpdateDto): Int {
        // Проверяем существование записи перед обновлением
        sql.findById(UserForm::class, id) ?: return 0

        // Partial save: Jimmer включает в UPDATE только явно установленные поля
        sql.entities.save(UserForm {
            this.id              = id
            commentLeader        = dto.commentLeader
            clarification        = dto.clarification
            attributeComposition = dto.attributeComposition
        })

        log.info("LeaderForm applied: formId={}", id)
        return 1
    }

    // ─── Номинальные заглушки ─────────────────────────────────────────────────

    /**
     * Номинальный поиск лидера по ID сотрудника.
     * TODO: Реализовать через OrgStructureService.findLeaderByUserId(employeeId)
     */
    private fun findLeaderNominal(employeeId: Long): String =
        "leader_for_employee_$employeeId"

    /**
     * Номинальное создание задачи для лидера.
     * TODO: Подключить TaskManager.createKt { taskType(PrpaTaskType.REVIEW_FORM) ... }
     */
    private fun createTaskNominal(formId: Long, leader: String, dueDateStr: String) {
        log.info("Task creation (nominal): formId={}, assignee={}, dueDate={}", formId, leader, dueDateStr)
    }
}
