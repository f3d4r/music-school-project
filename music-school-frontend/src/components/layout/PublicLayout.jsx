import { NavLink, Link, Outlet } from 'react-router-dom';
import './PublicLayout.css';

import logoImg from '../../assets/logo.png';

export default function PublicLayout() {
  return (
    <>
      <header className="public-header">
        <div className="header-inner">
          <Link to="/" className="logo">
            <img src={logoImg} alt="Логотип" className="logo-img" />
            Гармония
          </Link>
          <nav>
            <NavLink to="/news">Новости</NavLink>
            <NavLink to="/events">Афиша</NavLink>
            <NavLink to="/gallery">Галерея</NavLink>
            <NavLink to="/login" className="login-btn">Личный кабинет</NavLink>
          </nav>
        </div>
      </header>

      <main className="public-content">
        <div className="container">
          <Outlet />
        </div>
      </main>

      <footer className="public-footer">
        <div className="footer-inner">

          {/* Колонка 1: О школе */}
          <div className="footer-col">
            <div className="footer-brand">
              <img src={logoImg} alt="Логотип" className="footer-logo" />
              <span className="footer-brand-name">Гармония</span>
            </div>
            <p className="footer-desc">
              Музыкальная школа для детей и взрослых.
              Обучаем игре на инструментах, вокалу
              и теории музыки с 1994 года.
            </p>
          </div>

          {/* Колонка 2: Навигация */}
          <div className="footer-col">
            <h4 className="footer-heading">Навигация</h4>
            <ul className="footer-links">
              <li><Link to="/news">Новости</Link></li>
              <li><Link to="/events">Афиша концертов</Link></li>
              <li><Link to="/gallery">Фотогалерея</Link></li>
              <li><Link to="/login">Личный кабинет</Link></li>
            </ul>
          </div>

          {/* Колонка 3: Контакты */}
          <div className="footer-col">
            <h4 className="footer-heading">Контакты</h4>
            <ul className="footer-info">
              <li>
                <svg viewBox="0 0 20 20" fill="none" aria-hidden="true"><path d="M3 5a2 2 0 012-2h1.5l1 4-1.5 1.5a11 11 0 005.5 5.5L13 12.5l4 1V15a2 2 0 01-2 2C7.163 17 3 12.837 3 8V5z" stroke="currentColor" strokeWidth="1.6" strokeLinejoin="round"/></svg>
                <span>+7 999 671 22-91</span>
              </li>
              <li>
                <svg viewBox="0 0 20 20" fill="none" aria-hidden="true"><rect x="2" y="5" width="16" height="12" rx="2" stroke="currentColor" strokeWidth="1.6"/><path d="M2 7l8 5 8-5" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round"/></svg>
                <span>garmonia@example.com</span>
              </li>
            </ul>
          </div>

        </div>

        <div className="footer-bottom">
          <p className="footer-bottom-text">
            © 2026 Музыкальная школа «Гармония»
          </p>
        </div>
      </footer>
    </>
  );
}