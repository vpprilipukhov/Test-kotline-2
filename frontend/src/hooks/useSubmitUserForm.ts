import { useMutation } from '@tanstack/react-query';

import type { UserFormCreateRequest, UserFormCreateResponse } from '@/types/prpa';
import axiosInstance from '@/utils/axiosInstance';

/**
 * Хук-мутация для отправки пользовательской формы.
 *
 * POST /api/pcp-prpa/user-form
 *
 * Возвращает id созданной записи — используется для отображения
 * результата или передачи в форму лидера.
 */
export const useSubmitUserForm = () => {
	return useMutation({
		mutationFn: (data: UserFormCreateRequest) =>
			axiosInstance
				.post<UserFormCreateResponse>('/api/pcp-prpa/user-form', data)
				.then((r) => r.data),
	});
};
