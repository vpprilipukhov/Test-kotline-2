import { useState } from 'react';
import { useForm } from '@mantine/form';
import {
	Alert,
	Button,
	Divider,
	Group,
	NumberInput,
	Paper,
	Stack,
	Text,
	Textarea,
	Title,
} from '@mantine/core';

import type { LeaderFormValues } from '@/types/prpa';
import { useGetUserForm } from '@/hooks/prpa/useGetUserForm';
import { useSubmitLeaderForm } from '@/hooks/prpa/useSubmitLeaderForm';
import { DIVISION_LABELS } from '@/types/prpa';

/**
 * Форма дополнения записи лидером (этап 2).
 *
 * Независимый компонент — не связан с UserFormComponent.
 * Лидер вводит id записи (полученный от пользователя)
 * и заполняет три поля:
 *   1. Уточнение (clarification)
 *   2. Комментарий лидера (commentLeader)
 *   3. Атрибутный состав (attributeComposition)
 *
 * Перед отправкой отображает данные найденной записи для подтверждения.
 * Все три поля обязательны.
 */
export const LeaderFormComponent = () => {
	// ID записи, которую лидер хочет дополнить
	const [formId, setFormId] = useState<number | null>(null);
	// Промежуточное значение числового поля до нажатия "Найти"
	const [idInput, setIdInput] = useState<number | string>('');

	const { data: userForm, isLoading: formLoading, isError: formError } = useGetUserForm(formId);

	const { mutate: submit, isPending, isError: submitError, error, isSuccess } = useSubmitLeaderForm();

	const form = useForm<LeaderFormValues>({
		initialValues: {
			clarification: '',
			commentLeader: '',
			attributeComposition: '',
		},
		validate: {
			// Все три поля обязательны
			clarification:       (v) => (!v.trim() ? 'Введите уточнение' : null),
			commentLeader:       (v) => (!v.trim() ? 'Введите комментарий' : null),
			attributeComposition:(v) => (!v.trim() ? 'Введите атрибутный состав' : null),
		},
	});

	const handleSearch = () => {
		const id = Number(idInput);
		if (id > 0) {
			setFormId(id);
			form.reset();
		}
	};

	const handleSubmit = (values: LeaderFormValues) => {
		if (!formId) return;
		submit({
			id: formId,
			data: {
				clarification: values.clarification,
				commentLeader: values.commentLeader,
				attributeComposition: values.attributeComposition,
			},
		});
	};

	return (
		<Paper p="md" withBorder>
			<Stack gap="md">
				<Title order={4}>Форма лидера</Title>
				<Text size="sm" c="dimmed">
					Введите ID записи, полученный от пользователя, и заполните три поля.
				</Text>

				{/* Поиск записи по ID */}
				<Group align="flex-end">
					<NumberInput
						label="ID записи"
						placeholder="Введите id..."
						min={1}
						value={idInput}
						onChange={setIdInput}
						style={{ width: 180 }}
					/>
					<Button
						variant="outline"
						onClick={handleSearch}
						loading={formLoading}
						disabled={!idInput}
					>
						Найти
					</Button>
				</Group>

				{/* Ошибка поиска */}
				{formId && formError && (
					<Alert color="red" title="Запись не найдена">
						Запись с id={formId} не существует.
					</Alert>
				)}

				{/* Найденная запись — превью для подтверждения */}
				{userForm && (
					<>
						<Divider label="Данные записи" labelPosition="left" />
						<Stack gap={4}>
							<Group gap="xs">
								<Text size="sm" fw={500} w={160}>Клиент:</Text>
								<Text size="sm">{userForm.clientName} (ИНН: {userForm.clientInn})</Text>
							</Group>
							<Group gap="xs">
								<Text size="sm" fw={500} w={160}>Сотрудник:</Text>
								<Text size="sm">{userForm.employeeName} ({userForm.employeeIdOrg})</Text>
							</Group>
							<Group gap="xs">
								<Text size="sm" fw={500} w={160}>Подразделение:</Text>
								<Text size="sm">{DIVISION_LABELS[userForm.division] ?? userForm.division}</Text>
							</Group>
							<Group gap="xs">
								<Text size="sm" fw={500} w={160}>Срок:</Text>
								<Text size="sm">{userForm.dueDate}</Text>
							</Group>
							<Group gap="xs">
								<Text size="sm" fw={500} w={160}>Комментарий польз.:</Text>
								<Text size="sm">{userForm.commentUser ?? '—'}</Text>
							</Group>
						</Stack>

						<Divider label="Заполнение лидером" labelPosition="left" />

						{/* Три поля лидера */}
						<form onSubmit={form.onSubmit(handleSubmit)}>
							<Stack gap="sm">

								{/* 1. Уточнение */}
								<Textarea
									label={
										<>
											Уточнение <Text component="span" c="red">*</Text>
										</>
									}
									placeholder="Введите уточнение по записи..."
									autosize
									minRows={2}
									{...form.getInputProps('clarification')}
								/>

								{/* 2. Комментарий лидера */}
								<Textarea
									label={
										<>
											Комментарий лидера <Text component="span" c="red">*</Text>
										</>
									}
									placeholder="Введите комментарий лидера..."
									autosize
									minRows={2}
									{...form.getInputProps('commentLeader')}
								/>

								{/* 3. Атрибутный состав */}
								<Textarea
									label={
										<>
											Атрибутный состав <Text component="span" c="red">*</Text>
										</>
									}
									placeholder="Укажите атрибутный состав..."
									autosize
									minRows={2}
									{...form.getInputProps('attributeComposition')}
								/>

								<Group justify="flex-end">
									<Button type="submit" loading={isPending}>
										Сохранить
									</Button>
								</Group>
							</Stack>
						</form>
					</>
				)}

				{/* Результаты отправки */}
				{isSuccess && (
					<Alert color="green" title="Сохранено">
						Данные лидера успешно добавлены к записи id={formId}.
					</Alert>
				)}
				{submitError && (
					<Alert color="red" title="Ошибка сохранения">
						{(error as Error)?.message || 'Не удалось сохранить данные'}
					</Alert>
				)}
			</Stack>
		</Paper>
	);
};
