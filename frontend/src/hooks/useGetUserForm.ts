import { useQuery } from '@tanstack/react-query';

import type { UserFormDto } from '@/types/prpa';
import axiosInstance from '@/utils/axiosInstance';

/**
 * Хук для загрузки записи user_form по id.
 *
 * GET /api/pcp-prpa/user-form/{id}
 *
 * Запрос выполняется только если id передан (enabled: !!id).
 * Используется для отображения данных после создания или в форме лидера.
 */
export const useGetUserForm = (id: number | null) => {
	return useQuery({
		queryKey: ['pcp-prpa', 'user-form', id],
		queryFn: () =>
			axiosInstance
				.get<UserFormDto>(`/api/pcp-prpa/user-form/${id}`)
				.then((r) => r.data),
		enabled: !!id,
	});
};
