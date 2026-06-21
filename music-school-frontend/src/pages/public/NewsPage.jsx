import { useState, useEffect } from 'react';
import { getNews } from '../../api/publicApi';
import './ContentList.css';

export default function NewsPage() {
  const [news, setNews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getNews()
      .then((data) => setNews(data.content || []))
      .catch(() => setError('Не удалось загрузить новости'))
      .finally(() => setLoading(false));
  }, []);

  const formatDate = (dateStr) =>
    new Date(dateStr).toLocaleDateString('ru-RU', {
      day: 'numeric', month: 'long', year: 'numeric',
    });

  if (loading) return <div className="loader">Загрузка...</div>;
  if (error) return <div className="alert alert-error">{error}</div>;

  return (
    <div>
      <h1 className="page-title">Новости</h1>
      {news.length === 0 ? (
        <p className="empty-state">Пока нет новостей</p>
      ) : (
        <div className="content-list">
          {news.map((item) => (
            <article key={item.id} className="content-card">
              {item.imagePath && (
                <img src={`http://localhost:8080${item.imagePath}`} alt={item.title} className="content-image" />
              )}
              <div className="content-body">
                <h2>{item.title}</h2>
                <p className="content-text">{item.content}</p>
                <div className="content-meta">
                  <span>{item.authorName}</span>
                  <span>{formatDate(item.createdAt)}</span>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
