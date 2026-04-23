package ru.sberbank.pdzcheck.dto.prpa

/**
 * Запрос на обновление записи лидером (второй этап).
 *
 * Лидер получает id записи из user_form и дополняет её тремя полями.
 * Вызывается через PUT /api/pcp-prpa/user-form/{id}/leader.
 *
 * Все три поля заполняются одновременно в одной транзакции.
 */
data class LeaderFormUpdateDto(

    /**
     * Уточнение — дополнительная информация или правки от лидера.
     * Соответствует колонке clarification в таблице user_form.
     */
    val clarification: String,

    /**
     * Комментарий лидера.
     * Соответствует колонке comment_leader в таблице user_form.
     */
    val commentLeader: String,

    /**
     * Атрибутный состав — структурированные атрибуты, определяемые лидером.
     * Соответствует колонке attribute_composition в таблице user_form.
     */
    val attributeComposition: String
)
