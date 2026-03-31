import { useMutation, useQueryClient } from '@tanstack/react-query';

import type { UploadResponse } from '@/types';
import axiosInstance from '@/utils/axiosInstance';

/**
 * Хук для загрузки Excel-файла на сервер.
 *
 * Отправляет файл через multipart/form-data на POST /api/leads/upload.
 * После успешной загрузки инвалидирует кэш списка лидов,
 * чтобы таблица автоматически обновилась.
 */
export const useUploadFile = () => {
	const queryClient = useQueryClient();

	return useMutation({
		mutationFn: (file: File) => {
			// Формируем FormData для отправки файла
			const formData = new FormData();
			formData.append('file', file);

			return axiosInstance
				.post<UploadResponse>('/api/leads/upload', formData, {
					headers: { 'Content-Type': 'multipart/form-data' },
				})
				.then((response) => response.data);
		},
		// После успешной загрузки — обновляем список лидов
		onSuccess: () => {
			queryClient.invalidateQueries({ queryKey: ['leads'] });
		},
	});
};
