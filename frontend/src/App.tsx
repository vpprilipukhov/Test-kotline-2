import { MantineProvider, Container, Divider, Stack, Title } from '@mantine/core';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';

import { UserFormComponent } from '@/components/UserFormComponent';
import { LeaderFormComponent } from '@/components/LeaderFormComponent';

// Стили Mantine (обязательно)
import '@mantine/core/styles.css';
import '@mantine/dates/styles.css';

/**
 * Клиент React Query.
 * Используется для кэширования и инвалидации серверных запросов.
 */
const queryClient = new QueryClient({
	defaultOptions: {
		queries: {
			refetchOnWindowFocus: false,
		},
	},
});

/**
 * Главный компонент приложения PCP (модуль ПРПА / ЦУЗ / ПСИП).
 *
 * На странице две независимые формы:
 *   - UserFormComponent  — форма пользователя (этап 1)
 *   - LeaderFormComponent — форма лидера     (этап 2)
 */
function App() {
	return (
		<QueryClientProvider client={queryClient}>
			<MantineProvider>
				<Container size="md" py="xl">
					<Stack gap="lg">
						<Title order={2}>PCP — ПРПА / ЦУЗ / ПСИП</Title>

						{/* Этап 1: пользователь создаёт запись */}
						<UserFormComponent />

						<Divider />

						{/* Этап 2: лидер дополняет запись */}
						<LeaderFormComponent />
					</Stack>
				</Container>
			</MantineProvider>
		</QueryClientProvider>
	);
}

export default App;
