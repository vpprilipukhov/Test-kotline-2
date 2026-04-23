-- =============================================================================
-- Схема базы данных для приложения PDZ Check
-- =============================================================================

-- =============================================================================
-- Схема и таблицы для модуля ПРПА (pcp_prpa_task)
-- =============================================================================

-- ---------------------------------------------------------------------------
-- USER_FORM — Форма пользователя (модуль ПРПА / ЦУЗ / ПСИП)
--
-- Логически принадлежит схеме pcp_prpa_task. Размещена в дефолтной схеме
-- H2 из-за ограничений Jimmer 0.8.x (@Table не поддерживает schema=).
-- При миграции на PostgreSQL можно переместить в схему pcp_prpa_task.
--
-- Жизненный цикл записи:
--   1. Пользователь создаёт запись → POST /api/pcp-prpa/user-form
--   2. Лидер дополняет три поля → PUT /api/pcp-prpa/user-form/{id}/leader
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_form (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY, -- Уникальный идентификатор записи

    -- Дата, указанная пользователем в форме
    form_date             DATE          NOT NULL,

    -- Поля клиента (выбранного из справочника)
    client_id             BIGINT        NOT NULL,            -- ID клиента
    client_name           VARCHAR(500)  NOT NULL,            -- Наименование клиента
    client_inn            VARCHAR(20)   NOT NULL,            -- ИНН клиента

    -- Поля сотрудника (выбранного из справочника)
    employee_id           BIGINT        NOT NULL,            -- ID сотрудника
    employee_id_org       VARCHAR(100)  NOT NULL,            -- ID организации сотрудника
    employee_name         VARCHAR(500)  NOT NULL,            -- ФИО сотрудника

    -- Подразделение: PRPA (ПРПА), CUZ (ЦУЗ), PSIP (ПСИП)
    division              VARCHAR(20)   NOT NULL,

    -- Срок выполнения (дедлайн), выбранный пользователем
    due_date              DATE          NOT NULL,

    -- Комментарий пользователя (заполняется при создании записи)
    comment_user          VARCHAR(2000),

    -- Комментарий лидера (заполняется лидером на втором этапе)
    comment_leader        VARCHAR(2000),

    -- Резервное поле (запас для будущих данных); "value" зарезервировано в H2
    extra_value           VARCHAR(2000),

    -- Уточнение (заполняется лидером на втором этапе)
    clarification         VARCHAR(2000),

    -- Атрибутный состав (заполняется лидером на втором этапе)
    attribute_composition VARCHAR(2000),

    -- Метаданные
    created_at            TIMESTAMP     NOT NULL DEFAULT NOW()
);

-- ---------------------------------------------------------------------------
-- 1. LEAD — Лид (факт загрузки файла пользователем)
-- Каждая загрузка Excel-файла создаёт одну запись в этой таблице.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS lead (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,  -- Уникальный идентификатор лида
    file_name   VARCHAR(500) NOT NULL,              -- Имя загруженного файла
    uploaded_at TIMESTAMP    NOT NULL DEFAULT NOW()  -- Дата и время загрузки
);

-- ---------------------------------------------------------------------------
-- 2. PDZ_DZO — Запись из файла загрузки (ИНН + Дебитор + ДЗО)
-- Уникальность определяется сочетанием ВСЕХ трёх полей.
-- Если приходит новая комбинация — создаётся новая запись.
-- Если комбинация уже существует — используется существующая запись,
-- но для неё создаётся новый pdz_dzo_report.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pdz_dzo (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,  -- Уникальный идентификатор
    inn         VARCHAR(20)  NOT NULL,              -- ИНН дебитора
    debtor_name VARCHAR(500) NOT NULL,              -- Наименование дебитора
    dzo_name    VARCHAR(500) NOT NULL,              -- Наименование ДЗО
    -- Уникальный ключ по сочетанию трёх полей
    CONSTRAINT uk_pdz_dzo UNIQUE (inn, debtor_name, dzo_name)
);

-- ---------------------------------------------------------------------------
-- 3. PDZ_DZO_REPORT — Результат проверки записи ПДЗ
-- Связь M:1 с pdz_dzo — у одной записи ПДЗ может быть много проверок
-- (каждая загрузка файла порождает новую проверку).
-- Также связана с lead (в рамках какого лида была проведена проверка).
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pdz_dzo_report (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,  -- Уникальный идентификатор отчёта
    pdz_dzo_id           BIGINT    NOT NULL,                 -- Ссылка на запись ПДЗ
    lead_id              BIGINT    NOT NULL,                 -- Ссылка на лид (загрузку файла)
    check_date           TIMESTAMP NOT NULL DEFAULT NOW(),   -- Дата проведения проверки
    bankruptcy           BOOLEAN   NOT NULL DEFAULT FALSE,   -- Признак банкротства
    liquidation          BOOLEAN   NOT NULL DEFAULT FALSE,   -- Признак ликвидации
    exclusion_initiated  BOOLEAN   NOT NULL DEFAULT FALSE,   -- Инициировано исключение из ЕГРЮЛ
    last_message         VARCHAR(2000),                      -- Текст последнего найденного сообщения
    -- Внешние ключи
    CONSTRAINT fk_report_pdz_dzo FOREIGN KEY (pdz_dzo_id) REFERENCES pdz_dzo(id),
    CONSTRAINT fk_report_lead    FOREIGN KEY (lead_id)     REFERENCES lead(id)
);

-- ---------------------------------------------------------------------------
-- 4. EFRSDUL_EVENT — Справочник типов сообщений ЕФРСДЮЛ
-- Константная таблица: хранит коды сообщений, которые мы отслеживаем,
-- и что каждый код означает (банкротство / ликвидация / исключение).
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS efrsdul_event (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,       -- Уникальный идентификатор
    message_type    VARCHAR(100) NOT NULL UNIQUE,            -- Тип (код) сообщения ЕФРСДЮЛ
    description     VARCHAR(500) NOT NULL,                   -- Описание типа сообщения
    bankruptcy      BOOLEAN NOT NULL DEFAULT FALSE,          -- Означает ли банкротство
    liquidation     BOOLEAN NOT NULL DEFAULT FALSE,          -- Означает ли ликвидацию
    exclusion       BOOLEAN NOT NULL DEFAULT FALSE           -- Означает ли исключение из ЕГРЮЛ
);

-- ---------------------------------------------------------------------------
-- 5. EFRSB_EVENT — Справочник типов сообщений ЕФРСБ
-- Аналогичная константная таблица для ЕФРСБ.
-- В ЕФРСБ отслеживаем только признак банкротства.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS efrsb_event (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,           -- Уникальный идентификатор
    code        VARCHAR(100) NOT NULL UNIQUE,                -- Код сообщения ЕФРСБ
    description VARCHAR(500) NOT NULL,                       -- Описание кода сообщения
    bankruptcy  BOOLEAN NOT NULL DEFAULT FALSE               -- Означает ли банкротство
);

-- ---------------------------------------------------------------------------
-- 6. EFRSDUL_MESSAGE — Сообщения из ЕФРСДЮЛ (эмуляция внешнего фасада)
-- Хранит реальные сообщения, привязанные к ИНН.
-- В продуктивной среде эти данные приходили бы из внешнего сервиса.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS efrsdul_message (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,       -- Уникальный идентификатор
    inn             VARCHAR(20)  NOT NULL,                   -- ИНН организации
    debtor_name     VARCHAR(500),                            -- Наименование дебитора (опционально)
    event_type      VARCHAR(100) NOT NULL,                   -- Тип сообщения (ссылка на efrsdul_event.message_type)
    message_date    TIMESTAMP    NOT NULL,                   -- Дата сообщения
    message_text    VARCHAR(2000)                            -- Текст сообщения
);

-- ---------------------------------------------------------------------------
-- 7. EFRSB_MESSAGE — Сообщения из ЕФРСБ (эмуляция внешнего фасада)
-- Аналогичная таблица для ЕФРСБ.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS efrsb_message (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,       -- Уникальный идентификатор
    inn             VARCHAR(20)  NOT NULL,                   -- ИНН организации
    debtor_name     VARCHAR(500),                            -- Наименование дебитора (опционально)
    event_code      VARCHAR(100) NOT NULL,                   -- Код сообщения (ссылка на efrsb_event.code)
    message_date    TIMESTAMP    NOT NULL,                   -- Дата сообщения
    message_text    VARCHAR(2000)                            -- Текст сообщения
);
