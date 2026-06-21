import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { getTest, submitTest } from '../../api/studentApi';
import './Student.css';

/**
 * Страница прохождения теста.
 * answers: { [questionId]: number[] } — список выбранных option id
 */
export default function StudentTakeTest() {
  const { testId } = useParams();
  const navigate = useNavigate();

  const [test, setTest] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [answers, setAnswers] = useState({});
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState(null);

  // таймер
  const [secondsLeft, setSecondsLeft] = useState(null);

  useEffect(() => {
    getTest(testId)
      .then((data) => {
        setTest(data);
        if (data.timeLimitMinutes > 0) {
          setSecondsLeft(data.timeLimitMinutes * 60);
        }
      })
      .catch((err) => setError(err.response?.data?.message || 'Не удалось загрузить тест'))
      .finally(() => setLoading(false));
  }, [testId]);

  // обратный отсчёт
  useEffect(() => {
    if (secondsLeft == null || secondsLeft <= 0 || result) return;
    const tid = setTimeout(() => setSecondsLeft((s) => s - 1), 1000);
    return () => clearTimeout(tid);
  }, [secondsLeft, result]);

  // авто-сабмит когда время кончилось
  useEffect(() => {
    if (secondsLeft === 0 && !result && !submitting) {
      handleSubmit();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [secondsLeft]);

  const handleSingleChoice = (questionId, optionId) => {
    setAnswers((prev) => ({ ...prev, [questionId]: [optionId] }));
  };

  const handleMultiChoice = (questionId, optionId, checked) => {
    setAnswers((prev) => {
      const current = prev[questionId] || [];
      if (checked) return { ...prev, [questionId]: [...current, optionId] };
      return { ...prev, [questionId]: current.filter((id) => id !== optionId) };
    });
  };

  const handleSubmit = async (e) => {
    if (e) e.preventDefault();
    if (submitting || result) return;

    setSubmitting(true);
    setError('');
    try {
      // приводим к нужному формату Map<Long, List<Long>>
      const payload = {};
      for (const [qid, opts] of Object.entries(answers)) {
        payload[qid] = opts;
      }
      const res = await submitTest(testId, payload);
      setResult(res);
    } catch (err) {
      setError(err.response?.data?.message || 'Ошибка отправки');
    } finally {
      setSubmitting(false);
    }
  };

  const formatTime = (s) => {
    const m = Math.floor(s / 60);
    const sec = s % 60;
    return `${m}:${sec.toString().padStart(2, '0')}`;
  };

  if (loading) return <div className="loader">Загрузка...</div>;
  if (error && !test) return <div className="alert alert-error">{error}</div>;
  if (!test) return null;

  // Экран результата
  if (result) {
    return (
      <div>
        <h1 className="dash-title">Результат: {test.title}</h1>
        <div className="card" style={{ textAlign: 'center', padding: '40px' }}>
          <div style={{ fontSize: '64px', marginBottom: '16px' }}>
            {result.score >= 90 ? '🎉' : result.score >= 75 ? '👍' : result.score >= 50 ? '🙂' : '📚'}
          </div>
          <h2 style={{ color: 'var(--primary)', marginBottom: '8px' }}>
            {result.score}%
          </h2>
          {result.teacherGrade != null && (
            <div style={{ marginBottom: '16px' }}>
              <span className={`grade-badge grade-${result.teacherGrade}`} style={{ width: '48px', height: '48px', fontSize: '20px' }}>
                {result.teacherGrade}
              </span>
            </div>
          )}
          <p style={{ color: 'var(--text-muted)', fontSize: '15px', marginBottom: '24px' }}>
            Оценка автоматически добавлена в журнал курса.
          </p>
          <button className="btn btn-primary" onClick={() => navigate('/student/courses')}>
            К курсам
          </button>
        </div>
      </div>
    );
  }

  // Экран прохождения
  return (
    <div>
      <button className="btn btn-outline" onClick={() => navigate('/student/courses')} style={{ marginBottom: '20px' }}>
        ← Отменить
      </button>

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <h1 className="dash-title" style={{ margin: 0 }}>{test.title}</h1>
        {secondsLeft != null && (
          <div style={{
            background: secondsLeft < 60 ? 'var(--error)' : 'var(--primary)',
            color: 'white',
            padding: '8px 16px',
            borderRadius: 'var(--radius)',
            fontWeight: 600,
            fontSize: '18px',
          }}>
            ⏱ {formatTime(secondsLeft)}
          </div>
        )}
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <form onSubmit={handleSubmit}>
        {test.questions.map((q, idx) => {
          const isMulti = q.type === 'MULTI_CHOICE';
          const selected = answers[q.id] || [];
          return (
            <div key={q.id} className="card" style={{ marginBottom: '16px', borderLeft: '4px solid var(--primary)' }}>
              <h4 style={{ marginBottom: '4px' }}>Вопрос {idx + 1}</h4>
              <p style={{ marginBottom: '16px', fontSize: '15px' }}>{q.text}</p>
              {isMulti && (
                <p style={{ fontSize: '12px', color: 'var(--text-muted)', marginBottom: '12px' }}>
                  Можно выбрать несколько вариантов
                </p>
              )}
              {q.options.map((opt) => (
                <label key={opt.id} style={{
                  display: 'flex',
                  alignItems: 'center',
                  gap: '10px',
                  padding: '10px',
                  marginBottom: '6px',
                  borderRadius: 'var(--radius)',
                  cursor: 'pointer',
                  background: selected.includes(opt.id) ? 'var(--background)' : 'transparent',
                  border: '1px solid var(--border)',
                }}>
                  <input
                    type={isMulti ? 'checkbox' : 'radio'}
                    name={`q-${q.id}`}
                    checked={selected.includes(opt.id)}
                    onChange={(e) =>
                      isMulti
                        ? handleMultiChoice(q.id, opt.id, e.target.checked)
                        : handleSingleChoice(q.id, opt.id)
                    }
                  />
                  <span>{opt.text}</span>
                </label>
              ))}
            </div>
          );
        })}

        <div style={{ display: 'flex', gap: '12px', marginTop: '24px' }}>
          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Отправляю...' : 'Завершить тест'}
          </button>
          <button type="button" className="btn btn-outline" onClick={() => navigate('/student/courses')}>
            Отмена
          </button>
        </div>
      </form>
    </div>
  );
}
