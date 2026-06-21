import { useState } from 'react';
import { uploadImage } from '../api/adminApi';

/**
 * Универсальный загрузчик картинок.
 * Принимает текущее значение `value` (строка-путь, например "/uploads/public/abc.jpg")
 * и колбек onChange(newPath).
 *
 * При выборе файла загружает его на сервер и возвращает путь.
 */
export default function ImageUploader({ value, onChange, subFolder = 'public', label = 'Изображение' }) {
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState('');

  const handleFile = async (file) => {
    if (!file) return;
    setUploading(true);
    setError('');
    try {
      const data = await uploadImage(file, subFolder);
      onChange(data.filePath);
    } catch (err) {
      setError(err.response?.data?.message || 'Не удалось загрузить файл');
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="form-group">
      <label>{label}</label>
      <input
        type="file"
        accept="image/*"
        disabled={uploading}
        onChange={(e) => handleFile(e.target.files[0])}
      />
      {uploading && <p style={{ color: 'var(--text-muted)', fontSize: '12px', marginTop: '4px' }}>Загружаю...</p>}
      {error && <p style={{ color: 'var(--error)', fontSize: '12px', marginTop: '4px' }}>{error}</p>}
      {value && (
        <div style={{ marginTop: '8px' }}>
          <img
            src={`http://localhost:8080${value}`}
            alt="Превью"
            style={{ maxWidth: '200px', maxHeight: '150px', borderRadius: 'var(--radius)', border: '1px solid var(--border)' }}
          />
          <div style={{ marginTop: '4px' }}>
            <button
              type="button"
              onClick={() => onChange('')}
              style={{ background: 'none', border: 'none', color: 'var(--error)', cursor: 'pointer', fontSize: '12px', padding: 0 }}
            >
              ✕ Убрать изображение
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
