package ru.sberbank.pdzcheck.entity

import org.babyfish.jimmer.sql.*

/**
 * Сущность "ПДЗ ДЗО" — уникальная комбинация ИНН + Дебитор + ДЗО.
 *
 * Представляет собой единицу данных из загружаемого Excel-файла.
 * Уникальность определяется сочетанием ВСЕХ трёх полей (inn, debtorName, dzoName).
 *
 * Если одна и та же комбинация встречается в разных загрузках (лидах),
 * используется та же запись PdzDzo, но для неё создаётся НОВЫЙ PdzDzoReport.
 * Таким образом, мы храним историю всех проверок для каждой уникальной комбинации.
 *
 * Связи:
 * - Одна PdzDzo имеет много PdzDzoReport (1:M) — история проверок
 */
@Entity
@Table(name = "pdz_dzo")
interface PdzDzo {

    /** Уникальный идентификатор записи (автоинкремент) */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long

    /** ИНН дебитора — основной идентификатор для поиска в ЕФРСБ/ЕФРСДЮЛ */
    val inn: String

    /** Наименование дебитора (как указано в загруженном файле) */
    @Column(name = "debtor_name")
    val debtorName: String

    /** Наименование ДЗО (дочернее/зависимое общество) */
    @Column(name = "dzo_name")
    val dzoName: String

    /**
     * Список всех отчётов (проверок) для этой комбинации ИНН+Дебитор+ДЗО.
     * Позволяет отследить историю проверок одного контрагента.
     */
    @OneToMany(mappedBy = "pdzDzo")
    val reports: List<PdzDzoReport>
}
