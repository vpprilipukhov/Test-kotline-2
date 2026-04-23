package ru.sberbank.pdzcheck.service.prpa

import org.babyfish.jimmer.sql.kt.KSqlClient
import org.babyfish.jimmer.sql.kt.ast.expression.eq
import org.springframework.stereotype.Service
import ru.sberbank.pdzcheck.dto.prpa.UserFormResponseDto
import ru.sberbank.pdzcheck.entity.UserForm

/**
 * Сервис запросов для пользовательской формы (ПРПА).
 *
 * Отвечает только за чтение данных (CQS — Query).
 * Все операции записи — в UserFormCommandService.
 *
 * Используется для:
 *   - получения одной записи по id (GET /api/pcp-prpa/user-form/{id})
 *   - будущего расширения: список записей, фильтрация, пагинация
 */
@Service
class UserFormQueryService(
    private val sql: KSqlClient
) {

    /**
     * Возвращает запись user_form по идентификатору.
     *
     * @param id идентификатор записи в таблице user_form
     * @return DTO с полными данными записи или null, если не найдена
     */
    fun getById(id: Long): UserFormResponseDto? {
        val entity = sql.findById(UserForm::class, id) ?: return null
        return UserFormResponseDto.from(entity)
    }

    /**
     * Возвращает запись user_form по идентификатору.
     * Бросает исключение, если запись не найдена.
     *
     * Используется в ситуациях, когда отсутствие записи — ошибка клиента.
     *
     * @param id идентификатор записи
     * @throws NoSuchElementException если запись с таким id не существует
     */
    fun getByIdOrThrow(id: Long): UserFormResponseDto {
        return getById(id)
            ?: throw NoSuchElementException("UserForm с id=$id не найдена")
    }

    /**
     * Возвращает список всех записей user_form.
     *
     * TODO: Добавить пагинацию и фильтрацию по:
     *   - division (подразделение)
     *   - dueDate диапазон
     *   - employeeId (по сотруднику)
     *   - clientInn (по клиенту)
     *
     * Используется в будущей таблице с записями на фронтенде.
     */
    fun getAll(): List<UserFormResponseDto> {
        return sql.createQuery(UserForm::class) {
            select(table)
        }.execute().map { UserFormResponseDto.from(it) }
    }
}
