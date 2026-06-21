import api from './api';

// Новости
export const getNews = (page = 0, size = 10) =>
  api.get(`/api/news?page=${page}&size=${size}`).then((r) => r.data);

export const getNewsById = (id) =>
  api.get(`/api/news/${id}`).then((r) => r.data);

// События
export const getEvents = (page = 0, size = 10) =>
  api.get(`/api/events?page=${page}&size=${size}`).then((r) => r.data);

export const getEventById = (id) =>
  api.get(`/api/events/${id}`).then((r) => r.data);

// Галерея
export const getGallery = (page = 0, size = 12) =>
  api.get(`/api/gallery?page=${page}&size=${size}`).then((r) => r.data);



