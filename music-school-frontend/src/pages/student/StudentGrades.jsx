import { useState, useEffect } from 'react';
import { getGrades } from '../../api/studentApi';
import './Student.css';

export default function StudentGrades() {
  const [grades, setGrades] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getGrades(0, 50)
      .then((data) => setGrades(data.content || []))
      .catch(() => setError('Не удалось загрузить оценки'))
      .finally(() => setLoading(false));
  }, []);

  const formatDate = (s) =>
    new Date(s).toLocaleDateString('ru-RU');

  if (loading) return <div className="loader">Загрузка...</div>;
  if (error) return <div className="alert alert-error">{error}</div>;

  return (
    <div>
      <h1 className="dash-title">Журнал оценок</h1>
      {grades.length === 0 ? (
        <p className="empty-state">Оценок пока нет</p>
      ) : (
        <table className="data-table">
          <thead>
            <tr>
              <th>Оценка</th>
              <th>Предмет</th>
              <th>Преподаватель</th>
              <th>Комментарий</th>
              <th>Дата</th>
            </tr>
          </thead>
          <tbody>
            {grades.map((g) => (
              <tr key={g.id}>
                <td>
                  <span className={`grade-badge grade-${g.value}`}>{g.value}</span>
                </td>
                <td>{g.subjectName}</td>
                <td>{g.teacherName}</td>
                <td>{g.comment || '—'}</td>
                <td>{formatDate(g.createdAt)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
