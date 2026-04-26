-- =============================================================================
-- Схема БД для приложения PCP (модуль ПРПА / ЦУЗ / ПСИП)
-- =============================================================================

-- ---------------------------------------------------------------------------
-- USER_FORM — Форма пользователя
--
-- Логически принадлежит схеме pcp_prpa_task. Размещена в дефолтной схеме H2
-- из-за ограничений Jimmer 0.8.x (@Table не поддерживает schema=).
-- При миграции на PostgreSQL можно переместить в схему pcp_prpa_task.
--
-- Жизненный цикл записи:
--   1. Пользователь создаёт запись → POST /api/pcp-prpa/user-form
--   2. Лидер дополняет три поля     → PUT  /api/pcp-prpa/user-form/{id}/leader
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_form (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY, -- идентификатор записи

    -- Дата, указанная пользователем в форме
    form_date             DATE          NOT NULL,

    -- Поля клиента (из справочника)
    client_id             BIGINT        NOT NULL,
    client_name           VARCHAR(500)  NOT NULL,
    client_inn            VARCHAR(20)   NOT NULL,

    -- Поля сотрудника (из справочника)
    employee_id           BIGINT        NOT NULL,
    employee_id_org       VARCHAR(100)  NOT NULL,
    employee_name         VARCHAR(500)  NOT NULL,

    -- Подразделение: PRPA (ПРПА), CUZ (ЦУЗ), PSIP (ПСИП)
    division              VARCHAR(20)   NOT NULL,

    -- Срок выполнения (дедлайн), выбранный пользователем
    due_date              DATE          NOT NULL,

    -- Комментарий пользователя (этап 1)
    comment_user          VARCHAR(2000),

    -- Комментарий лидера (этап 2)
    comment_leader        VARCHAR(2000),

    -- Резервное поле (запас); "value" зарезервировано в H2, поэтому extra_value
    extra_value           VARCHAR(2000),

    -- Уточнение (этап 2)
    clarification         VARCHAR(2000),

    -- Атрибутный состав (этап 2)
    attribute_composition VARCHAR(2000),

    -- Метаданные
    created_at            TIMESTAMP     NOT NULL DEFAULT NOW()
);
