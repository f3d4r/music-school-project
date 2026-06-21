import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './DashboardLayout.css';
import './PublicLayout.css';

import logoImg from '../../assets/logo.png';

/**
 * Универсальный layout для личных кабинетов.
 * menuItems — массив { to, label, icon }
 */
export default function DashboardLayout({ menuItems, title }) {
  const { user, logout } = useAuth();

  const initials = user?.email?.charAt(0).toUpperCase() || '?';

  return (
    <div className="dashboard">
      <aside className="sidebar">
        <div className="sidebar-logo">
          <img 
            src={logoImg} 
            alt="Логотип Гармония" 
            className="logo-img" 
          />
           <span>{title}</span>
        </div>
        <nav>
          {menuItems.map((item) => (
            <NavLink key={item.to} to={item.to} end={item.end}>
              <span className="icon">{item.icon}</span>
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>
      </aside>

      <div className="dashboard-main">
        <header className="dashboard-header">
          <div className="user-info">
            <div className="user-avatar">{initials}</div>
            <span className="user-name">{user?.email}</span>
          </div>
          <button className="logout-btn" onClick={logout}>Выйти</button>
        </header>

        <main className="dashboard-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
