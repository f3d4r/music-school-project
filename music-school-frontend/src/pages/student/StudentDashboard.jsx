import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { getProfile, getGrades, getCourses } from '../../api/studentApi';
import './Student.css';

export default function StudentDashboard() {
  const [profile, setProfile] = useState(null);
  const [recentGrades, setRecentGrades] = useState([]);
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([
      getProfile(),
      getGrades(0, 5),
      getCourses(0, 5),
    ])
      .then(([prof, grades, coursesData]) => {
        setProfile(prof);
        setRecentGrades(grades.content || []);
        setCourses(coursesData.content || []);
      })
      .catch((err) => setError(err.message || 'Не удалось загрузить данные'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="loader">Загрузка...</div>;

  return (
    <div>
      <h1 className="dash-title">Личный кабинет ученика</h1>
      {error && <div className="alert alert-error">{error}</div>}
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px' }}>
        <div className="card">
          <h3 style={{ color: 'var(--primary)', marginBottom: '16px' }}>Мои курсы</h3>
          {courses.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>Курсов пока нет</p>
          ) : (
            courses.map((c) => (
              <div key={c.id} style={{ padding: '10px 0', borderBottom: '1px solid var(--border)' }}>
                <strong>{c.title}</strong>
                <div style={{ fontSize: '13px', color: 'var(--text-muted)' }}>{c.subjectName}</div>
              </div>
            ))
          )}
          <Link to="/student/courses" style={{ color: 'var(--primary)', fontWeight: 500, display: 'inline-block', marginTop: '12px' }}>
            К курсам →
          </Link>
        </div>
        <div className="card">
          <h3 style={{ color: 'var(--primary)', marginBottom: '16px' }}>Последние оценки</h3>
          {recentGrades.length === 0 ? (
            <p style={{ color: 'var(--text-muted)' }}>Оценок ещё нет</p>
          ) : (
            recentGrades.map((g) => (
              <div key={g.id} style={{ display: 'flex', alignItems: 'center', gap: '12px', padding: '10px 0', borderBottom: '1px solid var(--border)' }}>
                <span className={`grade-badge grade-${g.value}`}>{g.value}</span>
                <div>
                  <div>{g.subjectName}</div>
                  <div style={{ fontSize: '13px', color: 'var(--text-muted)' }}>{g.teacherName}</div>
                </div>
              </div>
            ))
          )}
          <Link to="/student/grades" style={{ color: 'var(--primary)', fontWeight: 500, display: 'inline-block', marginTop: '12px' }}>
            К оценкам →
          </Link>
        </div>
      </div>
    </div>
  );
}