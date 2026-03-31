import { MantineProvider } from '@mantine/core';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Container, Title, Stack } from '@mantine/core';

import { FileUpload } from '@/components/FileUpload';
import { LeadTable } from '@/components/LeadTable';

// Стили Mantine (обязательно)
import '@mantine/core/styles.css';
import 'mantine-react-table/styles.css';

/**
 * Создаём клиент React Query для управления серверным состоянием.
 * Используется для кэширования, инвалидации и рефетча данных.
 */
const queryClient = new QueryClient({
	defaultOptions: {
		queries: {
			// Не обновлять данные при фокусе окна (чтобы не мешать работе)
			refetchOnWindowFocus: false,
		},
	},
});

/**
 * Главный компонент приложения.
 *
 * Структура страницы:
 * 1. Заголовок
 * 2. Блок загрузки файла (FileUpload)
 * 3. Таблица с лидами (LeadTable) — список загрузок с кнопкой "Выгрузить"
 */
function App() {
	return (
		<QueryClientProvider client={queryClient}>
			<MantineProvider>
				<Container size="xl" py="xl">
					<Stack gap="lg">
						<Title order={2}>PDZ Check — Проверка контрагентов</Title>

						{/* Блок загрузки Excel-файла */}
						<FileUpload />

						{/* Таблица со списком лидов и кнопками выгрузки */}
						<LeadTable />
					</Stack>
				</Container>
			</MantineProvider>
		</QueryClientProvider>
	);
}

export default App;
