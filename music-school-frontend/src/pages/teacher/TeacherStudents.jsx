import { useState, useEffect, useMemo } from 'react';
import { getCourses, getCourseStudents, getStudentGrades } from '../../api/teacherApi';
import '../student/Student.css';

export default function TeacherStudents() {
  const [courses, setCourses] = useState([]);
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [selected, setSelected] = useState(null);

  useEffect(() => {
    let mounted = true;
    (async () => {
      const myCourses = await getCourses();
      if (!mounted) return;
      setCourses(myCourses);

      const lists = await Promise.all(
        myCourses.map((c) => getCourseStudents(c.id).then((arr) => ({ course: c, students: arr })))
      );

      const map = new Map();
      for (const { course, students: list } of lists) {
        for (const s of list) {
          if (!map.has(s.id)) map.set(s.id, { ...s, courses: [] });
          map.get(s.id).courses.push(course);
        }
      }
      if (mounted) {
        setStudents(Array.from(map.values()));
        setLoading(false);
      }
    })().catch((err) => {
      if (mounted) {
        setError(err.message || 'Не удалось загрузить данные');
        setLoading(false);
      }
    });
    return () => { mounted = false; };
  }, []);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return students;
    return students.filter((s) =>
      `${s.firstName} ${s.lastName} ${s.email}`.toLowerCase().includes(q)
    );
  }, [students, search]);

  if (loading) return <div className="loader">Загрузка...</div>;

  if (selected) {
    return <StudentDetail student={selected} onBack={() => setSelected(null)} />;
  }

  return (
    <div>
      <h1 className="dash-title">Мои студенты</h1>
      <p style={{ color: 'var(--text-muted)', marginBottom: '20px' }}>
        Все студенты, записанные на ваши курсы ({students.length} чел.)
      </p>
      {error && <div className="alert alert-error">{error}</div>}

      {courses.length === 0 ? (
        <p className="empty-state">У вас пока нет курсов</p>
      ) : (
        <>
          <div className="filters">
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Поиск по имени, фамилии или email..."
              style={{ minWidth: '300px' }}
            />
          </div>

          {filtered.length === 0 ? (
            <p className="empty-state">Студенты не найдены</p>
          ) : (
            <table className="data-table">
              <thead>
                <tr>
                  <th>Фамилия</th>
                  <th>Имя</th>
                  <th>Email</th>
                  <th>Телефон</th>
                  <th>Курсов</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((s) => (
                  <tr key={s.id}>
                    <td>{s.lastName}</td>
                    <td>{s.firstName}</td>
                    <td>{s.email}</td>
                    <td>{s.phone || '-'}</td>
                    <td>{s.courses.length}</td>
                    <td>
                      <button
                        className="btn btn-outline"
                        style={{ padding: '6px 12px', fontSize: '12px' }}
                        onClick={() => setSelected(s)}
                      >
                        Подробнее
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </>
      )}
    </div>
  );
}

function StudentDetail({ student, onBack }) {
  const [grades, setGrades] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getStudentGrades(student.id)
      .then((data) => setGrades(data.content || []))
      .catch((err) => setError(err.message || 'Не удалось загрузить оценки'))
      .finally(() => setLoading(false));
  }, [student.id]);

  const formatDate = (s) => new Date(s).toLocaleDateString('ru-RU');

  return (
    <div>
      <button className="btn btn-outline" onClick={onBack} style={{ marginBottom: '20px' }}>
        ← Назад к списку
      </button>
      <h1 className="dash-title">{student.lastName} {student.firstName}</h1>

      <div className="card" style={{ marginBottom: '24px' }}>
        <h3 style={{ marginBottom: '12px' }}>Контакты</h3>
        <p><strong>Email:</strong> {student.email}</p>
        <p><strong>Телефон:</strong> {student.phone || '-'}</p>
      </div>

      <div className="card" style={{ marginBottom: '24px' }}>
        <h3 style={{ marginBottom: '12px' }}>Записан на курсы ({student.courses.length})</h3>
        {student.courses.length === 0 ? (
          <p style={{ color: 'var(--text-muted)' }}>-</p>
        ) : (
          <ul style={{ paddingLeft: '20px' }}>
            {student.courses.map((c) => (
              <li key={c.id} style={{ marginBottom: '6px' }}>
                <strong>{c.title}</strong>
                <span style={{ color: 'var(--text-muted)', marginLeft: '8px' }}>({c.subjectName})</span>
              </li>
            ))}
          </ul>
        )}
      </div>

      <h3 style={{ marginBottom: '12px' }}>Его оценки</h3>
      {error && <div className="alert alert-error">{error}</div>}
      {loading ? <div className="loader">Загрузка...</div> : grades.length === 0 ? (
        <p className="empty-state">Оценок ещё нет</p>
      ) : (
        <table className="data-table">
          <thead>
            <tr>
              <th>Оценка</th>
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