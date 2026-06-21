import { useState, useEffect } from 'react';
import { getProfile } from '../../api/studentApi';
import './Student.css';

export default function StudentProfile() {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getProfile()
      .then(setProfile)
      .catch(() => setError('Не удалось загрузить профиль'))
      .finally(() => setLoading(false));
  }, []);

  const formatDate = (s) =>
    s ? new Date(s).toLocaleDateString('ru-RU') : '—';

  if (loading) return <div className="loader">Загрузка...</div>;
  if (error) return <div className="alert alert-error">{error}</div>;

  return (
    <div>
      <h1 className="dash-title">Мой профиль</h1>
      <div className="profile-card">
        <div className="profile-row">
          <span className="label">Email</span>
          <span className="value">{profile.email}</span>
        </div>
        <div className="profile-row">
          <span className="label">Имя</span>
          <span className="value">{profile.firstName}</span>
        </div>
        <div className="profile-row">
          <span className="label">Фамилия</span>
          <span className="value">{profile.lastName}</span>
        </div>
        <div className="profile-row">
          <span className="label">Телефон</span>
          <span className="value">{profile.phone || '—'}</span>
        </div>
        <div className="profile-row">
          <span className="label">Роль</span>
          <span className="value">{profile.role}</span>
        </div>
        <div className="profile-row">
          <span className="label">Дата регистрации</span>
          <span className="value">{formatDate(profile.createdAt)}</span>
        </div>
      </div>
    </div>
  );
}
