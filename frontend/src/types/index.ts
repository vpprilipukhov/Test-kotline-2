/**
 * Типы данных, соответствующие DTO бэкенда.
 */

/**
 * Лид — факт загрузки файла.
 * Соответствует LeadDto на бэкенде.
 */
export interface LeadDto {
	/** Уникальный идентификатор лида */
	id: number;
	/** Имя загруженного файла */
	fileName: string;
	/** Дата и время загрузки (ISO строка) */
	uploadedAt: string;
	/** Количество записей (строк) в файле */
	recordCount: number;
	/** Была ли проведена проверка */
	processed: boolean;
}

/**
 * Ответ от API при загрузке файла.
 */
export interface UploadResponse {
	leadId: number;
	message: string;
}
