package ru.sberbank.pdzcheck.dto.prpa

import java.time.LocalDate

/**
 * Запрос на создание записи пользовательской формы.
 *
 * Приходит с фронтенда при отправке формы пользователем.
 *
 * Обязательные поля (последние три поля формы):
 *   - division     — подразделение (PRPA / CUZ / PSIP)
 *   - dueDate      — срок выполнения
 *   - commentUser  — комментарий пользователя
 *
 * Валидация выполняется в UserFormCommandService через require/requireNotNull,
 * а также на фронтенде через useForm({ validate: ... }).
 */
data class UserFormCreateDto(

    /** Дата, указанная пользователем в форме */
    val formDate: LocalDate?,

    // ─── Клиент ──────────────────────────────────────────────────────────────

    val clientId: Long?,
    val clientName: String?,
    val clientInn: String?,

    // ─── Сотрудник ───────────────────────────────────────────────────────────

    val employeeId: Long?,
    val employeeIdOrg: String?,
    val employeeName: String?,

    // ─── Последние три поля — обязательны ────────────────────────────────────

    /**
     * Подразделение: PRPA, CUZ, PSIP.
     * Валидируется через Division.valueOf() в сервисе.
     */
    val division: String?,

    /** Срок выполнения (дедлайн) */
    val dueDate: LocalDate?,

    /** Комментарий пользователя */
    val commentUser: String?
)
