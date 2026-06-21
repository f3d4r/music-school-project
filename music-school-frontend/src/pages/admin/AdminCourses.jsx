import { useState, useEffect, useMemo } from 'react';
import { getAllCourses, deleteCourse } from '../../api/adminApi';
import '../student/Student.css';

export default function AdminCourses() {
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');

  const load = () => {
    setLoading(true);
    setError('');
    getAllCourses()
      .then(setCourses)
      .catch((err) => setError(err.message || 'Не удалось загрузить курсы'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return courses;
    return courses.filter((c) =>
      `${c.title} ${c.subjectName} ${c.teacherName} ${c.teacherEmail}`.toLowerCase().includes(q)
    );
  }, [courses, search]);

  const handleDelete = async (course) => {
    if (!confirm(`Удалить курс <${course.title}>?\n\nВместе с ним удалятся все материалы, оценки этого курса и список студентов. Действие необратимо.`)) return;
    try {
      await deleteCourse(course.id);
      load();
    } catch (err) {
      alert(err.message || 'Не удалось удалить курс');
    }
  };

  if (loading) return <div className="loader">Загрузка...</div>;

  return (
    <div>
      {error && <div className="alert alert-error">{error}</div>}
      <h1 className="dash-title">Все курсы школы</h1>
      <p style={{ color: 'var(--text-muted)', marginBottom: '20px' }}>
        Всего курсов: {courses.length}
      </p>

      <div className="filters">
        <input
          type="text"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Поиск по названию, предмету, преподавателю..."
          style={{ minWidth: '320px' }}
        />
      </div>

      {filtered.length === 0 ? (
        <p className="empty-state">Курсы не найдены</p>
      ) : (
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Название</th>
              <th>Предмет</th>
              <th>Преподаватель</th>
              <th>Студентов</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {filtered.map((c) => (
              <tr key={c.id}>
                <td>{c.id}</td>
                <td>
                  <strong>{c.title}</strong>
                  {c.description && (
                    <div style={{ color: 'var(--text-muted)', fontSize: '12px', marginTop: '4px' }}>
                      {c.description}
                    </div>
                  )}
                </td>
                <td>{c.subjectName}</td>
                <td>
                  {c.teacherName}
                  <div style={{ color: 'var(--text-muted)', fontSize: '12px' }}>{c.teacherEmail}</div>
                </td>
                <td>{c.studentsCount}</td>
                <td>
                  <button
                    className="btn btn-outline"
                    style={{ padding: '4px 10px', fontSize: '12px', borderColor: 'var(--error)', color: 'var(--error)' }}
                    onClick={() => handleDelete(c)}
                  >
                    Удалить
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}