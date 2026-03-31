import { useQuery } from '@tanstack/react-query';

import type { LeadDto } from '@/types';
import axiosInstance from '@/utils/axiosInstance';

/**
 * Хук для получения списка лидов (загрузок файлов).
 *
 * Используется в таблице лидов для отображения всех загрузок.
 * Запрос выполняется при монтировании компонента и обновляется
 * автоматически при инвалидации ключа 'leads'.
 */
export const useGetLeads = () => {
	return useQuery({
		queryKey: ['leads'],
		queryFn: () =>
			axiosInstance
				.get<LeadDto[]>('/api/leads')
				.then((response) => response.data),
	});
};
