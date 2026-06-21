import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { getCourses, createCourse, deleteCourse, getSubjects } from '../../api/teacherApi';
import '../student/Student.css';

export default function TeacherCourses() {
  const navigate = useNavigate();
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [subjects, setSubjects] = useState([]);
  const [formData, setFormData] = useState({ title: '', description: '', subjectId: '' });
  const [formError, setFormError] = useState('');

  const load = () => {
    setLoading(true);
    getCourses().then(setCourses).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const openForm = () => {
    setShowForm(true);
    getSubjects().then(setSubjects);
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    setFormError('');
    try {
      await createCourse({
        title: formData.title,
        description: formData.description || null,
        subjectId: Number(formData.subjectId),
      });
      setShowForm(false);
      setFormData({ title: '', description: '', subjectId: '' });
      load();
    } catch (err) {
      setFormError(err.response?.data?.message || 'Ошибка');
    }
  };

  const handleDelete = async (e, id) => {
    e.stopPropagation();
    if (!confirm('Удалить курс? Все материалы и оценки тоже удалятся.')) return;
    await deleteCourse(id);
    load();
  };

  const selectStyle = { width: '100%', padding: '10px', border: '1px solid var(--border)', borderRadius: 'var(--radius)', fontFamily: 'inherit', fontSize: '14px' };

  if (loading) return <div className="loader">Загрузка...</div>;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <h1 className="dash-title" style={{ marginBottom: 0 }}>Мои курсы</h1>
        <button className="btn btn-primary" onClick={openForm}>+ Создать курс</button>
      </div>

      {showForm && (
        <div className="card" style={{ marginBottom: '24px' }}>
          <h3 style={{ marginBottom: '16px' }}>Новый курс</h3>
          {formError && <div className="alert alert-error">{formError}</div>}
          <form onSubmit={handleCreate}>
            <div className="form-group">
              <label>Название</label>
              <input value={formData.title} onChange={(e) => setFormData({ ...formData, title: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Описание</label>
              <input value={formData.description} onChange={(e) => setFormData({ ...formData, description: e.target.value })} />
            </div>
            <div className="form-group">
              <label>Предмет</label>
              <select value={formData.subjectId} onChange={(e) => setFormData({ ...formData, subjectId: e.target.value })} required style={selectStyle}>
                <option value="">Выберите предмет</option>
                {subjects.map((s) => (
                  <option key={s.id} value={s.id}>{s.name}</option>
                ))}
              </select>
            </div>
            <div style={{ display: 'flex', gap: '12px' }}>
              <button type="submit" className="btn btn-primary">Создать</button>
              <button type="button" className="btn btn-outline" onClick={() => setShowForm(false)}>Отмена</button>
            </div>
          </form>
        </div>
      )}

      {courses.length === 0 ? (
        <p className="empty-state">Курсов пока нет. Создайте первый!</p>
      ) : (
        <div className="courses-grid">
          {courses.map((c) => (
            <div
              key={c.id}
              className="course-card"
              style={{ cursor: 'pointer' }}
              onClick={() => navigate(`/teacher/courses/${c.id}`)}
            >
              <h3>{c.title}</h3>
              <span className="course-subject">{c.subjectName}</span>
              {c.description && <p className="course-desc">{c.description}</p>}
              <div style={{ display: 'flex', gap: '8px', marginTop: '12px' }}>
                <button
                  className="btn btn-primary"
                  style={{ padding: '6px 12px', fontSize: '12px', flex: 1 }}
                  onClick={(e) => { e.stopPropagation(); navigate(`/teacher/courses/${c.id}`); }}
                >
                  Открыть
                </button>
                <button
                  className="btn btn-outline"
                  style={{ padding: '6px 12px', fontSize: '12px', borderColor: 'var(--error)', color: 'var(--error)' }}
                  onClick={(e) => handleDelete(e, c.id)}
                >
                  Удалить
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
