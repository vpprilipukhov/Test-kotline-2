package ru.sberbank.pdzcheck.entity

import org.babyfish.jimmer.sql.*
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Подразделение пользователя.
 *
 * В БД хранится как строка (стратегия NAME), а не порядковый номер.
 * Это важно для читаемости данных в таблице и устойчивости к изменению порядка.
 *
 * PRPA  → ПРПА
 * CUZ   → ЦУЗ
 * PSIP  → ПСИП
 */
enum class Division {
    PRPA,
    CUZ,
    PSIP
}

/**
 * Сущность "Форма пользователя" в схеме pcp_prpa_task.
 *
 * Два этапа заполнения:
 *   1. Пользователь создаёт запись через форму (form_date, client_*, employee_*,
 *      division, due_date, comment_user).
 *   2. Лидер дополняет запись (comment_leader, clarification, attribute_composition)
 *      через отдельный эндпоинт PUT /api/pcp-prpa/user-form/{id}/leader.
 *
 * Поле value — резервное, доступно для расширения без миграции схемы.
 */
@Entity
@Table(name = "user_form", schema = "pcp_prpa_task")
interface UserForm {

    /** Уникальный идентификатор записи (автоинкремент) */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long

    /** Дата, заполняемая пользователем в форме */
    @Column(name = "form_date")
    val formDate: LocalDate

    // ─── Поля клиента ────────────────────────────────────────────────────────

    /** ID клиента из справочника */
    @Column(name = "client_id")
    val clientId: Long

    /** Наименование клиента */
    @Column(name = "client_name")
    val clientName: String

    /** ИНН клиента */
    @Column(name = "client_inn")
    val clientInn: String

    // ─── Поля сотрудника ─────────────────────────────────────────────────────

    /** ID сотрудника из справочника оргструктуры */
    @Column(name = "employee_id")
    val employeeId: Long

    /** ID организации сотрудника */
    @Column(name = "employee_id_org")
    val employeeIdOrg: String

    /** ФИО или наименование сотрудника */
    @Column(name = "employee_name")
    val employeeName: String

    // ─── Подразделение ───────────────────────────────────────────────────────

    /**
     * Подразделение: PRPA (ПРПА), CUZ (ЦУЗ), PSIP (ПСИП).
     *
     * Хранится в БД как строка (NAME стратегия), чтобы не зависеть
     * от порядка объявления enum-значений.
     */
    @Column(name = "division")
    @EnumType(EnumType.Strategy.NAME)
    val division: Division

    // ─── Сроки ───────────────────────────────────────────────────────────────

    /** Срок выполнения (дедлайн), выбранный пользователем */
    @Column(name = "due_date")
    val dueDate: LocalDate

    // ─── Комментарии ─────────────────────────────────────────────────────────

    /** Комментарий пользователя (заполняется при создании записи, обязателен) */
    @Column(name = "comment_user")
    val commentUser: String?

    /**
     * Комментарий лидера.
     * Null при создании записи — заполняется лидером на втором этапе.
     */
    @Column(name = "comment_leader")
    val commentLeader: String?

    // ─── Резервное поле ──────────────────────────────────────────────────────

    /**
     * Резервное поле для любых дополнительных данных.
     * Оставлено для расширения без изменения схемы.
     */
    @Column(name = "value")
    val value: String?

    // ─── Поля второго этапа (заполняются лидером) ────────────────────────────

    /**
     * Уточнение — дополнительная информация от лидера.
     * Null до момента заполнения лидером.
     */
    @Column(name = "clarification")
    val clarification: String?

    /**
     * Атрибутный состав — структурированные атрибуты, вносимые лидером.
     * Null до момента заполнения лидером.
     */
    @Column(name = "attribute_composition")
    val attributeComposition: String?

    /** Дата и время создания записи (устанавливается автоматически) */
    @Column(name = "created_at")
    val createdAt: LocalDateTime
}
