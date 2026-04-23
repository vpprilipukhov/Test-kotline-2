package ru.sberbank.pdzcheck.dto.prpa

import ru.sberbank.pdzcheck.entity.UserForm
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Ответ API с полными данными записи user_form.
 *
 * Содержит все поля — как заполненные пользователем (этап 1),
 * так и лидером (этап 2, могут быть null до заполнения).
 *
 * Используется в GET /api/pcp-prpa/user-form/{id}.
 */
data class UserFormResponseDto(

    val id: Long,

    /** Дата из формы пользователя */
    val formDate: LocalDate,

    // ─── Клиент ──────────────────────────────────────────────────────────────
    val clientId: Long,
    val clientName: String,
    val clientInn: String,

    // ─── Сотрудник ───────────────────────────────────────────────────────────
    val employeeId: Long,
    val employeeIdOrg: String,
    val employeeName: String,

    /** Подразделение в виде строки: PRPA, CUZ, PSIP */
    val division: String,

    /** Срок выполнения */
    val dueDate: LocalDate,

    // ─── Комментарии ─────────────────────────────────────────────────────────

    /** Комментарий пользователя (этап 1) */
    val commentUser: String?,

    /** Комментарий лидера (этап 2, null до заполнения) */
    val commentLeader: String?,

    /** Резервное поле */
    val value: String?,

    // ─── Поля лидера (этап 2) ────────────────────────────────────────────────

    /** Уточнение от лидера (null до заполнения) */
    val clarification: String?,

    /** Атрибутный состав от лидера (null до заполнения) */
    val attributeComposition: String?,

    /** Дата и время создания записи */
    val createdAt: LocalDateTime
) {
    companion object {
        /**
         * Конвертирует Jimmer-сущность в DTO ответа.
         * Используется в сервисе запросов для маппинга данных.
         */
        fun from(entity: UserForm): UserFormResponseDto = UserFormResponseDto(
            id = entity.id,
            formDate = entity.formDate,
            clientId = entity.clientId,
            clientName = entity.clientName,
            clientInn = entity.clientInn,
            employeeId = entity.employeeId,
            employeeIdOrg = entity.employeeIdOrg,
            employeeName = entity.employeeName,
            division = entity.division.name,
            dueDate = entity.dueDate,
            commentUser = entity.commentUser,
            commentLeader = entity.commentLeader,
            value = entity.value,
            clarification = entity.clarification,
            attributeComposition = entity.attributeComposition,
            createdAt = entity.createdAt
        )
    }
}
