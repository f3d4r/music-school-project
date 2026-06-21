import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import {
  IconDashboard, IconGrades, IconCourses, IconTests,
  IconProfile, IconHome, IconStudents, IconSubjects,
  IconNews, IconEvents, IconGallery,
} from './components/Icons';
import LoginPage from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';
import PublicLayout from './components/layout/PublicLayout';
import HomePage from './pages/public/HomePage';
import NewsPage from './pages/public/NewsPage';
import EventsPage from './pages/public/EventsPage';
import GalleryPage from './pages/public/GalleryPage';
import DashboardLayout from './components/layout/DashboardLayout';
import StudentDashboard from './pages/student/StudentDashboard';
import StudentProfile from './pages/student/StudentProfile';
//import StudentSchedule from './pages/student/StudentSchedule';
import StudentGrades from './pages/student/StudentGrades';
import StudentCourses from './pages/student/StudentCourses';
import StudentTakeTest from './pages/student/StudentTakeTest';
import StudentTestResults from './pages/student/StudentTestResults';
import TeacherDashboard from './pages/teacher/TeacherDashboard';
import TeacherStudents from './pages/teacher/TeacherStudents';
import TeacherGrades from './pages/teacher/TeacherGrades';
import TeacherCourses from './pages/teacher/TeacherCourses';
import TeacherCourseDetail from './pages/teacher/TeacherCourseDetail';
import TeacherProfile from './pages/teacher/TeacherProfile';
import AdminDashboard from './pages/admin/AdminDashboard';
import AdminUsers from './pages/admin/AdminUsers';
import AdminSubjects from './pages/admin/AdminSubjects';
import AdminCourses from './pages/admin/AdminCourses';
import AdminNews from './pages/admin/AdminNews';
import AdminEvents from './pages/admin/AdminEvents';
import AdminGallery from './pages/admin/AdminGallery';

// Защита роутов — если не авторизован, редирект на /login
function PrivateRoute({ children, allowedRoles }) {
  const { user, loading } = useAuth();

  if (loading) return <div className="loader">Загрузка...</div>;
  if (!user) return <Navigate to="/login" />;
  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to="/login" />;
  }

  return children;
}

// Если уже авторизован — не показывать логин/регистрацию
function PublicOnlyRoute({ children }) {
  const { user, loading } = useAuth();

  if (loading) return <div className="loader">Загрузка...</div>;
  if (user) {
    switch (user.role) {
      case 'STUDENT': return <Navigate to="/student" />;
      case 'TEACHER': return <Navigate to="/teacher" />;
      case 'ADMIN': return <Navigate to="/admin" />;
      default: return <Navigate to="/" />;
    }
  }

  return children;
}

// Меню для студента
const studentMenu = [
  { to: '/student', label: 'Начало', icon: <IconDashboard />, end: true },
  { to: '/student/grades', label: 'Оценки', icon: <IconGrades /> },
  { to: '/student/courses', label: 'Курсы', icon: <IconCourses /> },
  { to: '/student/test-results', label: 'Тесты', icon: <IconTests /> },
  { to: '/student/profile', label: 'Профиль', icon: <IconProfile /> },
  { to: '/', label: 'Главная страница', icon: <IconHome /> },
];

// Меню для преподавателя
const teacherMenu = [
  { to: '/teacher', label: 'Начало', icon: <IconDashboard />, end: true },
  { to: '/teacher/students', label: 'Студенты', icon: <IconStudents /> },
  { to: '/teacher/grades', label: 'Журнал', icon: <IconGrades /> },
  { to: '/teacher/courses', label: 'Курсы', icon: <IconCourses /> },
  { to: '/teacher/profile', label: 'Профиль', icon: <IconProfile /> },
  { to: '/', label: 'Главная страница', icon: <IconHome /> },
];

// Меню для админа
const adminMenu = [
  { to: '/admin', label: 'Начало', icon: <IconDashboard />, end: true },
  { to: '/admin/users', label: 'Пользователи', icon: <IconStudents /> },
  { to: '/admin/subjects', label: 'Предметы', icon: <IconSubjects /> },
  { to: '/admin/courses', label: 'Курсы', icon: <IconCourses /> },
  { to: '/admin/news', label: 'Новости', icon: <IconNews /> },
  { to: '/admin/events', label: 'Афиша', icon: <IconEvents /> },
  { to: '/admin/gallery', label: 'Галерея', icon: <IconGallery /> },
  { to: '/', label: 'Главная страница', icon: <IconHome /> },
];

// Временная заглушка для админки
function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          {/* Публичная часть */}
          <Route element={<PublicLayout />}>
            <Route path="/" element={<HomePage />} />
            <Route path="/news" element={<NewsPage />} />
            <Route path="/events" element={<EventsPage />} />
            <Route path="/gallery" element={<GalleryPage />} />
          </Route>

          {/* Вход и регистрация */}
          <Route path="/login" element={<PublicOnlyRoute><LoginPage /></PublicOnlyRoute>} />
          <Route path="/register" element={<PublicOnlyRoute><RegisterPage /></PublicOnlyRoute>} />

          {/* ЛК Студента */}
          <Route path="/student" element={
            <PrivateRoute allowedRoles={['STUDENT']}>
              <DashboardLayout menuItems={studentMenu} title="Студент" />
            </PrivateRoute>
          }>
            <Route index element={<StudentDashboard />} />
            
            <Route path="grades" element={<StudentGrades />} />
            <Route path="courses" element={<StudentCourses />} />
            <Route path="tests/:testId" element={<StudentTakeTest />} />
            <Route path="test-results" element={<StudentTestResults />} />
            <Route path="profile" element={<StudentProfile />} />
          </Route>

          {/* ЛК Преподавателя */}
          <Route path="/teacher" element={
            <PrivateRoute allowedRoles={['TEACHER']}>
              <DashboardLayout menuItems={teacherMenu} title="Преподаватель" />
            </PrivateRoute>
          }>
            <Route index element={<TeacherDashboard />} />
            <Route path="students" element={<TeacherStudents />} />
            <Route path="grades" element={<TeacherGrades />} />
            <Route path="courses" element={<TeacherCourses />} />
            <Route path="courses/:id" element={<TeacherCourseDetail />} />
            <Route path="profile" element={<TeacherProfile />} />
          </Route>

          {/* Админка */}
          <Route path="/admin" element={
            <PrivateRoute allowedRoles={['ADMIN']}>
              <DashboardLayout menuItems={adminMenu} title="Админ" />
            </PrivateRoute>
          }>
            <Route index element={<AdminDashboard />} />
            <Route path="users" element={<AdminUsers />} />
            <Route path="subjects" element={<AdminSubjects />} />
            <Route path="courses" element={<AdminCourses />} />
            <Route path="news" element={<AdminNews />} />
            <Route path="events" element={<AdminEvents />} />
            <Route path="gallery" element={<AdminGallery />} />
          </Route>

          {/* 404 */}
          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
