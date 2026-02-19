import axios from 'axios';
import type { LoginRequest, LoginResponse, Employee, Department, AuditLog } from '../types';

const api = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const authService = {
  login: async (credentials: LoginRequest): Promise<LoginResponse> => {
    const response = await api.post<LoginResponse>('/auth/login', credentials);
    return response.data;
  },
  
  register: async (credentials: LoginRequest): Promise<LoginResponse> => {
    const response = await api.post<LoginResponse>('/auth/register', credentials);
    return response.data;
  },
  
  logout: () => {
    localStorage.removeItem('token');
  },
  
  isAuthenticated: (): boolean => {
    return !!localStorage.getItem('token');
  },
};

export const employeeService = {
  getAll: async (): Promise<Employee[]> => {
    const response = await api.get<Employee[]>('/api/employees');
    return response.data;
  },
  
  getById: async (id: number): Promise<Employee> => {
    const response = await api.get<Employee>(`/api/employees/${id}`);
    return response.data;
  },
  
  create: async (employee: Omit<Employee, 'id'>): Promise<Employee> => {
    const response = await api.post<Employee>('/api/employees', employee);
    return response.data;
  },
  
  update: async (id: number, employee: Omit<Employee, 'id'>): Promise<Employee> => {
    const response = await api.put<Employee>(`/api/employees/${id}`, employee);
    return response.data;
  },
  
  delete: async (id: number): Promise<void> => {
    await api.delete(`/api/employees/${id}`);
  },
};

export const departmentService = {
  getAll: async (): Promise<Department[]> => {
    const response = await api.get<Department[]>('/api/departments');
    return response.data;
  },
  
  getById: async (id: number): Promise<Department> => {
    const response = await api.get<Department>(`/api/departments/${id}`);
    return response.data;
  },
  
  create: async (department: Omit<Department, 'id'>): Promise<Department> => {
    const response = await api.post<Department>('/api/departments', department);
    return response.data;
  },
  
  update: async (id: number, department: Omit<Department, 'id'>): Promise<Department> => {
    const response = await api.put<Department>(`/api/departments/${id}`, department);
    return response.data;
  },
  
  delete: async (id: number): Promise<void> => {
    await api.delete(`/api/departments/${id}`);
  },
};

export const auditService = {
  getByEntity: async (entityName: string): Promise<AuditLog[]> => {
    const response = await api.get<AuditLog[]>(`/api/audit-logs/${entityName}`);
    return response.data;
  },
  
  getByEntityAndId: async (entityName: string, entityId: number): Promise<AuditLog[]> => {
    const response = await api.get<AuditLog[]>(`/api/audit-logs/${entityName}/${entityId}`);
    return response.data;
  },
};

export const userService = {
  getAll: async (): Promise<any[]> => {
    const response = await api.get<any[]>('/api/users');
    return response.data;
  },
  
  create: async (userData: { username: string; password: string; role: string }): Promise<string> => {
    const response = await api.post<string>('/auth/admin/create-user', userData);
    return response.data;
  },
  
  update: async (id: number, userData: { username?: string; password?: string; role?: string }): Promise<any> => {
    const response = await api.put<any>(`/api/users/${id}`, userData);
    return response.data;
  },
  
  delete: async (id: number): Promise<void> => {
    await api.delete(`/api/users/${id}`);
  },
};

export default api;
