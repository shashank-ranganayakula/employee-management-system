import { useEffect, useState } from 'react';
import { employeeService, departmentService } from '../services/api';
import '../styles/Dashboard.css';

export default function Dashboard() {
  const [stats, setStats] = useState({
    totalEmployees: 0,
    totalDepartments: 0,
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadStats();
  }, []);

  const loadStats = async () => {
    try {
      const [employees, departments] = await Promise.all([
        employeeService.getAll(),
        departmentService.getAll(),
      ]);
      
      setStats({
        totalEmployees: employees.length,
        totalDepartments: departments.length,
      });
    } catch (error) {
      console.error('Failed to load stats:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="dashboard">
      <h1>Dashboard</h1>
      
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon">👥</div>
          <div className="stat-content">
            <h3>Total Employees</h3>
            <p className="stat-number">{stats.totalEmployees}</p>
          </div>
        </div>
        
        <div className="stat-card">
          <div className="stat-icon">🏢</div>
          <div className="stat-content">
            <h3>Total Departments</h3>
            <p className="stat-number">{stats.totalDepartments}</p>
          </div>
        </div>
      </div>
      
      <div className="welcome-section">
        <h2>Welcome to Employee Management System</h2>
        <p>Manage your employees, departments, and view audit logs from the navigation menu.</p>
      </div>
    </div>
  );
}
