import { useQuery } from '@tanstack/react-query';

import type { ClientDto } from '@/types/prpa';
import axiosInstance from '@/utils/axiosInstance';

/**
 * Хук для загрузки справочника клиентов.
 *
 * Используется в Select "Выбор клиента" на форме пользователя.
 * Данные кэшируются на время сессии (staleTime: Infinity).
 *
 * GET /api/pcp-prpa/clients
 */
export const useGetClients = () => {
	return useQuery({
		queryKey: ['pcp-prpa', 'clients'],
		queryFn: () =>
			axiosInstance
				.get<ClientDto[]>('/api/pcp-prpa/clients')
				.then((r) => r.data),
		// Справочник меняется редко — кэшируем надолго
		staleTime: Infinity,
	});
};
