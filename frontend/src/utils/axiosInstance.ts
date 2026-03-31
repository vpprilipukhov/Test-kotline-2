import axios from 'axios';

/**
 * Настроенный экземпляр Axios для API-запросов.
 *
 * baseURL — пустая строка, потому что запросы проксируются через Vite dev server.
 * В продакшене baseURL нужно будет указать реальный адрес бэкенда.
 */
const axiosInstance = axios.create({
	baseURL: '',
	headers: {
		'Content-Type': 'application/json',
	},
});

export default axiosInstance;
