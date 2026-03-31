import { useRef } from 'react';
import { Button, Group, Text, Stack, Paper } from '@mantine/core';

import { useUploadFile } from '@/hooks/useUploadFile';

/**
 * Компонент загрузки Excel-файла.
 *
 * Представляет собой область с кнопкой "Загрузить файл".
 * При выборе файла отправляет его на бэкенд через useUploadFile хук.
 * После успешной загрузки список лидов обновляется автоматически
 * (благодаря инвалидации кэша в useUploadFile).
 */
export const FileUpload = () => {
	// Скрытый input[type=file] — управляется программно через ref
	const fileInputRef = useRef<HTMLInputElement>(null);

	// Хук мутации для загрузки файла
	const { mutate: uploadFile, isPending, isError, error, isSuccess } = useUploadFile();

	/**
	 * Обработчик выбора файла.
	 * Вызывается при изменении значения скрытого input[type=file].
	 */
	const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
		const file = event.target.files?.[0];
		if (file) {
			uploadFile(file);
			// Сбрасываем значение input, чтобы можно было загрузить тот же файл повторно
			event.target.value = '';
		}
	};

	return (
		<Paper p="md" withBorder>
			<Stack gap="sm">
				<Text fw={600} size="lg">
					Загрузка файла ПДЗ
				</Text>
				<Text size="sm" c="dimmed">
					Загрузите Excel-файл (.xlsx) с данными: ИНН, Наименование дебитора, Наименование ДЗО
				</Text>

				<Group>
					{/* Скрытый input для выбора файла */}
					<input
						type="file"
						ref={fileInputRef}
						onChange={handleFileChange}
						accept=".xlsx,.xls"
						style={{ display: 'none' }}
					/>

					{/* Кнопка, которая программно открывает диалог выбора файла */}
					<Button
						onClick={() => fileInputRef.current?.click()}
						loading={isPending}
						variant="filled"
					>
						{isPending ? 'Загрузка...' : 'Загрузить файл'}
					</Button>
				</Group>

				{/* Сообщения о статусе загрузки */}
				{isSuccess && (
					<Text size="sm" c="green">
						Файл успешно загружен и проверка выполнена!
					</Text>
				)}
				{isError && (
					<Text size="sm" c="red">
						Ошибка загрузки: {(error as Error)?.message || 'Неизвестная ошибка'}
					</Text>
				)}
			</Stack>
		</Paper>
	);
};
