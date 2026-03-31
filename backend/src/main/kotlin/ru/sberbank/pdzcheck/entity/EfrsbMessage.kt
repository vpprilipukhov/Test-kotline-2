package ru.sberbank.pdzcheck.entity

import org.babyfish.jimmer.sql.*
import java.time.LocalDateTime

/**
 * Сущность "Сообщение ЕФРСБ" — эмуляция данных из внешнего фасада.
 *
 * В реальной системе эти данные приходили бы из внешнего API ЕФРСБ.
 * Здесь мы храним их локально для эмуляции и тестирования.
 *
 * Каждое сообщение привязано к ИНН организации и имеет код события
 * (ссылка на справочник EfrsbEvent по полю event_code -> code).
 *
 * При поиске мы ищем самое ПОСЛЕДНЕЕ сообщение по ИНН,
 * код которого совпадает с отслеживаемыми кодами в справочнике.
 */
@Entity
@Table(name = "efrsb_message")
interface EfrsbMessage {

    /** Уникальный идентификатор сообщения */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long

    /** ИНН организации, к которой относится сообщение */
    val inn: String

    /** Наименование дебитора (может отличаться от нашей записи) */
    @Column(name = "debtor_name")
    val debtorName: String?

    /**
     * Код события — ссылка на справочник ЕФРСБ.
     * Значение должно совпадать с efrsb_event.code.
     */
    @Column(name = "event_code")
    val eventCode: String

    /** Дата и время публикации сообщения */
    @Column(name = "message_date")
    val messageDate: LocalDateTime

    /** Полный текст сообщения */
    @Column(name = "message_text")
    val messageText: String?
}
