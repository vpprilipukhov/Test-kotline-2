import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';

/**
 * Точка входа React-приложения.
 * Рендерит корневой компонент App в DOM-элемент с id="root".
 */
createRoot(document.getElementById('root')!).render(
	<StrictMode>
		<App />
	</StrictMode>,
);
