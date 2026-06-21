import api from './api';

export const getUsers = (page = 0, size = 20, role, search) => {
  const params = new URLSearchParams({ page, size });
  if (role) params.append('role', role);
  if (search) params.append('search', search);
  return api.get(`/api/admin/users?${params}`).then((r) => r.data);
};

export const getUserById = (id) =>
  api.get(`/api/admin/users/${id}`).then((r) => r.data);

export const createUser = (data) =>
  api.post('/api/admin/users', data).then((r) => r.data);

export const blockUser = (id) =>
  api.put(`/api/admin/users/${id}/block`).then((r) => r.data);

export const unblockUser = (id) =>
  api.put(`/api/admin/users/${id}/unblock`).then((r) => r.data);

export const deleteUser = (id) =>
  api.delete(`/api/admin/users/${id}`);

// ===== Предметы =====
export const getSubjects = () =>
  api.get('/api/admin/subjects').then((r) => r.data);

export const createSubject = (data) =>
  api.post('/api/admin/subjects', data).then((r) => r.data);

export const deleteSubject = (id) =>
  api.delete(`/api/admin/subjects/${id}`);

// ===== Курсы =====
export const getAllCourses = () =>
  api.get('/api/admin/courses').then((r) => r.data);

export const deleteCourse = (id) =>
  api.delete(`/api/admin/courses/${id}`);

// ===== Новости =====
export const createNews = (data) =>
  api.post('/api/news', data).then((r) => r.data);

export const updateNews = (id, data) =>
  api.put(`/api/news/${id}`, data).then((r) => r.data);

export const deleteNews = (id) =>
  api.delete(`/api/news/${id}`);

// ===== Афиша =====
export const createEvent = (data) =>
  api.post('/api/events', data).then((r) => r.data);

export const updateEvent = (id, data) =>
  api.put(`/api/events/${id}`, data).then((r) => r.data);

export const deleteEvent = (id) =>
  api.delete(`/api/events/${id}`);

// ===== Галерея =====
export const createGalleryItem = (data) =>
  api.post('/api/gallery', data).then((r) => r.data);

export const updateGalleryItem = (id, data) =>
  api.put(`/api/gallery/${id}`, data).then((r) => r.data);

export const deleteGalleryItem = (id) =>
  api.delete(`/api/gallery/${id}`);

// ===== Загрузка изображений =====
export const uploadImage = (file, subFolder = 'public') => {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('subFolder', subFolder);
  return api.post('/api/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }).then((r) => r.data);
};


// ===== Редактирование пользователя =====
export const updateUser = (id, data) =>
  api.put(`/api/admin/users/${id}`, data).then((r) => r.data);
