import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { getUsers } from '../../api/adminApi';
import '../student/Student.css';

export default function AdminDashboard() {
  const [stats, setStats] = useState({ total: 0, students: 0, teachers: 0, admins: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([
      getUsers(0, 1, null, null),
      getUsers(0, 1, 'STUDENT', null),
      getUsers(0, 1, 'TEACHER', null),
      getUsers(0, 1, 'ADMIN', null),
    ])
      .then(([all, students, teachers, admins]) => {
        setStats({
          total:    all.totalElements      || 0,
          students: students.totalElements || 0,
          teachers: teachers.totalElements || 0,
          admins:   admins.totalElements   || 0,
        });
      })
      .catch((err) => setError(err.message || 'Не удалось загрузить статистику'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="loader">Загрузка...</div>;

  return (
    <div>
      <h1 className="dash-title">Панель администратора</h1>
      {error && <div className="alert alert-error">{error}</div>}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '20px', marginBottom: '32px' }}>
        <div className="card" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '32px', fontWeight: '700', color: 'var(--primary)' }}>{stats.total}</div>
          <div style={{ color: 'var(--text-muted)', marginTop: '4px' }}>Всего пользователей</div>
        </div>
        <div className="card" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '32px', fontWeight: '700', color: 'var(--primary)' }}>{stats.students}</div>
          <div style={{ color: 'var(--text-muted)', marginTop: '4px' }}>Студентов</div>
        </div>
        <div className="card" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '32px', fontWeight: '700', color: 'var(--primary)' }}>{stats.teachers}</div>
          <div style={{ color: 'var(--text-muted)', marginTop: '4px' }}>Преподавателей</div>
        </div>
        <div className="card" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '32px', fontWeight: '700', color: 'var(--primary)' }}>{stats.admins}</div>
          <div style={{ color: 'var(--text-muted)', marginTop: '4px' }}>Админов</div>
        </div>
      </div>
      <div className="card">
        <h3 style={{ color: 'var(--primary)', marginBottom: '12px' }}>Быстрые действия</h3>
        <div style={{ display: 'flex', gap: '12px' }}>
          <Link to="/admin/users" className="btn btn-primary">Управление пользователями</Link>
        </div>
      </div>
    </div>
  );
}