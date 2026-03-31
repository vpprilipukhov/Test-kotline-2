import axiosInstance from '@/utils/axiosInstance';

/**
 * Функция для скачивания Excel-файла с результатами проверки.
 *
 * Запрашивает GET /api/leads/{id}/export, получает файл в виде blob,
 * создаёт временную ссылку и инициирует скачивание через браузер.
 *
 * @param leadId — идентификатор лида для экспорта
 */
export const exportFile = async (leadId: number) => {
	// Запрашиваем файл как blob (бинарные данные)
	const response = await axiosInstance.get(`/api/leads/${leadId}/export`, {
		responseType: 'blob',
	});

	// Создаём временный URL для скачивания
	const url = window.URL.createObjectURL(new Blob([response.data]));
	const link = document.createElement('a');
	link.href = url;
	link.setAttribute('download', `report_lead_${leadId}.xlsx`);

	// Добавляем ссылку в DOM, кликаем по ней и удаляем
	document.body.appendChild(link);
	link.click();
	link.parentNode?.removeChild(link);

	// Освобождаем память
	window.URL.revokeObjectURL(url);
};
