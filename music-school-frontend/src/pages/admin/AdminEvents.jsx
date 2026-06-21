import { useState, useEffect } from 'react';
import { getEvents } from '../../api/publicApi';
import { createEvent, updateEvent, deleteEvent } from '../../api/adminApi';
import ImageUploader from '../../components/ImageUploader';
import '../student/Student.css';

const EMPTY = { title: '', description: '', eventDate: '', location: '', imagePath: '' };

// формат для input type="datetime-local": "2026-06-15T19:30"
const toLocalInput = (iso) => {
  if (!iso) return '';
  const d = new Date(iso);
  const pad = (n) => n.toString().padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
};

export default function AdminEvents() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState('');

  const load = () => {
    setLoading(true);
    getEvents(0, 50)
      .then((data) => setItems(data.content || []))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const startNew = () => {
    setEditing('new');
    setForm(EMPTY);
    setError('');
  };

  const startEdit = (ev) => {
    setEditing(ev.id);
    setForm({
      title: ev.title,
      description: ev.description,
      eventDate: toLocalInput(ev.eventDate),
      location: ev.location || '',
      imagePath: ev.imagePath || '',
    });
    setError('');
  };

  const cancel = () => {
    setEditing(null);
    setForm(EMPTY);
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      // datetime-local → "2026-06-15T19:30" — Spring сам парсит как LocalDateTime
      const payload = {
        title: form.title.trim(),
        description: form.description.trim(),
        eventDate: form.eventDate,
        location: form.location.trim() || null,
        imagePath: form.imagePath || null,
      };
      if (editing === 'new') {
        await createEvent(payload);
      } else {
        await updateEvent(editing, payload);
      }
      cancel();
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Ошибка сохранения');
    }
  };

  const handleDelete = async (ev) => {
    if (!confirm(`Удалить событие «${ev.title}»?`)) return;
    try {
      await deleteEvent(ev.id);
      load();
    } catch (err) {
      alert(err.response?.data?.message || 'Не удалось удалить');
    }
  };

  const formatDate = (s) => new Date(s).toLocaleString('ru-RU', { dateStyle: 'medium', timeStyle: 'short' });

  if (loading) return <div className="loader">Загрузка...</div>;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <h1 className="dash-title" style={{ marginBottom: 0 }}>Афиша</h1>
        {editing === null && (
          <button className="btn btn-primary" onClick={startNew}>+ Новое событие</button>
        )}
      </div>

      {editing !== null && (
        <div className="card" style={{ marginBottom: '24px' }}>
          <h3 style={{ marginBottom: '16px' }}>{editing === 'new' ? 'Новое событие' : 'Редактирование'}</h3>
          {error && <div className="alert alert-error">{error}</div>}
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Название</label>
              <input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Описание</label>
              <textarea
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
                rows="5"
                required
                style={{ width: '100%', padding: '10px', border: '1px solid var(--border)', borderRadius: 'var(--radius)', fontFamily: 'inherit', fontSize: '14px', resize: 'vertical' }}
              />
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
              <div className="form-group">
                <label>Дата и время *</label>
                <input
                  type="datetime-local"
                  value={form.eventDate}
                  onChange={(e) => setForm({ ...form, eventDate: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Место проведения</label>
                <input value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} placeholder="Концертный зал" />
              </div>
            </div>
            <ImageUploader
              value={form.imagePath}
              onChange={(path) => setForm({ ...form, imagePath: path })}
              subFolder="events"
              label="Афиша (необязательно)"
            />
            <div style={{ display: 'flex', gap: '12px' }}>
              <button type="submit" className="btn btn-primary">Сохранить</button>
              <button type="button" className="btn btn-outline" onClick={cancel}>Отмена</button>
            </div>
          </form>
        </div>
      )}

      {items.length === 0 ? (
        <p className="empty-state">Событий пока нет</p>
      ) : (
        items.map((ev) => (
          <div key={ev.id} className="card" style={{ marginBottom: '16px' }}>
            <div style={{ display: 'flex', gap: '16px' }}>
              {ev.imagePath && (
                <img
                  src={`http://localhost:8080${ev.imagePath}`}
                  alt=""
                  style={{ width: '120px', height: '120px', objectFit: 'cover', borderRadius: 'var(--radius)' }}
                />
              )}
              <div style={{ flex: 1 }}>
                <h3 style={{ color: 'var(--primary)', marginBottom: '4px' }}>{ev.title}</h3>
                <p style={{ color: 'var(--text-muted)', fontSize: '13px', marginBottom: '8px' }}>
                  📅 {formatDate(ev.eventDate)}
                  {ev.location && <> · 📍 {ev.location}</>}
                </p>
                <p style={{ marginBottom: '12px', whiteSpace: 'pre-line' }}>{ev.description.slice(0, 200)}{ev.description.length > 200 ? '…' : ''}</p>
                <button className="btn btn-outline" style={{ padding: '4px 10px', fontSize: '12px', marginRight: '6px' }} onClick={() => startEdit(ev)}>
                  Изменить
                </button>
                <button
                  className="btn btn-outline"
                  style={{ padding: '4px 10px', fontSize: '12px', borderColor: 'var(--error)', color: 'var(--error)' }}
                  onClick={() => handleDelete(ev)}
                >
                  Удалить
                </button>
              </div>
            </div>
          </div>
        ))
      )}
    </div>
  );
}
