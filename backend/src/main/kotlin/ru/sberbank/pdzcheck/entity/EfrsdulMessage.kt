package ru.sberbank.pdzcheck.entity

import org.babyfish.jimmer.sql.*
import java.time.LocalDateTime

/**
 * Сущность "Сообщение ЕФРСДЮЛ" — эмуляция данных из внешнего фасада.
 *
 * В реальной системе эти данные приходили бы из внешнего API ЕФРСДЮЛ.
 * Здесь мы храним их локально для эмуляции и тестирования.
 *
 * Каждое сообщение привязано к ИНН организации и имеет тип события
 * (ссылка на справочник EfrsdulEvent по полю event_type -> message_type).
 *
 * При поиске мы ищем самое ПОСЛЕДНЕЕ сообщение по ИНН,
 * тип которого совпадает с отслеживаемыми кодами в справочнике.
 */
@Entity
@Table(name = "efrsdul_message")
interface EfrsdulMessage {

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
     * Тип события — ссылка на справочник ЕФРСДЮЛ.
     * Значение должно совпадать с efrsdul_event.message_type.
     */
    @Column(name = "event_type")
    val eventType: String

    /** Дата и время публикации сообщения */
    @Column(name = "message_date")
    val messageDate: LocalDateTime

    /** Полный текст сообщения */
    @Column(name = "message_text")
    val messageText: String?
}
