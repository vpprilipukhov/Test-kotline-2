import { useMutation } from '@tanstack/react-query';

import type { LeaderFormUpdateRequest } from '@/types/prpa';
import axiosInstance from '@/utils/axiosInstance';

/**
 * Хук-мутация для отправки формы лидера.
 *
 * PUT /api/pcp-prpa/user-form/{id}/leader
 *
 * Принимает id записи и три поля лидера.
 * Используется в LeaderFormComponent.
 */
export const useSubmitLeaderForm = () => {
	return useMutation({
		mutationFn: ({ id, data }: { id: number; data: LeaderFormUpdateRequest }) =>
			axiosInstance
				.put(`/api/pcp-prpa/user-form/${id}/leader`, data)
				.then((r) => r.data),
	});
};
