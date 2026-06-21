import { useState, useEffect } from 'react';
import { getMyTestResults } from '../../api/studentApi';
import './Student.css';

export default function StudentTestResults() {
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getMyTestResults()
      .then(setResults)
      .catch((err) => setError(err.message || 'Не удалось загрузить результаты'))
      .finally(() => setLoading(false));
  }, []);

  const formatDate = (s) => new Date(s).toLocaleString('ru-RU');

  if (loading) return <div className="loader">Загрузка...</div>;

  return (
    <div>
      <h1 className="dash-title">Мои результаты тестов</h1>
      {error && <div className="alert alert-error">{error}</div>}
      {results.length === 0 && !error ? (
        <p className="empty-state">Вы ещё не проходили ни одного теста</p>
      ) : (
        <table className="data-table">
          <thead>
            <tr>
              <th>Тест</th>
              <th>Балл (%)</th>
              <th>Оценка</th>
              <th>Дата</th>
            </tr>
          </thead>
          <tbody>
            {results.map((r) => (
              <tr key={r.id}>
                <td>{r.testTitle}</td>
                <td><strong>{r.score}%</strong></td>
                <td>
                  {r.teacherGrade != null ? (
                    <span className={`grade-badge grade-${r.teacherGrade}`}>{r.teacherGrade}</span>
                  ) : (
                    <span style={{ color: 'var(--text-muted)' }}>-</span>
                  )}
                </td>
                <td>{formatDate(r.createdAt)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}