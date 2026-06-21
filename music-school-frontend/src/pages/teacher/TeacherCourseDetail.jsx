import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import {
  getCourses, updateCourse,
  getCourseStudents, searchStudents, enrollStudent, unenrollStudent,
  getCourseMaterials, addCourseMaterial, deleteCourseMaterial,
  getCourseGrades, createCourseGrade, updateGrade, deleteGrade,
  getCourseTests, createTest, getTestResults,
} from '../../api/teacherApi';
import MediaViewer from '../../components/MediaViewer';
import '../student/Student.css';

export default function TeacherCourseDetail() {
  const { id } = useParams();
  const courseId = Number(id);
  const navigate = useNavigate();

  const [course, setCourse] = useState(null);
  const [loading, setLoading] = useState(true);
  const [tab, setTab] = useState('info');

  // загружаем курс из списка (бэк пока не имеет /courses/{id} GET)
  useEffect(() => {
    getCourses()
      .then((all) => {
        const found = all.find((c) => c.id === courseId);
        if (!found) {
          navigate('/teacher/courses');
          return;
        }
        setCourse(found);
      })
      .finally(() => setLoading(false));
  }, [courseId, navigate]);

  if (loading) return <div className="loader">Загрузка...</div>;
  if (!course) return null;

  return (
    <div>
      <Link to="/teacher/courses" className="btn btn-outline" style={{ marginBottom: '20px', display: 'inline-block' }}>
        ← К списку курсов
      </Link>
      <h1 className="dash-title" style={{ marginBottom: '8px' }}>{course.title}</h1>
      <p style={{ color: 'var(--text-muted)', marginBottom: '24px' }}>{course.subjectName}</p>

      <div className="tabs">
        <button className={`tab ${tab === 'info' ? 'active' : ''}`} onClick={() => setTab('info')}>📋 Информация</button>
        <button className={`tab ${tab === 'students' ? 'active' : ''}`} onClick={() => setTab('students')}>👥 Студенты</button>
        <button className={`tab ${tab === 'materials' ? 'active' : ''}`} onClick={() => setTab('materials')}>📚 Материалы</button>
        <button className={`tab ${tab === 'grades' ? 'active' : ''}`} onClick={() => setTab('grades')}>📊 Журнал</button>
        <button className={`tab ${tab === 'tests' ? 'active' : ''}`} onClick={() => setTab('tests')}>📝 Тесты</button>
      </div>

      <div style={{ marginTop: '24px' }}>
        {tab === 'info' && <InfoTab course={course} onUpdated={setCourse} />}
        {tab === 'students' && <StudentsTab courseId={courseId} />}
        {tab === 'materials' && <MaterialsTab courseId={courseId} />}
        {tab === 'grades' && <GradesTab courseId={courseId} />}
        {tab === 'tests' && <TestsTab courseId={courseId} />}
      </div>
    </div>
  );
}

// =============== ВКЛАДКА: ИНФОРМАЦИЯ ===============
function InfoTab({ course, onUpdated }) {
  const [editing, setEditing] = useState(false);
  const [form, setForm] = useState({ title: course.title, description: course.description || '' });
  const [error, setError] = useState('');

  const handleSave = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const updated = await updateCourse(course.id, {
        title: form.title,
        description: form.description || null,
      });
      onUpdated({ ...course, ...updated });
      setEditing(false);
    } catch (err) {
      setError(err.response?.data?.message || 'Ошибка сохранения');
    }
  };

  if (editing) {
    return (
      <div className="card">
        {error && <div className="alert alert-error">{error}</div>}
        <form onSubmit={handleSave}>
          <div className="form-group">
            <label>Название</label>
            <input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          </div>
          <div className="form-group">
            <label>Описание</label>
            <input value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          </div>
          <div style={{ display: 'flex', gap: '12px' }}>
            <button type="submit" className="btn btn-primary">Сохранить</button>
            <button type="button" className="btn btn-outline" onClick={() => setEditing(false)}>Отмена</button>
          </div>
        </form>
      </div>
    );
  }

  return (
    <div className="card">
      <p><strong>Предмет:</strong> {course.subjectName}</p>
      <p><strong>Преподаватель:</strong> {course.teacherName}</p>
      <p><strong>Описание:</strong> {course.description || '—'}</p>
      <button className="btn btn-primary" style={{ marginTop: '12px' }} onClick={() => setEditing(true)}>
        Редактировать
      </button>
    </div>
  );
}

// =============== ВКЛАДКА: СТУДЕНТЫ ===============
function StudentsTab({ courseId }) {
  const [enrolled, setEnrolled] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showSearch, setShowSearch] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [searchResults, setSearchResults] = useState([]);

  const load = () => {
    setLoading(true);
    getCourseStudents(courseId).then(setEnrolled).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, [courseId]);

  useEffect(() => {
    if (!showSearch) return;
    const timer = setTimeout(() => {
      searchStudents(searchTerm).then((data) => setSearchResults(data.content || []));
    }, 300);
    return () => clearTimeout(timer);
  }, [searchTerm, showSearch]);

  const handleEnroll = async (studentId) => {
    await enrollStudent(courseId, studentId);
    load();
  };

  const handleUnenroll = async (studentId) => {
    if (!confirm('Отчислить студента с курса?')) return;
    await unenrollStudent(courseId, studentId);
    load();
  };

  // отфильтруем уже записанных из результатов поиска
  const enrolledIds = new Set(enrolled.map((s) => s.id));
  const availableToEnroll = searchResults.filter((s) => !enrolledIds.has(s.id));

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ margin: 0 }}>Записаны на курс ({enrolled.length})</h3>
        <button className="btn btn-primary" onClick={() => setShowSearch(!showSearch)}>
          {showSearch ? 'Скрыть' : '+ Записать студента'}
        </button>
      </div>

      {showSearch && (
        <div className="card" style={{ marginBottom: '24px' }}>
          <h4 style={{ marginBottom: '12px' }}>Поиск студентов школы</h4>
          <input
            type="text"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            placeholder="Имя, фамилия или email..."
            style={{ marginBottom: '12px' }}
          />
          {availableToEnroll.length === 0 ? (
            <p className="empty-state" style={{ padding: '20px' }}>
              {searchTerm ? 'Нет совпадений или все уже записаны' : 'Введите запрос для поиска'}
            </p>
          ) : (
            <table className="data-table">
              <thead>
                <tr><th>Фамилия</th><th>Имя</th><th>Email</th><th></th></tr>
              </thead>
              <tbody>
                {availableToEnroll.map((s) => (
                  <tr key={s.id}>
                    <td>{s.lastName}</td>
                    <td>{s.firstName}</td>
                    <td>{s.email}</td>
                    <td>
                      <button className="btn btn-primary" style={{ padding: '6px 12px', fontSize: '12px' }} onClick={() => handleEnroll(s.id)}>
                        Записать
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}

      {loading ? <div className="loader">Загрузка...</div> : enrolled.length === 0 ? (
        <p className="empty-state">На курс пока никто не записан</p>
      ) : (
        <table className="data-table">
          <thead>
            <tr><th>Фамилия</th><th>Имя</th><th>Email</th><th>Телефон</th><th></th></tr>
          </thead>
          <tbody>
            {enrolled.map((s) => (
              <tr key={s.id}>
                <td>{s.lastName}</td>
                <td>{s.firstName}</td>
                <td>{s.email}</td>
                <td>{s.phone || '—'}</td>
                <td>
                  <button className="btn btn-outline" style={{ padding: '6px 12px', fontSize: '12px', borderColor: 'var(--error)', color: 'var(--error)' }} onClick={() => handleUnenroll(s.id)}>
                    Отчислить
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

// =============== ВКЛАДКА: МАТЕРИАЛЫ ===============
function MaterialsTab({ courseId }) {
  const [materials, setMaterials] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ title: '', text: '', orderIndex: 0 });
  const [file, setFile] = useState(null);
  const [error, setError] = useState('');

  const load = () => {
    setLoading(true);
    getCourseMaterials(courseId).then(setMaterials).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, [courseId]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await addCourseMaterial(courseId, {
        title: form.title,
        text: form.text || null,
        orderIndex: Number(form.orderIndex) || 0,
      }, file);
      setForm({ title: '', text: '', orderIndex: 0 });
      setFile(null);
      setShowForm(false);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Ошибка загрузки');
    }
  };

  const handleDelete = async (materialId) => {
    if (!confirm('Удалить материал?')) return;
    await deleteCourseMaterial(courseId, materialId);
    load();
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ margin: 0 }}>Материалы курса</h3>
        <button className="btn btn-primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? 'Скрыть' : '+ Добавить материал'}
        </button>
      </div>

      {showForm && (
        <div className="card" style={{ marginBottom: '24px' }}>
          {error && <div className="alert alert-error">{error}</div>}
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Название</label>
              <input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Текст / описание</label>
              <textarea
                value={form.text}
                onChange={(e) => setForm({ ...form, text: e.target.value })}
                rows="4"
                style={{ width: '100%', padding: '10px', border: '1px solid var(--border)', borderRadius: 'var(--radius)', fontFamily: 'inherit', fontSize: '14px', resize: 'vertical' }}
              />
            </div>
            <div className="form-group">
              <label>Файл (необязательно)</label>
              <input type="file" onChange={(e) => setFile(e.target.files[0])} />
            </div>
            <div className="form-group">
              <label>Порядок</label>
              <input type="number" value={form.orderIndex} onChange={(e) => setForm({ ...form, orderIndex: e.target.value })} />
            </div>
            <div style={{ display: 'flex', gap: '12px' }}>
              <button type="submit" className="btn btn-primary">Сохранить</button>
              <button type="button" className="btn btn-outline" onClick={() => setShowForm(false)}>Отмена</button>
            </div>
          </form>
        </div>
      )}

      {loading ? <div className="loader">Загрузка...</div> : materials.length === 0 ? (
        <p className="empty-state">Материалов пока нет</p>
      ) : (
        materials.map((m) => (
          <div key={m.id} className="card" style={{ marginBottom: '12px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
              <div style={{ flex: 1 }}>
                <h4 style={{ color: 'var(--primary)', marginBottom: '6px' }}>{m.title}</h4>
                {m.text && <p style={{ color: 'var(--text-muted)', margin: '8px 0' }}>{m.text}</p>}
                {m.filePath && <MediaViewer filePath={m.filePath} />}
              </div>
              <button
                className="btn btn-outline"
                style={{ padding: '6px 12px', fontSize: '12px', borderColor: 'var(--error)', color: 'var(--error)' }}
                onClick={() => handleDelete(m.id)}
              >
                Удалить
              </button>
            </div>
          </div>
        ))
      )}
    </div>
  );
}

// =============== ВКЛАДКА: ЖУРНАЛ ===============
function GradesTab({ courseId }) {
  const [grades, setGrades] = useState([]);
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ studentId: '', value: '5', comment: '' });
  const [error, setError] = useState('');

  // редактирование инлайн
  const [editingId, setEditingId] = useState(null);
  const [editForm, setEditForm] = useState({ value: '5', comment: '' });

  const load = () => {
    setLoading(true);
    Promise.all([
      getCourseGrades(courseId).then((data) => setGrades(data.content || [])),
      getCourseStudents(courseId).then(setStudents),
    ]).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, [courseId]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await createCourseGrade(courseId, {
        studentId: Number(form.studentId),
        value: Number(form.value),
        comment: form.comment || null,
      });
      setForm({ studentId: '', value: '5', comment: '' });
      setShowForm(false);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Ошибка');
    }
  };

  const startEdit = (g) => {
    setEditingId(g.id);
    setEditForm({ value: String(g.value), comment: g.comment || '' });
  };

  const cancelEdit = () => {
    setEditingId(null);
    setEditForm({ value: '5', comment: '' });
  };

  const saveEdit = async (gradeId) => {
    try {
      await updateGrade(gradeId, {
        value: Number(editForm.value),
        comment: editForm.comment || null,
      });
      cancelEdit();
      load();
    } catch (err) {
      alert(err.response?.data?.message || 'Ошибка сохранения');
    }
  };

  const handleDelete = async (gradeId) => {
    if (!confirm('Удалить оценку?')) return;
    try {
      await deleteGrade(gradeId);
      load();
    } catch (err) {
      alert(err.response?.data?.message || 'Ошибка удаления');
    }
  };

  const formatDate = (s) => new Date(s).toLocaleDateString('ru-RU');
  const selectStyle = { width: '100%', padding: '10px', border: '1px solid var(--border)', borderRadius: 'var(--radius)', fontFamily: 'inherit', fontSize: '14px' };
  const inlineSelect = { padding: '4px 8px', border: '1px solid var(--border)', borderRadius: 'var(--radius)', fontSize: '13px' };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ margin: 0 }}>Журнал курса</h3>
        <button
          className="btn btn-primary"
          onClick={() => setShowForm(!showForm)}
          disabled={students.length === 0}
          title={students.length === 0 ? 'Сначала запишите студентов на курс' : ''}
        >
          {showForm ? 'Скрыть' : '+ Поставить оценку'}
        </button>
      </div>

      {students.length === 0 && (
        <p className="empty-state" style={{ marginBottom: '20px' }}>
          На курс не записан ни один студент. Перейдите на вкладку «Студенты», чтобы записать.
        </p>
      )}

      {showForm && (
        <div className="card" style={{ marginBottom: '24px' }}>
          {error && <div className="alert alert-error">{error}</div>}
          <form onSubmit={handleSubmit} style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
            <div className="form-group" style={{ gridColumn: '1 / -1' }}>
              <label>Студент</label>
              <select value={form.studentId} onChange={(e) => setForm({ ...form, studentId: e.target.value })} required style={selectStyle}>
                <option value="">Выберите студента</option>
                {students.map((s) => (
                  <option key={s.id} value={s.id}>{s.lastName} {s.firstName} ({s.email})</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label>Оценка</label>
              <select value={form.value} onChange={(e) => setForm({ ...form, value: e.target.value })} style={selectStyle}>
                <option value="5">5</option>
                <option value="4">4</option>
                <option value="3">3</option>
                <option value="2">2</option>
                <option value="1">1</option>
              </select>
            </div>
            <div className="form-group">
              <label>Комментарий</label>
              <input value={form.comment} onChange={(e) => setForm({ ...form, comment: e.target.value })} placeholder="Необязательно" />
            </div>
            <div style={{ gridColumn: '1 / -1', display: 'flex', gap: '12px' }}>
              <button type="submit" className="btn btn-primary">Сохранить</button>
              <button type="button" className="btn btn-outline" onClick={() => setShowForm(false)}>Отмена</button>
            </div>
          </form>
        </div>
      )}

      {loading ? <div className="loader">Загрузка...</div> : grades.length === 0 ? (
        <p className="empty-state">Оценок пока нет</p>
      ) : (
        <table className="data-table">
          <thead>
            <tr><th>Оценка</th><th>Студент</th><th>Комментарий</th><th>Дата</th><th></th></tr>
          </thead>
          <tbody>
            {grades.map((g) => (
              <tr key={g.id}>
                {editingId === g.id ? (
                  <>
                    <td>
                      <select value={editForm.value} onChange={(e) => setEditForm({ ...editForm, value: e.target.value })} style={inlineSelect}>
                        <option value="5">5</option>
                        <option value="4">4</option>
                        <option value="3">3</option>
                        <option value="2">2</option>
                        <option value="1">1</option>
                      </select>
                    </td>
                    <td>{g.studentName}</td>
                    <td>
                      <input
                        value={editForm.comment}
                        onChange={(e) => setEditForm({ ...editForm, comment: e.target.value })}
                        style={{ width: '100%', padding: '4px 8px', fontSize: '13px' }}
                      />
                    </td>
                    <td>{formatDate(g.createdAt)}</td>
                    <td>
                      <button className="btn btn-primary" style={{ padding: '4px 10px', fontSize: '12px', marginRight: '6px' }} onClick={() => saveEdit(g.id)}>OK</button>
                      <button className="btn btn-outline" style={{ padding: '4px 10px', fontSize: '12px' }} onClick={cancelEdit}>✕</button>
                    </td>
                  </>
                ) : (
                  <>
                    <td><span className={`grade-badge grade-${g.value}`}>{g.value}</span></td>
                    <td>{g.studentName}</td>
                    <td>{g.comment || '—'}</td>
                    <td>{formatDate(g.createdAt)}</td>
                    <td style={{ whiteSpace: 'nowrap' }}>
                      <button className="btn btn-outline" style={{ padding: '4px 10px', fontSize: '12px', marginRight: '6px' }} onClick={() => startEdit(g)}>
                        Изменить
                      </button>
                      <button
                        className="btn btn-outline"
                        style={{ padding: '4px 10px', fontSize: '12px', borderColor: 'var(--error)', color: 'var(--error)' }}
                        onClick={() => handleDelete(g.id)}
                      >
                        Удалить
                      </button>
                    </td>
                  </>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

// =============== ВКЛАДКА: ТЕСТЫ ===============
function TestsTab({ courseId }) {
  const [tests, setTests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [view, setView] = useState('list'); // 'list' | 'create' | 'results'
  const [selectedTest, setSelectedTest] = useState(null);

  const load = () => {
    setLoading(true);
    getCourseTests(courseId).then(setTests).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, [courseId]);

  const openResults = (test) => {
    setSelectedTest(test);
    setView('results');
  };

  if (view === 'create') {
    return (
      <CreateTestForm
        courseId={courseId}
        onCancel={() => setView('list')}
        onCreated={() => { setView('list'); load(); }}
      />
    );
  }

  if (view === 'results' && selectedTest) {
    return (
      <TestResultsView
        test={selectedTest}
        onBack={() => { setView('list'); setSelectedTest(null); }}
      />
    );
  }

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ margin: 0 }}>Тесты курса</h3>
        <button className="btn btn-primary" onClick={() => setView('create')}>+ Создать тест</button>
      </div>

      {loading ? <div className="loader">Загрузка...</div> : tests.length === 0 ? (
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
                  <button className="btn btn-outline" style={{ padding: '6px 12px', fontSize: '12px' }} onClick={() => openResults(t)}>
                    Результаты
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

// ----- Форма создания теста -----
function CreateTestForm({ courseId, onCancel, onCreated }) {
  const [title, setTitle] = useState('');
  const [timeLimit, setTimeLimit] = useState(0);
  const [questions, setQuestions] = useState([newQuestion()]);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  function newQuestion() {
    return {
      text: '',
      type: 'SINGLE_CHOICE',
      options: [
        { text: '', correct: false },
        { text: '', correct: false },
      ],
    };
  }

  const updateQ = (idx, patch) => {
    setQuestions((qs) => qs.map((q, i) => (i === idx ? { ...q, ...patch } : q)));
  };

  const updateOpt = (qIdx, oIdx, patch) => {
    setQuestions((qs) =>
      qs.map((q, i) => {
        if (i !== qIdx) return q;
        const options = q.options.map((o, j) => (j === oIdx ? { ...o, ...patch } : o));
        // для SINGLE_CHOICE — только один correct
        if (q.type === 'SINGLE_CHOICE' && patch.correct) {
          return { ...q, options: options.map((o, j) => ({ ...o, correct: j === oIdx })) };
        }
        return { ...q, options };
      })
    );
  };

  const addQuestion = () => setQuestions((qs) => [...qs, newQuestion()]);
  const removeQuestion = (idx) => setQuestions((qs) => qs.filter((_, i) => i !== idx));
  const addOption = (qIdx) =>
    setQuestions((qs) =>
      qs.map((q, i) => (i === qIdx ? { ...q, options: [...q.options, { text: '', correct: false }] } : q))
    );
  const removeOption = (qIdx, oIdx) =>
    setQuestions((qs) =>
      qs.map((q, i) => (i === qIdx ? { ...q, options: q.options.filter((_, j) => j !== oIdx) } : q))
    );

  const validate = () => {
    if (!title.trim()) return 'Название теста обязательно';
    if (questions.length === 0) return 'Добавьте хотя бы 1 вопрос';
    for (let i = 0; i < questions.length; i++) {
      const q = questions[i];
      if (!q.text.trim()) return `Вопрос #${i + 1}: текст обязателен`;
      if (q.options.length < 2) return `Вопрос #${i + 1}: нужно минимум 2 варианта`;
      if (q.options.some((o) => !o.text.trim())) return `Вопрос #${i + 1}: все варианты должны иметь текст`;
      if (!q.options.some((o) => o.correct)) return `Вопрос #${i + 1}: укажите хотя бы один правильный ответ`;
    }
    return null;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    const v = validate();
    if (v) { setError(v); return; }

    setSaving(true);
    try {
      await createTest({
        title: title.trim(),
        courseId,
        timeLimitMinutes: Number(timeLimit) || 0,
        questions: questions.map((q) => ({
          text: q.text.trim(),
          type: q.type,
          options: q.options.map((o) => ({ text: o.text.trim(), correct: o.correct })),
        })),
      });
      onCreated();
    } catch (err) {
      setError(err.response?.data?.message || 'Ошибка создания теста');
    } finally {
      setSaving(false);
    }
  };

  const selectStyle = { width: '100%', padding: '10px', border: '1px solid var(--border)', borderRadius: 'var(--radius)', fontFamily: 'inherit', fontSize: '14px' };

  return (
    <div>
      <button className="btn btn-outline" onClick={onCancel} style={{ marginBottom: '20px' }}>← Назад</button>
      <h3 style={{ marginBottom: '16px' }}>Новый тест</h3>

      {error && <div className="alert alert-error">{error}</div>}

      <form onSubmit={handleSubmit}>
        <div className="card" style={{ marginBottom: '16px' }}>
          <div className="form-group">
            <label>Название теста</label>
            <input value={title} onChange={(e) => setTitle(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Ограничение по времени (минут, 0 — без ограничения)</label>
            <input type="number" min="0" value={timeLimit} onChange={(e) => setTimeLimit(e.target.value)} />
          </div>
        </div>

        {questions.map((q, qIdx) => (
          <div key={qIdx} className="card" style={{ marginBottom: '16px', borderLeft: '4px solid var(--primary)' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '12px' }}>
              <h4 style={{ margin: 0 }}>Вопрос {qIdx + 1}</h4>
              {questions.length > 1 && (
                <button
                  type="button"
                  className="btn btn-outline"
                  style={{ padding: '4px 10px', fontSize: '12px', borderColor: 'var(--error)', color: 'var(--error)' }}
                  onClick={() => removeQuestion(qIdx)}
                >
                  Удалить вопрос
                </button>
              )}
            </div>

            <div className="form-group">
              <label>Текст вопроса</label>
              <input value={q.text} onChange={(e) => updateQ(qIdx, { text: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Тип</label>
              <select
                value={q.type}
                onChange={(e) => {
                  const newType = e.target.value;
                  // если переключили на SINGLE — оставим только один правильный
                  if (newType === 'SINGLE_CHOICE') {
                    let foundFirst = false;
                    const opts = q.options.map((o) => {
                      if (o.correct && !foundFirst) { foundFirst = true; return o; }
                      return { ...o, correct: false };
                    });
                    updateQ(qIdx, { type: newType, options: opts });
                  } else {
                    updateQ(qIdx, { type: newType });
                  }
                }}
                style={selectStyle}
              >
                <option value="SINGLE_CHOICE">Один правильный ответ</option>
                <option value="MULTI_CHOICE">Несколько правильных ответов</option>
              </select>
            </div>

            <label style={{ display: 'block', marginBottom: '8px', fontWeight: 600 }}>Варианты ответа</label>
            {q.options.map((opt, oIdx) => (
              <div key={oIdx} style={{ display: 'flex', gap: '8px', alignItems: 'center', marginBottom: '8px' }}>
                <input
                  type={q.type === 'SINGLE_CHOICE' ? 'radio' : 'checkbox'}
                  name={`q-${qIdx}-correct`}
                  checked={opt.correct}
                  onChange={(e) => updateOpt(qIdx, oIdx, { correct: e.target.checked })}
                  title="Правильный ответ"
                />
                <input
                  value={opt.text}
                  onChange={(e) => updateOpt(qIdx, oIdx, { text: e.target.value })}
                  placeholder={`Вариант ${oIdx + 1}`}
                  style={{ flex: 1 }}
                />
                {q.options.length > 2 && (
                  <button
                    type="button"
                    className="btn btn-outline"
                    style={{ padding: '6px 10px', fontSize: '12px' }}
                    onClick={() => removeOption(qIdx, oIdx)}
                  >
                    ✕
                  </button>
                )}
              </div>
            ))}
            <button type="button" className="btn btn-outline" style={{ marginTop: '8px', fontSize: '12px', padding: '6px 12px' }} onClick={() => addOption(qIdx)}>
              + Вариант
            </button>
          </div>
        ))}

        <button type="button" className="btn btn-outline" onClick={addQuestion} style={{ marginBottom: '20px' }}>
          + Добавить вопрос
        </button>

        <div style={{ display: 'flex', gap: '12px' }}>
          <button type="submit" className="btn btn-primary" disabled={saving}>
            {saving ? 'Сохраняю...' : 'Создать тест'}
          </button>
          <button type="button" className="btn btn-outline" onClick={onCancel}>Отмена</button>
        </div>
      </form>
    </div>
  );
}

// ----- Результаты теста -----
function TestResultsView({ test, onBack }) {
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    getTestResults(test.id).then(setResults).finally(() => setLoading(false));
  }, [test.id]);

  const formatDate = (s) => new Date(s).toLocaleString('ru-RU');

  return (
    <div>
      <button className="btn btn-outline" onClick={onBack} style={{ marginBottom: '20px' }}>← К списку тестов</button>
      <h3 style={{ marginBottom: '8px' }}>Результаты: {test.title}</h3>
      <p style={{ color: 'var(--text-muted)', marginBottom: '16px', fontSize: '13px' }}>
        Оценка выставляется автоматически по проценту правильных ответов: 90+ → 5, 75+ → 4, 50+ → 3, иначе 2.
        Запись добавляется в журнал курса.
      </p>

      {loading ? <div className="loader">Загрузка...</div> : results.length === 0 ? (
        <p className="empty-state">Тест ещё никто не проходил</p>
      ) : (
        <table className="data-table">
          <thead>
            <tr><th>Студент</th><th>Балл (%)</th><th>Оценка</th><th>Дата</th></tr>
          </thead>
          <tbody>
            {results.map((r) => (
              <tr key={r.id}>
                <td>{r.studentName}</td>
                <td><strong>{r.score}%</strong></td>
                <td>
                  {r.teacherGrade != null ? (
                    <span className={`grade-badge grade-${r.teacherGrade}`}>{r.teacherGrade}</span>
                  ) : (
                    <span style={{ color: 'var(--text-muted)' }}>—</span>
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
