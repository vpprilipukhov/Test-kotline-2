package ru.sberbank.pdzcheck.dto

import java.time.LocalDateTime

/**
 * DTO для отображения лида в списке на фронтенде.
 *
 * Содержит основную информацию о загрузке файла:
 * - id — для идентификации при скачивании отчёта
 * - fileName — имя загруженного файла
 * - uploadedAt — когда был загружен
 * - recordCount — сколько записей было в файле (для информативности)
 * - processed — была ли проведена проверка (все отчёты заполнены)
 */
data class LeadDto(
    val id: Long,
    val fileName: String,
    val uploadedAt: LocalDateTime,
    val recordCount: Int,
    val processed: Boolean
)
