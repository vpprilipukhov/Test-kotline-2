package ru.sberbank.pdzcheck.dto.prpa

/**
 * Опция сотрудника для выпадающего списка на форме.
 *
 * Три поля, отображаемые в Select на фронтенде:
 *   - id     — технический идентификатор сотрудника
 *   - idOrg  — идентификатор организации (территориальный банк / подразделение)
 *   - name   — ФИО сотрудника для отображения
 *
 * TODO: В реальном приложении данные берутся из сервиса оргструктуры
 *       (OrgStructureService / @sber-uvz/orgstructure).
 *       Сейчас возвращается mock-список из PrpaController.
 */
data class EmployeeDto(
    val id: Long,
    val idOrg: String,
    val name: String
)
