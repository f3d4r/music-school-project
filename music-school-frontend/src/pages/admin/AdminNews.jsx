import { useState, useEffect } from 'react';
import { getNews } from '../../api/publicApi';
import { createNews, updateNews, deleteNews } from '../../api/adminApi';
import ImageUploader from '../../components/ImageUploader';
import '../student/Student.css';

const EMPTY = { title: '', content: '', imagePath: '' };

export default function AdminNews() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(null); // null | 'new' | id
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState('');

  const load = () => {
    setLoading(true);
    getNews(0, 50)
      .then((data) => setItems(data.content || []))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const startNew = () => {
    setEditing('new');
    setForm(EMPTY);
    setError('');
  };

  const startEdit = (n) => {
    setEditing(n.id);
    setForm({ title: n.title, content: n.content, imagePath: n.imagePath || '' });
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
      const payload = {
        title: form.title.trim(),
        content: form.content.trim(),
        imagePath: form.imagePath || null,
      };
      if (editing === 'new') {
        await createNews(payload);
      } else {
        await updateNews(editing, payload);
      }
      cancel();
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Ошибка сохранения');
    }
  };

  const handleDelete = async (n) => {
    if (!confirm(`Удалить новость «${n.title}»?`)) return;
    try {
      await deleteNews(n.id);
      load();
    } catch (err) {
      alert(err.response?.data?.message || 'Не удалось удалить');
    }
  };

  const formatDate = (s) => new Date(s).toLocaleString('ru-RU');

  if (loading) return <div className="loader">Загрузка...</div>;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <h1 className="dash-title" style={{ marginBottom: 0 }}>Новости</h1>
        {editing === null && (
          <button className="btn btn-primary" onClick={startNew}>+ Новая новость</button>
        )}
      </div>

      {editing !== null && (
        <div className="card" style={{ marginBottom: '24px' }}>
          <h3 style={{ marginBottom: '16px' }}>{editing === 'new' ? 'Новая новость' : 'Редактирование'}</h3>
          {error && <div className="alert alert-error">{error}</div>}
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Заголовок</label>
              <input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Текст</label>
              <textarea
                value={form.content}
                onChange={(e) => setForm({ ...form, content: e.target.value })}
                rows="6"
                required
                style={{ width: '100%', padding: '10px', border: '1px solid var(--border)', borderRadius: 'var(--radius)', fontFamily: 'inherit', fontSize: '14px', resize: 'vertical' }}
              />
            </div>
            <ImageUploader
              value={form.imagePath}
              onChange={(path) => setForm({ ...form, imagePath: path })}
              subFolder="news"
              label="Картинка (необязательно)"
            />
            <div style={{ display: 'flex', gap: '12px' }}>
              <button type="submit" className="btn btn-primary">Сохранить</button>
              <button type="button" className="btn btn-outline" onClick={cancel}>Отмена</button>
            </div>
          </form>
        </div>
      )}

      {items.length === 0 ? (
        <p className="empty-state">Новостей пока нет</p>
      ) : (
        items.map((n) => (
          <div key={n.id} className="card" style={{ marginBottom: '16px' }}>
            <div style={{ display: 'flex', gap: '16px' }}>
              {n.imagePath && (
                <img
                  src={`http://localhost:8080${n.imagePath}`}
                  alt=""
                  style={{ width: '120px', height: '90px', objectFit: 'cover', borderRadius: 'var(--radius)' }}
                />
              )}
              <div style={{ flex: 1 }}>
                <h3 style={{ color: 'var(--primary)', marginBottom: '4px' }}>{n.title}</h3>
                <p style={{ color: 'var(--text-muted)', fontSize: '12px', marginBottom: '8px' }}>
                  {formatDate(n.createdAt)} · {n.authorName}
                </p>
                <p style={{ marginBottom: '12px', whiteSpace: 'pre-line' }}>{n.content.slice(0, 200)}{n.content.length > 200 ? '…' : ''}</p>
                <button className="btn btn-outline" style={{ padding: '4px 10px', fontSize: '12px', marginRight: '6px' }} onClick={() => startEdit(n)}>
                  Изменить
                </button>
                <button
                  className="btn btn-outline"
                  style={{ padding: '4px 10px', fontSize: '12px', borderColor: 'var(--error)', color: 'var(--error)' }}
                  onClick={() => handleDelete(n)}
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
