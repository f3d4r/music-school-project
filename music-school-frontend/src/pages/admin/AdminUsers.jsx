import { useState, useEffect } from 'react';
import { getUsers, createUser, blockUser, unblockUser, deleteUser, updateUser } from '../../api/adminApi';
import { useAuth } from '../../context/AuthContext';
import '../student/Student.css';

export default function AdminUsers() {
  const { user: currentUser } = useAuth();
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [roleFilter, setRoleFilter] = useState('');
  const [search, setSearch] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    email: '', password: '', firstName: '', lastName: '', phone: '', role: 'STUDENT',
  });
  const [formError, setFormError] = useState('');
  const [formSuccess, setFormSuccess] = useState('');

  // Редактирование существующего пользователя.
  // Поле newPassword — необязательное (пусто = не менять).
  const [editingUser, setEditingUser] = useState(null);
  const [editForm, setEditForm] = useState({ email: '', firstName: '', lastName: '', phone: '', newPassword: '' });
  const [editError, setEditError] = useState('');

  const load = () => {
    setLoading(true);
    getUsers(0, 100, roleFilter || undefined, search || undefined)
      .then((data) => setUsers(data.content || []))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const handleSearch = () => load();

  const handleCreate = async (e) => {
    e.preventDefault();
    setFormError('');
    setFormSuccess('');
    try {
      const created = await createUser(formData);
      setFormSuccess(`Пользователь ${created.email} создан (${created.role})`);
      setFormData({ email: '', password: '', firstName: '', lastName: '', phone: '', role: 'STUDENT' });
      load();
    } catch (err) {
      setFormError(err.response?.data?.message || 'Ошибка создания');
    }
  };

  const handleBlock = async (id) => {
    await blockUser(id);
    load();
  };

  const handleUnblock = async (id) => {
    await unblockUser(id);
    load();
  };

  const handleDelete = async (user) => {
    let warningText;
    if (user.role === 'STUDENT') {
      warningText = `Удалить студента ${user.lastName} ${user.firstName}?\n\nВместе с ним удалятся все его оценки, результаты тестов и записи на курсы. Действие необратимо.`;
    } else if (user.role === 'TEACHER') {
      warningText = `Удалить преподавателя ${user.lastName} ${user.firstName}?\n\nЕсли у него есть курсы — операция будет отклонена. Сначала удалите его курсы.`;
    } else {
      warningText = `Удалить администратора ${user.lastName} ${user.firstName}?`;
    }
    if (!confirm(warningText)) return;
    try {
      await deleteUser(user.id);
      load();
    } catch (err) {
      alert(err.response?.data?.message || 'Не удалось удалить пользователя');
    }
  };

  const startEdit = (user) => {
    setEditingUser(user);
    setEditForm({
      email: user.email,
      firstName: user.firstName,
      lastName: user.lastName,
      phone: user.phone || '',
      newPassword: '',
    });
    setEditError('');
  };

  const cancelEdit = () => {
    setEditingUser(null);
    setEditForm({ email: '', firstName: '', lastName: '', phone: '', newPassword: '' });
    setEditError('');
  };

  const handleEditSubmit = async (e) => {
    e.preventDefault();
    setEditError('');

    // если ввёл пароль — проверим длину перед отправкой
    if (editForm.newPassword && editForm.newPassword.length < 8) {
      setEditError('Новый пароль должен быть минимум 8 символов и содержать буквы и цифры');
      return;
    }

    try {
      await updateUser(editingUser.id, {
        email: editForm.email.trim(),
        firstName: editForm.firstName.trim(),
        lastName: editForm.lastName.trim(),
        phone: editForm.phone.trim() || null,
        newPassword: editForm.newPassword || null,
      });
      cancelEdit();
      load();
    } catch (err) {
      setEditError(err.response?.data?.message || 'Не удалось сохранить');
    }
  };

  const formatDate = (s) => s ? new Date(s).toLocaleDateString('ru-RU') : '—';
  const roleLabel = (r) => ({ STUDENT: 'Студент', TEACHER: 'Преподаватель', ADMIN: 'Админ' })[r] || r;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <h1 className="dash-title" style={{ marginBottom: 0 }}>Пользователи</h1>
        <button className="btn btn-primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? 'Скрыть форму' : '+ Создать пользователя'}
        </button>
      </div>

      {/* Форма создания */}
      {showForm && (
        <div className="card" style={{ marginBottom: '24px' }}>
          <h3 style={{ marginBottom: '16px' }}>Новый пользователь</h3>
          {formError && <div className="alert alert-error">{formError}</div>}
          {formSuccess && <div className="alert alert-success">{formSuccess}</div>}
          <form onSubmit={handleCreate} style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
            <div className="form-group">
              <label>Email *</label>
              <input type="email" value={formData.email} onChange={(e) => setFormData({ ...formData, email: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Пароль *</label>
              <input type="text" value={formData.password} onChange={(e) => setFormData({ ...formData, password: e.target.value })} required placeholder="Минимум 8 символов (должна быть хотя бы одна буква и одна цифра)" />
            </div>
            <div className="form-group">
              <label>Имя *</label>
              <input value={formData.firstName} onChange={(e) => setFormData({ ...formData, firstName: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Фамилия *</label>
              <input value={formData.lastName} onChange={(e) => setFormData({ ...formData, lastName: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Телефон</label>
              <input value={formData.phone} onChange={(e) => setFormData({ ...formData, phone: e.target.value })} />
            </div>
            <div className="form-group">
              <label>Роль *</label>
              <select value={formData.role} onChange={(e) => setFormData({ ...formData, role: e.target.value })} style={{ width: '100%', padding: '10px', border: '1px solid var(--border)', borderRadius: 'var(--radius)' }}>
                <option value="STUDENT">Студент</option>
                <option value="TEACHER">Преподаватель</option>
                <option value="ADMIN">Администратор</option>
              </select>
            </div>
            <div style={{ gridColumn: '1 / -1' }}>
              <button type="submit" className="btn btn-primary">Создать</button>
            </div>
          </form>
        </div>
      )}

      {/* Форма редактирования */}
      {editingUser && (
        <div className="card" style={{ marginBottom: '24px', borderLeft: '4px solid var(--primary)' }}>
          <h3 style={{ marginBottom: '4px' }}>Редактирование</h3>
          <p style={{ color: 'var(--text-muted)', fontSize: '13px', marginBottom: '16px' }}>
            ID #{editingUser.id} · Роль: <strong>{roleLabel(editingUser.role)}</strong> (роль не меняется)
          </p>
          {editError && <div className="alert alert-error">{editError}</div>}
          <form onSubmit={handleEditSubmit} style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
            <div className="form-group">
              <label>Email *</label>
              <input type="email" value={editForm.email} onChange={(e) => setEditForm({ ...editForm, email: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Новый пароль (необязательно)</label>
              <input
                type="text"
                value={editForm.newPassword}
                onChange={(e) => setEditForm({ ...editForm, newPassword: e.target.value })}
                placeholder="Оставьте пустым, чтобы не менять. Минимум 8 символов (должна быть хотя бы одна буква и одна цифра)"
                autoComplete="new-password"
              />
            </div>
            <div className="form-group">
              <label>Имя *</label>
              <input value={editForm.firstName} onChange={(e) => setEditForm({ ...editForm, firstName: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Фамилия *</label>
              <input value={editForm.lastName} onChange={(e) => setEditForm({ ...editForm, lastName: e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Телефон</label>
              <input value={editForm.phone} onChange={(e) => setEditForm({ ...editForm, phone: e.target.value })} />
            </div>
            <div style={{ gridColumn: '1 / -1', display: 'flex', gap: '12px' }}>
              <button type="submit" className="btn btn-primary">Сохранить</button>
              <button type="button" className="btn btn-outline" onClick={cancelEdit}>Отмена</button>
            </div>
          </form>
        </div>
      )}

      {/* Фильтры */}
      <div className="filters">
        <select value={roleFilter} onChange={(e) => setRoleFilter(e.target.value)} style={{ padding: '8px 12px', border: '1px solid var(--border)', borderRadius: 'var(--radius)' }}>
          <option value="">Все роли</option>
          <option value="STUDENT">Студенты</option>
          <option value="TEACHER">Преподаватели</option>
          <option value="ADMIN">Админы</option>
        </select>
        <input type="text" value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Поиск по email/имени..." style={{ minWidth: '220px' }} />
        <button className="btn btn-primary" onClick={handleSearch}>Найти</button>
      </div>

      {/* Таблица */}
      {loading ? <div className="loader">Загрузка...</div> : users.length === 0 ? (
        <p className="empty-state">Пользователей не найдено</p>
      ) : (
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Email</th>
              <th>Имя</th>
              <th>Фамилия</th>
              <th>Роль</th>
              <th>Статус</th>
              <th>Регистрация</th>
              <th>Действия</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.id}</td>
                <td>{u.email}</td>
                <td>{u.firstName}</td>
                <td>{u.lastName}</td>
                <td><span style={{ background: 'var(--background)', padding: '3px 8px', borderRadius: '12px', fontSize: '12px' }}>{roleLabel(u.role)}</span></td>
                <td>
                  {u.enabled ? (
                    <span style={{ color: 'var(--success)', fontWeight: 500 }}>Активен</span>
                  ) : (
                    <span style={{ color: 'var(--error)', fontWeight: 500 }}>Заблокирован</span>
                  )}
                </td>
                <td>{formatDate(u.createdAt)}</td>
                <td style={{ whiteSpace: 'nowrap' }}>
                  {currentUser?.email === u.email ? (
                    <span style={{ color: 'var(--text-muted)', fontSize: '12px', fontStyle: 'italic' }}>
                      <button
                        onClick={() => startEdit(u)}
                        style={{ background: 'none', border: '1px solid var(--primary)', color: 'var(--primary)', padding: '4px 10px', borderRadius: 'var(--radius)', cursor: 'pointer', fontSize: '12px', marginRight: '6px' }}
                      >
                        Изменить (данные своего аккаунта)
                      </button>
                    </span>
                    
                  ) : (
                    <>
                      <button
                        onClick={() => startEdit(u)}
                        style={{ background: 'none', border: '1px solid var(--primary)', color: 'var(--primary)', padding: '4px 10px', borderRadius: 'var(--radius)', cursor: 'pointer', fontSize: '12px', marginRight: '6px' }}
                      >
                        Изменить
                      </button>
                      {u.enabled ? (
                        <button onClick={() => handleBlock(u.id)} style={{ background: 'none', border: '1px solid var(--error)', color: 'var(--error)', padding: '4px 10px', borderRadius: 'var(--radius)', cursor: 'pointer', fontSize: '12px', marginRight: '6px' }}>
                          Блокировать
                        </button>
                      ) : (
                        <button onClick={() => handleUnblock(u.id)} style={{ background: 'none', border: '1px solid var(--success)', color: 'var(--success)', padding: '4px 10px', borderRadius: 'var(--radius)', cursor: 'pointer', fontSize: '12px', marginRight: '6px' }}>
                          Разблокировать
                        </button>
                      )}
                      <button
                        onClick={() => handleDelete(u)}
                        style={{ background: 'var(--error)', border: 'none', color: 'white', padding: '4px 10px', borderRadius: 'var(--radius)', cursor: 'pointer', fontSize: '12px' }}
                        title="Удалить пользователя"
                      >
                        Удалить
                      </button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
