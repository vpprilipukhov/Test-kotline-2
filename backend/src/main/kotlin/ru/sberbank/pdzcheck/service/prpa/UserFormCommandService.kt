package ru.sberbank.pdzcheck.service.prpa

import org.babyfish.jimmer.sql.kt.KSqlClient
import org.babyfish.jimmer.sql.kt.ast.expression.eq
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.sberbank.pdzcheck.dto.prpa.LeaderFormUpdateDto
import ru.sberbank.pdzcheck.dto.prpa.UserFormCreateDto
import ru.sberbank.pdzcheck.entity.*
import java.time.LocalDateTime

/**
 * Сервис команд для пользовательской формы (ПРПА).
 *
 * Отвечает за операции записи:
 *   - создание записи пользователем (submitUserForm)
 *   - дополнение записи лидером (updateWithLeaderForm)
 *
 * Разделение по принципу CQS: этот сервис — только мутации.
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
     * Выполняется в одной транзакции:
     *   1. Сохраняет данные формы в user_form
     *   2. Выполняет поиск лидера (номинально — TODO: подключить оргструктуру)
     *   3. Создаёт задачу для лидера (номинально — TODO: подключить TaskManager)
     *
     * @param dto данные формы, отправленные пользователем
     * @return id созданной записи
     * @throws IllegalArgumentException если обязательные поля не заполнены
     */
    @Transactional
    fun submitUserForm(dto: UserFormCreateDto): Long {
        // Проверяем обязательные поля (дополнительно к Bean Validation)
        requireNotNull(dto.formDate)   { "Дата формы обязательна" }
        requireNotNull(dto.clientId)   { "Клиент не выбран" }
        requireNotNull(dto.clientName) { "Наименование клиента обязательно" }
        requireNotNull(dto.clientInn)  { "ИНН клиента обязателен" }
        requireNotNull(dto.employeeId)   { "Сотрудник не выбран" }
        requireNotNull(dto.employeeIdOrg){ "ID организации сотрудника обязателен" }
        requireNotNull(dto.employeeName) { "Наименование сотрудника обязательно" }
        require(!dto.division.isNullOrBlank()) { "Подразделение обязательно" }
        requireNotNull(dto.dueDate)    { "Срок обязателен" }
        require(!dto.commentUser.isNullOrBlank()) { "Комментарий обязателен" }

        // ── Шаг 1: Сохранение записи ─────────────────────────────────────────

        val saved = sql.entities.save(UserForm {
            formDate        = dto.formDate
            clientId        = dto.clientId
            clientName      = dto.clientName
            clientInn       = dto.clientInn
            employeeId      = dto.employeeId
            employeeIdOrg   = dto.employeeIdOrg
            employeeName    = dto.employeeName
            division        = Division.valueOf(dto.division)
            dueDate         = dto.dueDate
            commentUser     = dto.commentUser
            commentLeader   = null  // заполнит лидер на втором этапе
            value           = null  // резервное поле
            clarification   = null  // заполнит лидер на втором этапе
            attributeComposition = null  // заполнит лидер на втором этапе
            createdAt       = LocalDateTime.now()
        }).modifiedEntity

        log.info("UserForm saved: id={}, division={}, employeeId={}",
            saved.id, saved.division, saved.employeeId)

        // ── Шаг 2: Поиск лидера ──────────────────────────────────────────────
        // TODO: Заменить на реальный вызов OrgStructureService.findLeaderByEmployee(employeeId)
        //       или аналогичного порта. Возвращает login/id лидера для создания задачи.
        val leader = findLeaderNominal(dto.employeeId)
        log.info("Leader found (nominal): leader={}, formId={}", leader, saved.id)

        // ── Шаг 3: Создание задачи ────────────────────────────────────────────
        // TODO: Заменить на реальный вызов TaskManager.createKt { ... }
        //       Аналогично NSRTaskType.REASSIGN_LEAD_TASK в модуле NonStandardRisk.
        createTaskNominal(saved.id, leader, dto.dueDate.toString())

        return saved.id
    }

    /**
     * Дополняет запись тремя полями лидера.
     *
     * Вызывается через PUT /api/pcp-prpa/user-form/{id}/leader.
     * Устанавливает comment_leader, clarification, attribute_composition.
     *
     * @param id   идентификатор записи user_form
     * @param dto  три поля от лидера
     * @return количество обновлённых строк (0 если запись не найдена)
     */
    @Transactional
    fun updateWithLeaderForm(id: Long, dto: LeaderFormUpdateDto): Int {
        val updated = sql.executeUpdate(UserForm::class) {
            set(table.commentLeader, dto.commentLeader)
            set(table.clarification, dto.clarification)
            set(table.attributeComposition, dto.attributeComposition)
            where(table.id eq id)
        }

        if (updated > 0) {
            log.info("LeaderForm applied: formId={}", id)
        } else {
            log.warn("LeaderForm update: record not found, id={}", id)
        }

        return updated
    }

    // ─── Номинальные вспомогательные методы ──────────────────────────────────

    /**
     * Номинальный поиск лидера по ID сотрудника.
     *
     * TODO: Реализовать через порт оргструктуры:
     *   orgStructureService.findLeaderByUserId(employeeId)
     *   или аналогичный метод, возвращающий login лидера.
     */
    private fun findLeaderNominal(employeeId: Long): String {
        // Заглушка — лидер определяется реальной иерархией оргструктуры
        return "leader_for_employee_$employeeId"
    }

    /**
     * Номинальное создание задачи для лидера.
     *
     * TODO: Реализовать через TaskManager аналогично:
     *   taskManager.createKt {
     *       taskType(PrpaTaskType.REVIEW_FORM)
     *       taskKey("PRPA_FORM_${formId}")
     *       assignees(userAssignee(leader))
     *       dueDate(parseInstant(dueDateStr))
     *       ...
     *   }
     */
    private fun createTaskNominal(formId: Long, leader: String, dueDateStr: String) {
        log.info("Task creation (nominal): formId={}, assignee={}, dueDate={}",
            formId, leader, dueDateStr)
    }
}
