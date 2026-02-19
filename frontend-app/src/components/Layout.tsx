import { Outlet, Link, useNavigate } from 'react-router-dom';
import { authService } from '../services/api';
import '../styles/Layout.css';

export default function Layout() {
  const navigate = useNavigate();

  const handleLogout = () => {
    authService.logout();
    navigate('/login');
  };

  return (
    <div className="layout">
      <nav className="sidebar">
        <div className="sidebar-header">
          <h2>EMS</h2>
        </div>
        <ul className="nav-menu">
          <li>
            <Link to="/">📊 Dashboard</Link>
          </li>
          <li>
            <Link to="/employees">👥 Employees</Link>
          </li>
          <li>
            <Link to="/departments">🏢 Departments</Link>
          </li>
          <li>
            <Link to="/users">👤 Users</Link>
          </li>
          <li>
            <Link to="/audit-logs">📋 Audit Logs</Link>
          </li>
        </ul>
        <div className="sidebar-footer">
          <button onClick={handleLogout} className="logout-btn">
            🚪 Logout
          </button>
        </div>
      </nav>
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
