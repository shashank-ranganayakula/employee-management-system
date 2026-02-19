import { useState, useEffect } from 'react';
import { userService } from '../services/api';
import '../styles/Form.css';

interface User {
  id: number;
  username: string;
  role: string;
}

export default function Users() {
  const [users, setUsers] = useState<User[]>([]);
  const [showForm, setShowForm] = useState(false);
  const [editingUser, setEditingUser] = useState<User | null>(null);
  const [formData, setFormData] = useState({
    username: '',
    password: '',
    role: 'USER'
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);
  const [currentUserRole, setCurrentUserRole] = useState('');

  useEffect(() => {
    loadUsers();
    detectUserRole();
  }, []);

  const detectUserRole = () => {
    const token = localStorage.getItem('token');
    if (token) {
      try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        setCurrentUserRole(payload.role || '');
      } catch (e) {
        console.error('Failed to decode token');
      }
    }
  };

  const loadUsers = async () => {
    try {
      const data = await userService.getAll();
      setUsers(data);
    } catch (err: any) {
      setError('Failed to load users');
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);

    try {
      if (editingUser) {
        // Update user
        const updateData: any = { role: formData.role };
        if (formData.password) {
          updateData.password = formData.password;
        }
        await userService.update(editingUser.id, updateData);
        setSuccess(`User ${editingUser.username} updated successfully!`);
      } else {
        // Create user
        await userService.create(formData);
        setSuccess(`User ${formData.username} created successfully!`);
      }
      setFormData({ username: '', password: '', role: 'USER' });
      setShowForm(false);
      setEditingUser(null);
      loadUsers();
    } catch (err: any) {
      setError(err.response?.data?.message || err.response?.data || 'Operation failed');
    } finally {
      setLoading(false);
    }
  };

  const handleEdit = (user: User) => {
    setEditingUser(user);
    setFormData({
      username: user.username,
      password: '',
      role: user.role.replace('ROLE_', '')
    });
    setShowForm(true);
    setError('');
    setSuccess('');
  };

  const handleDelete = async (user: User) => {
    if (!window.confirm(`Are you sure you want to delete user "${user.username}"?`)) {
      return;
    }

    setError('');
    setSuccess('');
    setLoading(true);

    try {
      await userService.delete(user.id);
      setSuccess(`User ${user.username} deleted successfully!`);
      loadUsers();
    } catch (err: any) {
      setError(err.response?.data?.message || err.response?.data || 'Failed to delete user');
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = () => {
    setShowForm(false);
    setEditingUser(null);
    setFormData({ username: '', password: '', role: 'USER' });
    setError('');
  };

  const canEdit = (user: User) => {
    if (currentUserRole === 'ROLE_ADMIN') return true;
    if (currentUserRole === 'ROLE_HR' && user.role !== 'ROLE_ADMIN') return true;
    return false;
  };

  const canDelete = (user: User) => {
    if (currentUserRole === 'ROLE_ADMIN') return true;
    if (currentUserRole === 'ROLE_HR' && user.role !== 'ROLE_ADMIN') return true;
    return false;
  };

  const canCreateRole = (role: string) => {
    if (currentUserRole === 'ROLE_ADMIN') return true;
    if (currentUserRole === 'ROLE_HR' && role === 'USER') return true;
    return false;
  };

  const getRoleBadgeClass = (role: string) => {
    if (role === 'ROLE_ADMIN') return 'badge-admin';
    if (role === 'ROLE_HR') return 'badge-hr';
    return 'badge-user';
  };

  const getRoleDisplay = (role: string) => {
    return role.replace('ROLE_', '');
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <h1>User Management</h1>
        {!editingUser && (
          <button onClick={() => setShowForm(!showForm)} className="btn-primary">
            {showForm ? 'Cancel' : 'Create New User'}
          </button>
        )}
      </div>

      {error && <div className="error-message">{error}</div>}
      {success && <div className="success-message">{success}</div>}

      {showForm && (
        <div className="form-card">
          <h2>{editingUser ? 'Edit User' : 'Create New User'}</h2>
          <form onSubmit={handleSubmit}>
            {!editingUser && (
              <div className="form-group">
                <label htmlFor="username">Username</label>
                <input
                  id="username"
                  type="text"
                  value={formData.username}
                  onChange={(e) => setFormData({ ...formData, username: e.target.value })}
                  required
                  minLength={3}
                  disabled={loading}
                />
              </div>
            )}

            <div className="form-group">
              <label htmlFor="password">
                {editingUser ? 'New Password (leave blank to keep current)' : 'Password'}
              </label>
              <input
                id="password"
                type="password"
                value={formData.password}
                onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                required={!editingUser}
                minLength={4}
                disabled={loading}
              />
            </div>

            <div className="form-group">
              <label htmlFor="role">Role</label>
              <select
                id="role"
                value={formData.role}
                onChange={(e) => setFormData({ ...formData, role: e.target.value })}
                disabled={loading || (currentUserRole === 'ROLE_HR' && editingUser !== null)}
              >
                {canCreateRole('USER') && <option value="USER">USER - Read-only access</option>}
                {canCreateRole('HR') && <option value="HR">HR - Employee management</option>}
                {canCreateRole('ADMIN') && <option value="ADMIN">ADMIN - Full system access</option>}
              </select>
              {currentUserRole === 'ROLE_HR' && editingUser && (
                <small style={{ color: '#6c757d', marginTop: '0.25rem', display: 'block' }}>
                  HR cannot change user roles
                </small>
              )}
            </div>

            <div className="form-actions">
              <button type="submit" disabled={loading}>
                {loading ? (editingUser ? 'Updating...' : 'Creating...') : (editingUser ? 'Update User' : 'Create User')}
              </button>
              <button type="button" onClick={handleCancel} disabled={loading}>
                Cancel
              </button>
            </div>
          </form>
        </div>
      )}

      <div className="table-container">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Username</th>
              <th>Role</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.length === 0 ? (
              <tr>
                <td colSpan={4} style={{ textAlign: 'center' }}>No users found</td>
              </tr>
            ) : (
              users.map((user) => (
                <tr key={user.id}>
                  <td>{user.id}</td>
                  <td>{user.username}</td>
                  <td>
                    <span className={`badge ${getRoleBadgeClass(user.role)}`}>
                      {getRoleDisplay(user.role)}
                    </span>
                  </td>
                  <td>
                    <div style={{ display: 'flex', gap: '0.5rem' }}>
                      {canEdit(user) && (
                        <button
                          onClick={() => handleEdit(user)}
                          className="btn-edit"
                          disabled={loading}
                        >
                          Edit
                        </button>
                      )}
                      {canDelete(user) && (
                        <button
                          onClick={() => handleDelete(user)}
                          className="btn-delete"
                          disabled={loading}
                        >
                          Delete
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
