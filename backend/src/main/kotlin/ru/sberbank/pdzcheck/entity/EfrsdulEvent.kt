package ru.sberbank.pdzcheck.entity

import org.babyfish.jimmer.sql.*

/**
 * Сущность "Тип события ЕФРСДЮЛ" — справочник типов сообщений.
 *
 * ЕФРСДЮЛ (Единый федеральный реестр юридически значимых сведений) —
 * содержит информацию о юридически значимых фактах деятельности юрлиц.
 *
 * Эта таблица является КОНСТАНТНОЙ — заполняется один раз при развёртывании.
 * Определяет, какие типы сообщений мы отслеживаем и что они означают:
 * - Банкротство (bankruptcy)
 * - Ликвидация (liquidation)
 * - Исключение из ЕГРЮЛ (exclusion)
 *
 * Пример: тип "BANKRUPTCY_OPEN" означает "Открытие процедуры банкротства"
 * и имеет флаг bankruptcy = true.
 */
@Entity
@Table(name = "efrsdul_event")
interface EfrsdulEvent {

    /** Уникальный идентификатор записи справочника */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long

    /** Тип (код) сообщения ЕФРСДЮЛ, например: "BANKRUPTCY_OPEN" */
    @Column(name = "message_type")
    @Key
    val messageType: String

    /** Человекочитаемое описание типа сообщения */
    val description: String

    /** Означает ли данный тип сообщения банкротство */
    val bankruptcy: Boolean

    /** Означает ли данный тип сообщения ликвидацию */
    val liquidation: Boolean

    /** Означает ли данный тип сообщения исключение из ЕГРЮЛ */
    val exclusion: Boolean
}
