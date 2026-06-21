import { Link } from 'react-router-dom';
import './HomePage.css';

import logoImg from '../../assets/logo.png';

/* SVG-иконки */

function IconTeacher() {
  return (
    <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <rect x="4" y="10" width="28" height="20" rx="3" stroke="currentColor" strokeWidth="2.2" fill="none"/>
      <line x1="4" y1="16" x2="32" y2="16" stroke="currentColor" strokeWidth="2.2"/>
      <line x1="8" y1="21" x2="20" y2="21" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
      <line x1="8" y1="25" x2="16" y2="25" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
      <line x1="31" y1="30" x2="31" y2="36" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round"/>
      <line x1="26" y1="36" x2="36" y2="36" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round"/>
      <circle cx="40" cy="16" r="4" stroke="currentColor" strokeWidth="2.2" fill="none"/>
      <path d="M34 30 Q36 24 40 24 Q44 24 46 30" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" fill="none"/>
    </svg>
  );
}

function IconCourses() {
  return (
    <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <rect x="6" y="10" width="36" height="24" rx="3" stroke="currentColor" strokeWidth="2.2" fill="none"/>
      <line x1="6" y1="38" x2="42" y2="38" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round"/>
      <line x1="18" y1="38" x2="30" y2="38" stroke="currentColor" strokeWidth="3" strokeLinecap="round"/>
      <circle cx="21" cy="27" r="2.5" stroke="currentColor" strokeWidth="2" fill="none"/>
      <line x1="23.5" y1="27" x2="23.5" y2="18" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
      <path d="M23.5 18 Q30 16 30 20" stroke="currentColor" strokeWidth="2" strokeLinecap="round" fill="none"/>
      <circle cx="30" cy="24" r="2.5" stroke="currentColor" strokeWidth="2" fill="none"/>
    </svg>
  );
}

function IconConcerts() {
  return (
    <svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <rect x="18" y="6" width="12" height="20" rx="6" stroke="currentColor" strokeWidth="2.2" fill="none"/>
      <path d="M10 26 Q10 38 24 38 Q38 38 38 26" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" fill="none"/>
      <line x1="24" y1="38" x2="24" y2="44" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round"/>
      <line x1="18" y1="44" x2="30" y2="44" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round"/>
      <path d="M36 14 Q40 18 36 22" stroke="currentColor" strokeWidth="2" strokeLinecap="round" fill="none"/>
      <path d="M12 14 Q8 18 12 22" stroke="currentColor" strokeWidth="2" strokeLinecap="round" fill="none"/>
    </svg>
  );
}

function IconClock() {
  return (
    <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
      <circle cx="12" cy="12" r="9" stroke="currentColor" strokeWidth="1.8" fill="none"/>
      <line x1="12" y1="7" x2="12" y2="12" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round"/>
      <line x1="12" y1="12" x2="15.5" y2="14.5" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round"/>
    </svg>
  );
}

const schedule = [
  { day: 'Понедельник', hours: '8:30 — 20:00', open: true },
  { day: 'Вторник',     hours: '8:30 — 20:00', open: true },
  { day: 'Среда',       hours: '8:30 — 20:00', open: true },
  { day: 'Четверг',     hours: '8:30 — 20:00', open: true },
  { day: 'Пятница',     hours: '8:30 — 20:00', open: true },
  { day: 'Суббота',     hours: '8:00 — 20:00', open: true },
  { day: 'Воскресенье', hours: 'Выходной',      open: false },
];

export default function HomePage() {
  return (
    <div className="home">

      <section className="hero">
        <div className="hero-inner">
          <div className="hero-logo">
            <img src={logoImg} alt="Логотип" className="logo-img" />
          </div>
          <div className="hero-text">
            <h1>Музыкальная школа Гармония</h1>
            <p>Раскройте свой музыкальный талант вместе с лучшими преподавателями</p>
            <div className="hero-actions">
              <Link to="/events" className="btn btn-outline btn-light">Афиша концертов</Link>
            </div>
          </div>
        </div>
      </section>

      <section className="features">
        <div className="feature-card">
          <div className="feature-icon"><IconTeacher /></div>
          <h3>Опытные преподаватели</h3>
          <p>Индивидуальный подход к каждому ученику</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon"><IconCourses /></div>
          <h3>Электронные курсы</h3>
          <p>Есть возможность изучать материалы онлайн</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon"><IconConcerts /></div>
          <h3>Концерты и события</h3>
          <p>Регулярные выступления учеников</p>
        </div>
      </section>

      <section className="about">
        <h2>О школе</h2>
        <p>
          Наша музыкальная школа предлагает обучение игре на различных
          инструментах, вокалу и теории музыки. Мы создаём комфортную
          атмосферу для развития творческих способностей учеников любого возраста.
        </p>
      </section>

      <div className="schedule-map-row">

        <section className="schedule-section">
          <div className="schedule-header">
            <span className="schedule-clock-icon"><IconClock /></span>
            <h2>График работы</h2>
          </div>
          <div className="schedule-grid">
            {schedule.map(({ day, hours, open }) => (
              <div key={day} className={`schedule-row${open ? '' : ' schedule-row--closed'}`}>
                <span className="schedule-day">{day}</span>
                <span className="schedule-divider" />
                <span className="schedule-hours">{hours}</span>
              </div>
            ))}
          </div>
        </section>

        <section className="map-section">
          <h2>Как нас найти</h2>
          <p>г. Йошкар-Ола, ул. Лебедева, 51</p>
          <div className="map-container">
            <iframe
              src="https://yandex.ru/map-widget/v1/?ll=47.943066%2C56.622197&mode=poi&poi%5Bpoint%5D=47.941740%2C56.622375&poi%5Buri%5D=ymapsbm1%3A%2F%2Forg%3Foid%3D1091413387&z=17.37"
              width="100%"
              height="100%"
              style={{ border: 0, borderRadius: '12px', display: 'block' }}
              allowFullScreen
              title="Карта"
            />
          </div>
        </section>

      </div>

      <section>
        <div className="about">
          <h2>Связаться с нами</h2>
          <p>
            Чтобы записаться в школу, напишите нам на электронную почту: garmonia@example.com<br />
            Для связи: +7 999 671 22-91
          </p>
        </div>
      </section>

    </div>
  );
}