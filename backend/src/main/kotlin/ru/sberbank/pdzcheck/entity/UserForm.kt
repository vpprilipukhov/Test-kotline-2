package ru.sberbank.pdzcheck.entity

import org.babyfish.jimmer.sql.*
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Подразделение пользователя.
 *
 * Значения: PRPA (ПРПА), CUZ (ЦУЗ), PSIP (ПСИП).
 * Хранится в БД как строка — конвертация делается в сервисном слое.
 */
enum class Division {
    PRPA,
    CUZ,
    PSIP
}

/**
 * Сущность "Форма пользователя" (модуль ПРПА/ЦУЗ/ПСИП).
 *
 * Логически принадлежит схеме pcp_prpa_task.
 * Два этапа заполнения:
 *   1. Пользователь создаёт запись (form_date, client_*, employee_*,
 *      division, due_date, comment_user).
 *   2. Лидер дополняет запись (comment_leader, clarification, attribute_composition)
 *      через PUT /api/pcp-prpa/user-form/{id}/leader.
 *
 * Поле value — резервное, доступно для расширения.
 */
@Entity
@Table(name = "user_form")
interface UserForm {

    /** Уникальный идентификатор записи (автоинкремент) */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long

    /** Дата, заполняемая пользователем */
    @Column(name = "form_date")
    val formDate: LocalDate

    // ─── Поля клиента ────────────────────────────────────────────────────────

    @Column(name = "client_id")
    val clientId: Long

    @Column(name = "client_name")
    val clientName: String

    @Column(name = "client_inn")
    val clientInn: String

    // ─── Поля сотрудника ─────────────────────────────────────────────────────

    @Column(name = "employee_id")
    val employeeId: Long

    @Column(name = "employee_id_org")
    val employeeIdOrg: String

    @Column(name = "employee_name")
    val employeeName: String

    // ─── Подразделение ───────────────────────────────────────────────────────

    /**
     * Подразделение: PRPA (ПРПА), CUZ (ЦУЗ), PSIP (ПСИП).
     * Хранится как строка — валидация через Division.valueOf() в сервисе.
     */
    @Column(name = "division")
    val division: String

    // ─── Сроки ───────────────────────────────────────────────────────────────

    @Column(name = "due_date")
    val dueDate: LocalDate

    // ─── Комментарии ─────────────────────────────────────────────────────────

    /** Комментарий пользователя (заполняется при создании, обязателен) */
    @Column(name = "comment_user")
    val commentUser: String?

    /** Комментарий лидера (null до второго этапа) */
    @Column(name = "comment_leader")
    val commentLeader: String?

    // ─── Резервное поле ──────────────────────────────────────────────────────

    /** Резервное поле; "value" зарезервировано в H2, используем extra_value */
    @Column(name = "extra_value")
    val value: String?

    // ─── Поля второго этапа (лидер) ──────────────────────────────────────────

    /** Уточнение от лидера (null до второго этапа) */
    @Column(name = "clarification")
    val clarification: String?

    /** Атрибутный состав от лидера (null до второго этапа) */
    @Column(name = "attribute_composition")
    val attributeComposition: String?

    /** Дата и время создания записи */
    @Column(name = "created_at")
    val createdAt: LocalDateTime
}
