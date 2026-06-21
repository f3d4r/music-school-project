import { useState, useEffect } from 'react';
import { getGallery } from '../../api/publicApi';
import './Gallery.css';

export default function GalleryPage() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [selectedImage, setSelectedImage] = useState(null);

  useEffect(() => {
    getGallery()
      .then((data) => setItems(data.content || []))
      .catch(() => setError('Не удалось загрузить галерею'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="loader">Загрузка...</div>;
  if (error) return <div className="alert alert-error">{error}</div>;

  return (
    <div>
      <h1 className="page-title">Галерея</h1>
      {items.length === 0 ? (
        <p className="empty-state">Пока нет фотографий</p>
      ) : (
        <div className="gallery-grid">
          {items.map((item) => (
            <div key={item.id} className="gallery-item">
              <img
                src={`http://localhost:8080${item.imagePath}`}
                alt={item.title}
                onClick={() =>
                  setSelectedImage(`http://localhost:8080${item.imagePath}`)
                }
              />
              <div className="gallery-overlay">
                <h3>{item.title}</h3>
                {item.description && <p>{item.description}</p>}
              </div>

                {selectedImage && (
                  <div
                    className="modal"
                    onClick={() => setSelectedImage(null)}
                  >
                    <img
                      className="modal-image"
                      src={selectedImage}
                      alt=""
                    />
                  </div>
                )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
