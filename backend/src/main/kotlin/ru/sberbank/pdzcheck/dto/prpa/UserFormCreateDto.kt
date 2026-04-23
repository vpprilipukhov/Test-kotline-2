package ru.sberbank.pdzcheck.dto.prpa

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

/**
 * Запрос на создание записи пользовательской формы.
 *
 * Приходит с фронтенда при отправке формы пользователем.
 * Валидация: division, dueDate, commentUser — обязательны (последние три поля формы).
 *
 * После сохранения в той же транзакции выполняется:
 *   - поиск лидера (номинально)
 *   - создание задачи (номинально)
 */
data class UserFormCreateDto(

    /** Дата, указанная пользователем в форме */
    val formDate: LocalDate?,

    // ─── Клиент ──────────────────────────────────────────────────────────────

    /** ID клиента из справочника */
    val clientId: Long?,

    /** Наименование клиента */
    val clientName: String?,

    /** ИНН клиента */
    val clientInn: String?,

    // ─── Сотрудник ───────────────────────────────────────────────────────────

    /** ID сотрудника */
    val employeeId: Long?,

    /** ID организации сотрудника */
    val employeeIdOrg: String?,

    /** ФИО / наименование сотрудника */
    val employeeName: String?,

    // ─── Последние три поля — обязательны ────────────────────────────────────

    /**
     * Подразделение: PRPA, CUZ, PSIP.
     * Обязательное поле (валидация на фронтенде и бэкенде).
     */
    @field:NotBlank(message = "Подразделение обязательно для заполнения")
    val division: String?,

    /**
     * Срок выполнения (дедлайн).
     * Обязательное поле (валидация на фронтенде и бэкенде).
     */
    @field:NotNull(message = "Срок обязателен для заполнения")
    val dueDate: LocalDate?,

    /**
     * Комментарий пользователя.
     * Обязательное поле (валидация на фронтенде и бэкенде).
     */
    @field:NotBlank(message = "Комментарий обязателен для заполнения")
    val commentUser: String?
)
