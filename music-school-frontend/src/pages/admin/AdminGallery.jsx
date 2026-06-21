import { useState, useEffect } from 'react';
import { getGallery } from '../../api/publicApi';
import { createGalleryItem, updateGalleryItem, deleteGalleryItem } from '../../api/adminApi';
import ImageUploader from '../../components/ImageUploader';
import '../student/Student.css';

const EMPTY = { title: '', description: '', imagePath: '' };

export default function AdminGallery() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState('');

  const load = () => {
    setLoading(true);
    getGallery(0, 100)
      .then((data) => setItems(data.content || []))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const startNew = () => {
    setEditing('new');
    setForm(EMPTY);
    setError('');
  };

  const startEdit = (g) => {
    setEditing(g.id);
    setForm({
      title: g.title,
      description: g.description || '',
      imagePath: g.imagePath || '',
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
    if (!form.imagePath) {
      setError('Сначала загрузите изображение');
      return;
    }
    try {
      const payload = {
        title: form.title.trim(),
        description: form.description.trim() || null,
        imagePath: form.imagePath,
      };
      if (editing === 'new') {
        await createGalleryItem(payload);
      } else {
        await updateGalleryItem(editing, payload);
      }
      cancel();
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Ошибка сохранения');
    }
  };

  const handleDelete = async (g) => {
    if (!confirm(`Удалить «${g.title}» из галереи?`)) return;
    try {
      await deleteGalleryItem(g.id);
      load();
    } catch (err) {
      alert(err.response?.data?.message || 'Не удалось удалить');
    }
  };

  if (loading) return <div className="loader">Загрузка...</div>;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <h1 className="dash-title" style={{ marginBottom: 0 }}>Галерея</h1>
        {editing === null && (
          <button className="btn btn-primary" onClick={startNew}>+ Добавить фото</button>
        )}
      </div>

      {editing !== null && (
        <div className="card" style={{ marginBottom: '24px' }}>
          <h3 style={{ marginBottom: '16px' }}>{editing === 'new' ? 'Новое фото' : 'Редактирование'}</h3>
          {error && <div className="alert alert-error">{error}</div>}
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Название *</label>
              <input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Описание</label>
              <textarea
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
                rows="3"
                style={{ width: '100%', padding: '10px', border: '1px solid var(--border)', borderRadius: 'var(--radius)', fontFamily: 'inherit', fontSize: '14px', resize: 'vertical' }}
              />
            </div>
            <ImageUploader
              value={form.imagePath}
              onChange={(path) => setForm({ ...form, imagePath: path })}
              subFolder="gallery"
              label="Изображение *"
            />
            <div style={{ display: 'flex', gap: '12px' }}>
              <button type="submit" className="btn btn-primary">Сохранить</button>
              <button type="button" className="btn btn-outline" onClick={cancel}>Отмена</button>
            </div>
          </form>
        </div>
      )}

      {items.length === 0 ? (
        <p className="empty-state">Галерея пуста</p>
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: '16px' }}>
          {items.map((g) => (
            <div key={g.id} className="card" style={{ padding: '12px' }}>
              <img
                src={`http://localhost:8080${g.imagePath}`}
                alt={g.title}
                style={{ width: '100%', height: '160px', objectFit: 'cover', borderRadius: 'var(--radius)', marginBottom: '8px' }}
              />
              <h4 style={{ marginBottom: '4px', color: 'var(--primary)' }}>{g.title}</h4>
              {g.description && <p style={{ color: 'var(--text-muted)', fontSize: '12px', marginBottom: '8px' }}>{g.description}</p>}
              <div style={{ display: 'flex', gap: '6px' }}>
                <button className="btn btn-outline" style={{ padding: '4px 10px', fontSize: '12px', flex: 1 }} onClick={() => startEdit(g)}>
                  Изменить
                </button>
                <button
                  className="btn btn-outline"
                  style={{ padding: '4px 10px', fontSize: '12px', borderColor: 'var(--error)', color: 'var(--error)' }}
                  onClick={() => handleDelete(g)}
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
