import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Добавляем JWT-токен к каждому запросу
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Глобальная обработка ошибок
api.interceptors.response.use(
  (response) => response,
  (error) => {
    // Сервер недоступен / нет интернета
    if (!error.response) {
      return Promise.reject({ message: 'Нет подключения к серверу. Проверьте интернет.' });
    }

    const { status, data } = error.response;
    const url = error.config?.url || '';

    if (status === 401) {
      // На /auth/ — просто неверный пароль, не редиректим
      if (!url.includes('/auth/')) {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        window.location.href = '/login';
      }
      const message = data?.message || 'Неверный email или пароль.';
      return Promise.reject({ message });
    }

    if (status === 403) {
      return Promise.reject({ message: 'У вас нет прав для этого действия.' });
    }

    if (status === 404) {
      return Promise.reject({ message: 'Запрашиваемые данные не найдены.' });
    }

    if (status === 500) {
      return Promise.reject({ message: 'Ошибка сервера. Попробуйте позже.' });
    }

    // Остальные ошибки — берём текст от бэкенда
    const message = data?.message || 'Произошла ошибка.';
    return Promise.reject({ message });
  }
);

export default api;