import { useEffect, useState } from 'react';
import { departmentService } from '../services/api';
import type { Department } from '../types';
import DepartmentForm from '../components/DepartmentForm';
import '../styles/Departments.css';

export default function Departments() {
  const [departments, setDepartments] = useState<Department[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingDepartment, setEditingDepartment] = useState<Department | null>(null);

  useEffect(() => {
    loadDepartments();
  }, []);

  const loadDepartments = async () => {
    try {
      const data = await departmentService.getAll();
      setDepartments(data);
    } catch (error) {
      console.error('Failed to load departments:', error);
      alert('Failed to load departments');
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Are you sure you want to delete this department?')) return;

    try {
      await departmentService.delete(id);
      setDepartments(departments.filter(dept => dept.id !== id));
    } catch (error) {
      console.error('Failed to delete department:', error);
      alert('Failed to delete department');
    }
  };

  const handleEdit = (department: Department) => {
    setEditingDepartment(department);
    setShowForm(true);
  };

  const handleFormClose = () => {
    setShowForm(false);
    setEditingDepartment(null);
  };

  const handleFormSuccess = () => {
    loadDepartments();
    handleFormClose();
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="departments-page">
      <div className="page-header">
        <h1>Departments</h1>
        <button className="btn-primary" onClick={() => setShowForm(true)}>
          + Add Department
        </button>
      </div>

      <div className="table-container">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Description</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {departments.length === 0 ? (
              <tr>
                <td colSpan={4} className="no-data">No departments found</td>
              </tr>
            ) : (
              departments.map((department) => (
                <tr key={department.id}>
                  <td>{department.id}</td>
                  <td>{department.name}</td>
                  <td>{department.description}</td>
                  <td>
                    <button className="btn-edit" onClick={() => handleEdit(department)}>
                      Edit
                    </button>
                    <button className="btn-delete" onClick={() => handleDelete(department.id)}>
                      Delete
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {showForm && (
        <DepartmentForm
          department={editingDepartment}
          onClose={handleFormClose}
          onSuccess={handleFormSuccess}
        />
      )}
    </div>
  );
}
