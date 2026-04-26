import { useState } from 'react';
import { useForm } from '@mantine/form';
import { DatePickerInput } from '@mantine/dates';
import {
	Alert,
	Button,
	Combobox,
	Group,
	InputBase,
	Paper,
	SegmentedControl,
	Stack,
	Text,
	Textarea,
	Title,
	useCombobox,
} from '@mantine/core';
import dayjs from 'dayjs';

import type { ClientDto, Division, EmployeeDto, UserFormValues } from '@/types/prpa';
import { DIVISION_LABELS } from '@/types/prpa';
import { useGetClients } from '@/hooks/prpa/useGetClients';
import { useGetEmployees } from '@/hooks/prpa/useGetEmployees';
import { useSubmitUserForm } from '@/hooks/prpa/useSubmitUserForm';

/**
 * Форма создания записи пользователем (этап 1).
 *
 * Поля формы:
 *   1. Дата заполнения (DatePickerInput)
 *   2. Клиент — Select (id, name, inn)
 *   3. Сотрудник — Select (id, idOrg, name)
 *   4. Подразделение — SegmentedControl (ПРПА / ЦУЗ / ПСИП) [обязательно]
 *   5. Срок — DatePickerInput [обязательно]
 *   6. Комментарий — Textarea [обязательно]
 *
 * Валидация: три последних поля (division, dueDate, commentUser) обязательны.
 *
 * После успешной отправки отображает id созданной записи.
 */
export const UserFormComponent = () => {
	const { data: clients = [], isLoading: clientsLoading } = useGetClients();
	const { data: employees = [], isLoading: employeesLoading } = useGetEmployees();
	const { mutate: submit, isPending, isError, error, isSuccess, data: submitResult } = useSubmitUserForm();

	// Combobox состояния для кастомных Select (клиент и сотрудник)
	const clientCombobox = useCombobox({ onDropdownClose: () => clientCombobox.resetSelectedOption() });
	const employeeCombobox = useCombobox({ onDropdownClose: () => employeeCombobox.resetSelectedOption() });

	const [clientSearch, setClientSearch] = useState('');
	const [employeeSearch, setEmployeeSearch] = useState('');

	const form = useForm<UserFormValues>({
		initialValues: {
			formDate: new Date(),
			client: null,
			employee: null,
			division: '',
			dueDate: null,
			commentUser: '',
		},
		validate: {
			// Последние три поля — обязательны
			division: (v) => (!v ? 'Выберите подразделение' : null),
			dueDate: (v) => (!v ? 'Укажите срок' : null),
			commentUser: (v) => (!v.trim() ? 'Введите комментарий' : null),
		},
	});

	const handleSubmit = (values: UserFormValues) => {
		if (!values.client || !values.employee || !values.formDate || !values.dueDate) return;

		submit({
			formDate: dayjs(values.formDate).format('YYYY-MM-DD'),
			clientId: values.client.id,
			clientName: values.client.name,
			clientInn: values.client.inn,
			employeeId: values.employee.id,
			employeeIdOrg: values.employee.idOrg,
			employeeName: values.employee.name,
			division: values.division as Division,
			dueDate: dayjs(values.dueDate).format('YYYY-MM-DD'),
			commentUser: values.commentUser,
		});
	};

	// Фильтрация клиентов по поиску (по имени или ИНН)
	const filteredClients = clients.filter(
		(c: ClientDto) =>
			c.name.toLowerCase().includes(clientSearch.toLowerCase()) ||
			c.inn.includes(clientSearch),
	);

	// Фильтрация сотрудников по поиску (по имени или idOrg)
	const filteredEmployees = employees.filter(
		(e: EmployeeDto) =>
			e.name.toLowerCase().includes(employeeSearch.toLowerCase()) ||
			e.idOrg.toLowerCase().includes(employeeSearch.toLowerCase()),
	);

	return (
		<Paper p="md" withBorder>
			<Stack gap="md">
				<Title order={4}>Создание записи</Title>

				<form onSubmit={form.onSubmit(handleSubmit)}>
					<Stack gap="sm">
						{/* 1. Дата заполнения */}
						<DatePickerInput
							label="Дата заполнения"
							placeholder="Выберите дату"
							valueFormat="DD.MM.YYYY"
							locale="ru"
							{...form.getInputProps('formDate')}
						/>

						{/* 2. Выбор клиента (id, name, inn) */}
						<Combobox
							store={clientCombobox}
							onOptionSubmit={(val) => {
								const found = clients.find((c: ClientDto) => String(c.id) === val);
								if (found) {
									form.setFieldValue('client', found);
									setClientSearch('');
								}
								clientCombobox.closeDropdown();
							}}
						>
							<Combobox.Target>
								<InputBase
									label="Клиент"
									placeholder="Начните вводить название или ИНН..."
									value={
										form.values.client
											? `${form.values.client.name} (${form.values.client.inn})`
											: clientSearch
									}
									onChange={(e) => {
										setClientSearch(e.currentTarget.value);
										form.setFieldValue('client', null);
										clientCombobox.openDropdown();
									}}
									onClick={() => clientCombobox.openDropdown()}
									rightSection={clientsLoading ? <Text size="xs">...</Text> : null}
								/>
							</Combobox.Target>
							<Combobox.Dropdown>
								<Combobox.Options>
									{filteredClients.length === 0 ? (
										<Combobox.Empty>Ничего не найдено</Combobox.Empty>
									) : (
										filteredClients.map((c: ClientDto) => (
											<Combobox.Option key={c.id} value={String(c.id)}>
												<Stack gap={2}>
													<Text size="sm" fw={500}>{c.name}</Text>
													<Text size="xs" c="dimmed">ИНН: {c.inn}</Text>
												</Stack>
											</Combobox.Option>
										))
									)}
								</Combobox.Options>
							</Combobox.Dropdown>
						</Combobox>

						{/* 3. Выбор сотрудника (id, idOrg, name) */}
						<Combobox
							store={employeeCombobox}
							onOptionSubmit={(val) => {
								const found = employees.find((e: EmployeeDto) => String(e.id) === val);
								if (found) {
									form.setFieldValue('employee', found);
									setEmployeeSearch('');
								}
								employeeCombobox.closeDropdown();
							}}
						>
							<Combobox.Target>
								<InputBase
									label="Сотрудник"
									placeholder="Начните вводить имя или подразделение..."
									value={
										form.values.employee
											? `${form.values.employee.name} (${form.values.employee.idOrg})`
											: employeeSearch
									}
									onChange={(e) => {
										setEmployeeSearch(e.currentTarget.value);
										form.setFieldValue('employee', null);
										employeeCombobox.openDropdown();
									}}
									onClick={() => employeeCombobox.openDropdown()}
									rightSection={employeesLoading ? <Text size="xs">...</Text> : null}
								/>
							</Combobox.Target>
							<Combobox.Dropdown>
								<Combobox.Options>
									{filteredEmployees.length === 0 ? (
										<Combobox.Empty>Ничего не найдено</Combobox.Empty>
									) : (
										filteredEmployees.map((e: EmployeeDto) => (
											<Combobox.Option key={e.id} value={String(e.id)}>
												<Stack gap={2}>
													<Text size="sm" fw={500}>{e.name}</Text>
													<Text size="xs" c="dimmed">Орг: {e.idOrg}</Text>
												</Stack>
											</Combobox.Option>
										))
									)}
								</Combobox.Options>
							</Combobox.Dropdown>
						</Combobox>

						{/* 4. Подразделение — обязательное */}
						<Stack gap={4}>
							<Text size="sm" fw={500}>
								Подразделение <Text component="span" c="red">*</Text>
							</Text>
							<SegmentedControl
								data={[
									{ label: DIVISION_LABELS.PRPA, value: 'PRPA' },
									{ label: DIVISION_LABELS.CUZ,  value: 'CUZ' },
									{ label: DIVISION_LABELS.PSIP, value: 'PSIP' },
								]}
								value={form.values.division}
								onChange={(v) => form.setFieldValue('division', v as Division)}
							/>
							{form.errors.division && (
								<Text size="xs" c="red">{form.errors.division}</Text>
							)}
						</Stack>

						{/* 5. Срок — обязательное */}
						<DatePickerInput
							label={
								<>
									Срок <Text component="span" c="red">*</Text>
								</>
							}
							placeholder="Выберите срок выполнения"
							valueFormat="DD.MM.YYYY"
							locale="ru"
							minDate={new Date()}
							{...form.getInputProps('dueDate')}
						/>

						{/* 6. Комментарий — обязательное */}
						<Textarea
							label={
								<>
									Комментарий <Text component="span" c="red">*</Text>
								</>
							}
							placeholder="Введите комментарий..."
							autosize
							minRows={3}
							{...form.getInputProps('commentUser')}
						/>

						<Group justify="flex-end">
							<Button
								type="submit"
								loading={isPending}
								disabled={!form.values.client || !form.values.employee}
							>
								Создать запись
							</Button>
						</Group>
					</Stack>
				</form>

				{/* Результат */}
				{isSuccess && submitResult && (
					<Alert color="green" title="Запись создана">
						ID записи: <strong>{submitResult.id}</strong>. Передайте id лидеру для заполнения.
					</Alert>
				)}
				{isError && (
					<Alert color="red" title="Ошибка">
						{(error as Error)?.message || 'Не удалось создать запись'}
					</Alert>
				)}
			</Stack>
		</Paper>
	);
};
