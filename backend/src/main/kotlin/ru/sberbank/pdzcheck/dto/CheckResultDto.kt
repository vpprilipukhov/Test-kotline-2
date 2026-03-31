package ru.sberbank.pdzcheck.dto

/**
 * DTO с результатами поиска сообщений по ИНН в ЕФРСБ и ЕФРСДЮЛ.
 *
 * Используется сервисом проверки статусов для заполнения PdzDzoReport.
 * Агрегирует результаты из обоих реестров:
 * - bankruptcy — найдено ли банкротство (в ЕФРСБ ИЛИ в ЕФРСДЮЛ)
 * - liquidation — найдена ли ликвидация (только в ЕФРСДЮЛ)
 * - exclusionInitiated — найдено ли исключение (только в ЕФРСДЮЛ)
 * - lastMessage — текст самого последнего найденного сообщения
 */
data class CheckResultDto(
    val bankruptcy: Boolean,
    val liquidation: Boolean,
    val exclusionInitiated: Boolean,
    val lastMessage: String?
)
