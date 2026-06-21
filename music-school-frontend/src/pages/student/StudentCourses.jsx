import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { getCourses, getCourseMaterials, getCourseTests } from '../../api/studentApi';
import MediaViewer from '../../components/MediaViewer';
import './Student.css';

export default function StudentCourses() {
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedCourse, setSelectedCourse] = useState(null);
  const [tab, setTab] = useState('materials');

  const [materials, setMaterials] = useState([]);
  const [tests, setTests] = useState([]);
  const [contentLoading, setContentLoading] = useState(false);

  useEffect(() => {
    getCourses(0, 50)
      .then((data) => setCourses(data.content || []))
      .catch(() => setError('Не удалось загрузить курсы'))
      .finally(() => setLoading(false));
  }, []);

  const openCourse = (course) => {
    setSelectedCourse(course);
    setTab('materials');
    loadCourseContent(course.id);
  };

  const loadCourseContent = (courseId) => {
    setContentLoading(true);
    Promise.all([
      getCourseMaterials(courseId).then(setMaterials).catch(() => setMaterials([])),
      getCourseTests(courseId).then(setTests).catch(() => setTests([])),
    ]).finally(() => setContentLoading(false));
  };

  if (loading) return <div className="loader">Загрузка...</div>;
  if (error) return <div className="alert alert-error">{error}</div>;

  if (selectedCourse) {
    return (
      <div>
        <button className="btn btn-outline" onClick={() => setSelectedCourse(null)} style={{ marginBottom: '20px' }}>
          ← Назад к курсам
        </button>
        <h1 className="dash-title">{selectedCourse.title}</h1>
        <p style={{ color: 'var(--text-muted)', marginBottom: '20px' }}>{selectedCourse.subjectName}</p>

        <div className="tabs">
          <button className={`tab ${tab === 'materials' ? 'active' : ''}`} onClick={() => setTab('materials')}>
            📚 Материалы
          </button>
          <button className={`tab ${tab === 'tests' ? 'active' : ''}`} onClick={() => setTab('tests')}>
            📝 Тесты
          </button>
        </div>

        <div style={{ marginTop: '24px' }}>
          {contentLoading ? <div className="loader">Загрузка...</div> : (
            <>
              {tab === 'materials' && (
                materials.length === 0 ? (
                  <p className="empty-state">Материалов пока нет</p>
                ) : (
                  <div className="content-list">
                    {materials.map((m) => (
                      <div key={m.id} className="card" style={{ marginBottom: '16px' }}>
                        <h3 style={{ color: 'var(--primary)', marginBottom: '8px' }}>{m.title}</h3>
                        {m.text && <p style={{ color: 'var(--text-muted)', marginBottom: '12px', whiteSpace: 'pre-line' }}>{m.text}</p>}
                        {m.filePath && <MediaViewer filePath={m.filePath} />}
                      </div>
                    ))}
                  </div>
                )
              )}

              {tab === 'tests' && (
                tests.length === 0 ? (
                  <p className="empty-state">Тестов пока нет</p>
                ) : (
                  <table className="data-table">
                    <thead>
                      <tr><th>Название</th><th>Вопросов</th><th>Время</th><th></th></tr>
                    </thead>
                    <tbody>
                      {tests.map((t) => (
                        <tr key={t.id}>
                          <td>{t.title}</td>
                          <td>{t.questionCount}</td>
                          <td>{t.timeLimitMinutes > 0 ? `${t.timeLimitMinutes} мин` : 'без ограничения'}</td>
                          <td>
                            <Link to={`/student/tests/${t.id}`} className="btn btn-primary" style={{ padding: '6px 12px', fontSize: '12px' }}>
                              Пройти
                            </Link>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                )
              )}
            </>
          )}
        </div>
      </div>
    );
  }

  return (
    <div>
      <h1 className="dash-title">Мои курсы</h1>
      {courses.length === 0 ? (
        <p className="empty-state">Вы пока не записаны на курсы</p>
      ) : (
        <div className="courses-grid">
          {courses.map((c) => (
            <div key={c.id} className="course-card" onClick={() => openCourse(c)}>
              <h3>{c.title}</h3>
              <span className="course-subject">{c.subjectName}</span>
              {c.description && <p className="course-desc">{c.description}</p>}
              <div className="course-teacher">👨‍🏫 {c.teacherName}</div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
