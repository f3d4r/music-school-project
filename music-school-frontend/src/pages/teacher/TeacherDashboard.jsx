import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { getProfile, getStudents, getCourses } from '../../api/teacherApi';
import '../student/Student.css';

export default function TeacherDashboard() {
  const [profile, setProfile] = useState(null);
  const [students, setStudents] = useState([]);
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([getProfile(), getStudents(), getCourses()])
      .then(([prof, stud, crs]) => {
        setProfile(prof);
        setStudents(stud);
        setCourses(crs);
      })
      .catch((err) => setError(err.message || 'Не удалось загрузить данные'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="loader">Загрузка...</div>;

  return (
    <div>
      <h1 className="dash-title">Личный кабинет учителя</h1>
      {error && <div className="alert alert-error">{error}</div>}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px' }}>
        <div className="card">
          <h3 style={{ color: 'var(--primary)', marginBottom: '16px' }}>Мои курсы ({courses.length})</h3>
          {courses.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>Курсов пока нет</p>
          ) : (
            courses.slice(0, 5).map((c) => (
              <div key={c.id} style={{ padding: '8px 0', borderBottom: '1px solid var(--border)' }}>
                <strong>{c.title}</strong>
                <span style={{ fontSize: '12px', color: 'var(--text-muted)', marginLeft: '8px' }}>{c.subjectName}</span>
              </div>
            ))
          )}
          {courses.length > 5 && <p style={{ color: 'var(--text-muted)', marginTop: '8px' }}>и ещё {courses.length - 5}...</p>}
          <Link to="/teacher/courses" style={{ color: 'var(--primary)', fontWeight: 500, display: 'inline-block', marginTop: '12px' }}>Все курсы →</Link>
        </div>
        <div className="card">
          <h3 style={{ color: 'var(--primary)', marginBottom: '16px' }}>Мои студенты ({students.length})</h3>
          {students.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>Студентов пока нет</p>
          ) : (
            students.slice(0, 5).map((s) => (
              <div key={s.id} style={{ padding: '8px 0', borderBottom: '1px solid var(--border)' }}>
                {s.lastName} {s.firstName}
                <span style={{ fontSize: '12px', color: 'var(--text-muted)', marginLeft: '8px' }}>{s.email}</span>
              </div>
            ))
          )}
          {students.length > 5 && <p style={{ color: 'var(--text-muted)', marginTop: '8px' }}>и ещё {students.length - 5}...</p>}
          <Link to="/teacher/students" style={{ color: 'var(--primary)', fontWeight: 500, display: 'inline-block', marginTop: '12px' }}>Все студенты →</Link>
        </div>
      </div>
    </div>
  );
}