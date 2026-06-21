import { useState, useEffect } from 'react';
import { getEvents } from '../../api/publicApi';
import './ContentList.css';

export default function EventsPage() {
  const [events, setEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getEvents()
      .then((data) => setEvents(data.content || []))
      .catch(() => setError('Не удалось загрузить события'))
      .finally(() => setLoading(false));
  }, []);

  const formatDateTime = (dateStr) =>
    new Date(dateStr).toLocaleString('ru-RU', {
      day: 'numeric', month: 'long', year: 'numeric',
      hour: '2-digit', minute: '2-digit',
    });

  if (loading) return <div className="loader">Загрузка...</div>;
  if (error) return <div className="alert alert-error">{error}</div>;

  return (
    <div>
      <h1 className="page-title">Афиша</h1>
      {events.length === 0 ? (
        <p className="empty-state">Пока нет запланированных событий</p>
      ) : (
        <div className="content-list">
          {events.map((event) => (
            <article key={event.id} className="content-card">
              {event.imagePath && (
                <img src={`http://localhost:8080${event.imagePath}`} alt={event.title} className="content-image" />
              )}
              <div className="content-body">
                <h2>{event.title}</h2>
                <div className="event-info">
                  <span className="event-date">📅 {formatDateTime(event.eventDate)}</span>
                  {event.location && <span className="event-location">📍 {event.location}</span>}
                </div>
                <p className="content-text">{event.description}</p>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
