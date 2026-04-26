import { MantineProvider } from '@mantine/core';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Container, Divider, Stack, Tabs, Title } from '@mantine/core';

import { FileUpload } from '@/components/FileUpload';
import { LeadTable } from '@/components/LeadTable';
import { UserFormComponent } from '@/components/UserFormComponent';
import { LeaderFormComponent } from '@/components/LeaderFormComponent';

// Стили Mantine (обязательно)
import '@mantine/core/styles.css';
import '@mantine/dates/styles.css';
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
 * 1. PDZ Check — загрузка файлов и таблица лидов
 * 2. ПРПА — две независимые формы:
 *      - UserFormComponent  (форма пользователя, этап 1)
 *      - LeaderFormComponent (форма лидера, этап 2)
 */
function App() {
	return (
		<QueryClientProvider client={queryClient}>
			<MantineProvider>
				<Container size="xl" py="xl">
					<Tabs defaultValue="pdz">
						<Tabs.List mb="lg">
							<Tabs.Tab value="pdz">PDZ Check</Tabs.Tab>
							<Tabs.Tab value="prpa">ПРПА / ЦУЗ / ПСИП</Tabs.Tab>
						</Tabs.List>

						{/* Вкладка PDZ Check */}
						<Tabs.Panel value="pdz">
							<Stack gap="lg">
								<Title order={2}>PDZ Check — Проверка контрагентов</Title>
								<FileUpload />
								<LeadTable />
							</Stack>
						</Tabs.Panel>

						{/* Вкладка ПРПА — две независимые формы */}
						<Tabs.Panel value="prpa">
							<Stack gap="lg">
								<Title order={2}>Форма ПРПА</Title>

								{/* Форма пользователя (этап 1) */}
								<UserFormComponent />

								<Divider />

								{/* Форма лидера (этап 2, независимый компонент) */}
								<LeaderFormComponent />
							</Stack>
						</Tabs.Panel>
					</Tabs>
				</Container>
			</MantineProvider>
		</QueryClientProvider>
	);
}

export default App;
