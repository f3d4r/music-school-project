import api from './api';

export const getProfile = () =>
  api.get('/api/teacher/me').then((r) => r.data);

export const getStudents = () =>
  api.get('/api/teacher/students').then((r) => r.data);

export const searchStudents = (search = '', page = 0, size = 50) => {
  const params = new URLSearchParams({ page, size });
  if (search) params.append('search', search);
  return api.get(`/api/teacher/students/search?${params}`).then((r) => r.data);
};

export const getSubjects = () =>
  api.get('/api/teacher/subjects').then((r) => r.data);

export const getStudentGrades = (studentId, page = 0, size = 50) =>
  api.get(`/api/teacher/students/${studentId}/grades?page=${page}&size=${size}`).then((r) => r.data);

export const getGrades = (page = 0, size = 50, subjectId) => {
  const params = new URLSearchParams({ page, size });
  if (subjectId) params.append('subjectId', subjectId);
  return api.get(`/api/teacher/grades?${params}`).then((r) => r.data);
};

export const updateGrade = (id, data) =>
  api.put(`/api/teacher/grades/${id}`, data).then((r) => r.data);

export const deleteGrade = (id) =>
  api.delete(`/api/teacher/grades/${id}`);

export const getCourses = () =>
  api.get('/api/teacher/courses').then((r) => r.data);

export const createCourse = (data) =>
  api.post('/api/teacher/courses', data).then((r) => r.data);

export const updateCourse = (id, data) =>
  api.put(`/api/teacher/courses/${id}`, data).then((r) => r.data);

export const deleteCourse = (id) =>
  api.delete(`/api/teacher/courses/${id}`);

export const getCourseStudents = (courseId) =>
  api.get(`/api/teacher/courses/${courseId}/students`).then((r) => r.data);

export const enrollStudent = (courseId, studentId) =>
  api.post(`/api/teacher/courses/${courseId}/students/${studentId}`);

export const unenrollStudent = (courseId, studentId) =>
  api.delete(`/api/teacher/courses/${courseId}/students/${studentId}`);

export const getCourseGrades = (courseId, page = 0, size = 50) =>
  api.get(`/api/teacher/courses/${courseId}/grades?page=${page}&size=${size}`).then((r) => r.data);

export const createCourseGrade = (courseId, data) =>
  api.post(`/api/teacher/courses/${courseId}/grades`, data).then((r) => r.data);

export const getCourseMaterials = (courseId) =>
  api.get(`/api/teacher/courses/${courseId}/materials`).then((r) => r.data);

export const addCourseMaterial = (courseId, data, file) => {
  const formData = new FormData();
  formData.append('data', new Blob([JSON.stringify(data)], { type: 'application/json' }));
  if (file) formData.append('file', file);
  return api.post(`/api/teacher/courses/${courseId}/materials`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }).then((r) => r.data);
};

export const deleteCourseMaterial = (courseId, materialId) =>
  api.delete(`/api/teacher/courses/${courseId}/materials/${materialId}`);

export const getCourseTests = (courseId) =>
  api.get(`/api/teacher/courses/${courseId}/tests`).then((r) => r.data);

export const createTest = (data) =>
  api.post('/api/teacher/tests', data).then((r) => r.data);

export const getTestResults = (testId) =>
  api.get(`/api/teacher/tests/${testId}/results`).then((r) => r.data);