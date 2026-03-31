import { useMemo } from 'react';
import { Button } from '@mantine/core';
import { MantineReactTable, useMantineReactTable, type MRT_ColumnDef } from 'mantine-react-table';

import { useGetLeads } from '@/hooks/useGetLeads';
import { exportFile } from '@/hooks/useExportFile';
import type { LeadDto } from '@/types';

/**
 * Компонент таблицы лидов (загрузок файлов).
 *
 * Отображает все загруженные файлы в виде таблицы с колонками:
 * - ID лида
 * - Имя файла
 * - Дата загрузки
 * - Количество записей
 * - Статус обработки (обработан / ожидает)
 * - Кнопка "Выгрузить" для скачивания Excel с результатами
 *
 * Использует mantine-react-table для отображения с фильтрацией и пагинацией.
 */
export const LeadTable = () => {
	// Загружаем список лидов с бэкенда
	const { data, isLoading } = useGetLeads();

	/**
	 * Определение колонок таблицы.
	 * useMemo предотвращает пересоздание при каждом рендере.
	 */
	const columns = useMemo<MRT_ColumnDef<LeadDto>[]>(
		() => [
			{
				accessorKey: 'id',
				header: 'ID',
				size: 70,
			},
			{
				accessorKey: 'fileName',
				header: 'Имя файла',
				size: 250,
			},
			{
				accessorKey: 'uploadedAt',
				header: 'Дата загрузки',
				size: 200,
				/** Форматируем дату в читаемый вид */
				Cell: ({ cell }) => {
					const value = cell.getValue<string>();
					if (!value) return '';
					return new Date(value).toLocaleString('ru-RU');
				},
			},
			{
				accessorKey: 'recordCount',
				header: 'Записей',
				size: 100,
			},
			{
				accessorKey: 'processed',
				header: 'Статус',
				size: 130,
				/** Отображаем статус цветным текстом */
				Cell: ({ cell }) => {
					const processed = cell.getValue<boolean>();
					return (
						<span style={{ color: processed ? 'green' : 'orange', fontWeight: 600 }}>
							{processed ? 'Обработан' : 'Ожидает'}
						</span>
					);
				},
			},
			{
				id: 'actions',
				header: 'Действия',
				size: 150,
				enableColumnFilter: false,
				enableSorting: false,
				/**
				 * Кнопка "Выгрузить" — скачивает Excel-файл с результатами проверки.
				 * Доступна только для обработанных лидов.
				 */
				Cell: ({ row }) => (
					<Button
						size="xs"
						variant="outline"
						onClick={() => exportFile(row.original.id)}
						disabled={!row.original.processed}
					>
						Выгрузить
					</Button>
				),
			},
		],
		[],
	);

	/** Настройка таблицы mantine-react-table */
	const table = useMantineReactTable({
		data: data || [],
		columns,
		state: {
			isLoading,
		},
		initialState: {
			showColumnFilters: true,
			density: 'xs',
			pagination: { pageSize: 50, pageIndex: 0 },
		},
		enableTopToolbar: false,
	});

	return <MantineReactTable table={table} />;
};
