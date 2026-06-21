import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { getGrades, getSubjects } from '../../api/teacherApi';
import '../student/Student.css';

export default function TeacherGrades() {
  const [grades, setGrades] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [subjectId, setSubjectId] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getSubjects()
      .then(setSubjects)
      .catch((err) => setError(err.message || 'Не удалось загрузить предметы'));
  }, []);

  useEffect(() => {
    setLoading(true);
    setError('');
    getGrades(0, 100, subjectId || undefined)
      .then((data) => setGrades(data.content || []))
      .catch((err) => setError(err.message || 'Не удалось загрузить оценки'))
      .finally(() => setLoading(false));
  }, [subjectId]);

  const formatDate = (s) => new Date(s).toLocaleDateString('ru-RU');
  const selectStyle = { padding: '10px', border: '1px solid var(--border)', borderRadius: 'var(--radius)', fontFamily: 'inherit', fontSize: '14px', minWidth: '200px' };

  return (
    <div>
      <h1 className="dash-title">Журнал оценок</h1>
      <p style={{ color: 'var(--text-muted)', marginBottom: '20px' }}>
        Все оценки, выставленные вами. Чтобы выставить оценку — перейдите в нужный курс.
      </p>
      {error && <div className="alert alert-error">{error}</div>}
      <div className="filters" style={{ marginBottom: '20px' }}>
        <select value={subjectId} onChange={(e) => setSubjectId(e.target.value)} style={selectStyle}>
          <option value="">Все предметы</option>
          {subjects.map((s) => (
            <option key={s.id} value={s.id}>{s.name}</option>
          ))}
        </select>
        <Link to="/teacher/courses" className="btn btn-primary">К курсам</Link>
      </div>
      {loading ? <div className="loader">Загрузка...</div> : grades.length === 0 ? (
        <p className="empty-state">Оценок пока нет</p>
      ) : (
        <table className="data-table">
          <thead>
            <tr>
              <th>Оценка</th>
              <th>Студент</th>
              <th>Предмет</th>
              <th>Курс</th>
              <th>Комментарий</th>
              <th>Дата</th>
            </tr>
          </thead>
          <tbody>
            {grades.map((g) => (
              <tr key={g.id}>
                <td><span className={`grade-badge grade-${g.value}`}>{g.value}</span></td>
                <td>{g.studentName}</td>
                <td>{g.subjectName}</td>
                <td>{g.courseName || '-'}</td>
                <td>{g.comment || '-'}</td>
                <td>{formatDate(g.createdAt)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}