/**
 * Типы данных для модуля ПРПА (pcp_prpa_task).
 * Соответствуют DTO бэкенда в пакете dto/prpa.
 */

// ─── Справочники ─────────────────────────────────────────────────────────────

/**
 * Клиент из справочника (ClientDto на бэкенде).
 * Используется в Select на форме пользователя.
 */
export interface ClientDto {
	id: number;
	name: string;
	inn: string;
}

/**
 * Сотрудник из оргструктуры (EmployeeDto на бэкенде).
 * Используется в Select на форме пользователя.
 */
export interface EmployeeDto {
	id: number;
	idOrg: string;
	name: string;
}

// ─── Подразделение ────────────────────────────────────────────────────────────

/** Допустимые значения подразделения (Division enum на бэкенде) */
export type Division = 'PRPA' | 'CUZ' | 'PSIP';

/** Отображаемые названия подразделений на русском */
export const DIVISION_LABELS: Record<Division, string> = {
	PRPA: 'ПРПА',
	CUZ: 'ЦУЗ',
	PSIP: 'ПСИП',
};

// ─── Форма пользователя ───────────────────────────────────────────────────────

/**
 * Запрос на создание записи (UserFormCreateDto на бэкенде).
 * Отправляется POST /api/pcp-prpa/user-form.
 */
export interface UserFormCreateRequest {
	formDate: string;      // ISO date: "2025-04-23"

	clientId: number;
	clientName: string;
	clientInn: string;

	employeeId: number;
	employeeIdOrg: string;
	employeeName: string;

	/** Обязательное поле — одно из PRPA, CUZ, PSIP */
	division: Division;

	/** Обязательное поле — ISO date: "2025-05-31" */
	dueDate: string;

	/** Обязательное поле */
	commentUser: string;
}

/**
 * Ответ после успешного создания записи.
 */
export interface UserFormCreateResponse {
	id: number;
	message: string;
}

// ─── Форма лидера ─────────────────────────────────────────────────────────────

/**
 * Запрос на дополнение записи лидером (LeaderFormUpdateDto на бэкенде).
 * Отправляется PUT /api/pcp-prpa/user-form/{id}/leader.
 */
export interface LeaderFormUpdateRequest {
	/** Уточнение */
	clarification: string;

	/** Комментарий лидера */
	commentLeader: string;

	/** Атрибутный состав */
	attributeComposition: string;
}

// ─── Полные данные записи ─────────────────────────────────────────────────────

/**
 * Полный ответ от GET /api/pcp-prpa/user-form/{id} (UserFormResponseDto на бэкенде).
 * Включает и пользовательские, и лидерские поля (лидерские могут быть null).
 */
export interface UserFormDto {
	id: number;
	formDate: string;

	clientId: number;
	clientName: string;
	clientInn: string;

	employeeId: number;
	employeeIdOrg: string;
	employeeName: string;

	division: Division;
	dueDate: string;

	commentUser: string | null;
	commentLeader: string | null;
	value: string | null;

	/** null до заполнения лидером */
	clarification: string | null;
	/** null до заполнения лидером */
	attributeComposition: string | null;

	createdAt: string;
}

// ─── Значения формы (для useForm) ────────────────────────────────────────────

/**
 * Значения полей формы пользователя (используется в useForm).
 * Хранит полные объекты клиента и сотрудника для удобства Select.
 */
export interface UserFormValues {
	formDate: Date | null;
	client: ClientDto | null;
	employee: EmployeeDto | null;
	division: Division | '';
	dueDate: Date | null;
	commentUser: string;
}

/**
 * Значения формы лидера (используется в useForm).
 */
export interface LeaderFormValues {
	clarification: string;
	commentLeader: string;
	attributeComposition: string;
}
