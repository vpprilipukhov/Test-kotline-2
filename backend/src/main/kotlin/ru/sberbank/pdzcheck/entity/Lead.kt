package ru.sberbank.pdzcheck.entity

import org.babyfish.jimmer.sql.*
import java.time.LocalDateTime

/**
 * Сущность "Лид" — представляет факт загрузки Excel-файла пользователем.
 *
 * Каждый раз, когда пользователь загружает файл с данными ПДЗ,
 * создаётся одна запись Lead. Лид является корневой сущностью,
 * к которой привязываются все результаты проверки (PdzDzoReport).
 *
 * Связи:
 * - Один Lead содержит много PdzDzoReport (1:M) — результаты проверки строк файла
 */
@Entity
@Table(name = "lead")
interface Lead {

    /** Уникальный идентификатор лида (автоинкремент) */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long

    /** Имя загруженного файла (например: "контрагенты_март_2025.xlsx") */
    @Column(name = "file_name")
    val fileName: String

    /** Дата и время загрузки файла */
    @Column(name = "uploaded_at")
    val uploadedAt: LocalDateTime

    /**
     * Список отчётов (результатов проверки), связанных с этим лидом.
     * Каждая строка из загруженного файла порождает один PdzDzoReport.
     */
    @OneToMany(mappedBy = "lead")
    val reports: List<PdzDzoReport>
}
