import { useQuery } from '@tanstack/react-query';

import type { EmployeeDto } from '@/types/prpa';
import axiosInstance from '@/utils/axiosInstance';

/**
 * Хук для загрузки справочника сотрудников.
 *
 * Используется в Select "Выбор сотрудника" на форме пользователя.
 * Данные кэшируются на время сессии (staleTime: Infinity).
 *
 * GET /api/pcp-prpa/employees
 */
export const useGetEmployees = () => {
	return useQuery({
		queryKey: ['pcp-prpa', 'employees'],
		queryFn: () =>
			axiosInstance
				.get<EmployeeDto[]>('/api/pcp-prpa/employees')
				.then((r) => r.data),
		staleTime: Infinity,
	});
};
