export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phoneNumber?: string;
  department?: string;
  jobTitle?: string;
  hireDate: string;
  managerId?: number;
}

export interface AuthResponse {
  token: string;
  type: string;
  userId: number;
  username: string;
  email: string;
  roles: string[];
  employeeId: number;
  fullName: string;
}

export interface User {
  userId: number;
  username: string;
  email: string;
  roles: string[];
  employeeId: number;
  fullName: string;
  token: string;
}
