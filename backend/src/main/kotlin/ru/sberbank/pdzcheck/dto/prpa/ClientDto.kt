package ru.sberbank.pdzcheck.dto.prpa

/**
 * Опция клиента для выпадающего списка на форме.
 *
 * Три поля, отображаемые в Select на фронтенде:
 *   - id   — техническое поле, передаётся при сохранении
 *   - name — наименование для отображения
 *   - inn  — ИНН для отображения / поиска
 *
 * TODO: В реальном приложении данные берутся из внешнего фасада клиентов
 *       (например, clientFacadeV2 из оргструктуры).
 *       Сейчас возвращается mock-список из PrpaController.
 */
data class ClientDto(
    val id: Long,
    val name: String,
    val inn: String
)
