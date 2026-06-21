import api from './api';

export const getProfile = () =>
  api.get('/api/student/me').then((r) => r.data);

export const getGrades = (page = 0, size = 20, subjectId) => {
  const params = new URLSearchParams({ page, size });
  if (subjectId) params.append('subjectId', subjectId);
  return api.get(`/api/student/grades?${params}`).then((r) => r.data);
};

export const getCourses = (page = 0, size = 20) =>
  api.get(`/api/student/courses?page=${page}&size=${size}`).then((r) => r.data);

export const getCourseMaterials = (courseId) =>
  api.get(`/api/student/courses/${courseId}/materials`).then((r) => r.data);

export const getTest = (testId) =>
  api.get(`/api/student/tests/${testId}`).then((r) => r.data);

export const submitTest = (testId, answers) =>
  api.post(`/api/student/tests/${testId}/submit`, { answers }).then((r) => r.data);

export const getMyTestResults = () =>
  api.get('/api/student/tests/results').then((r) => r.data);

export const getCourseTests = (courseId) =>
  api.get(`/api/student/courses/${courseId}/tests`).then((r) => r.data);