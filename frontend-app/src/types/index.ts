export interface Department {
  id: number;
  name: string;
  description: string;
}

export interface Employee {
  id: number;
  name: string;
  email: string;
  department: Department | null;
}

export interface User {
  username: string;
  role: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
}

export interface AuditLog {
  id: number;
  entityName: string;
  entityId: number;
  operation: string;
  timestamp: string;
  performedBy: string;
  oldValue: string | null;
  newValue: string | null;
}
