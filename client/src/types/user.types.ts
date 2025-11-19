export interface UserResponse {
  id: number;
  username: string;
  email: string;
  roles: string[];
  employeeId: number | null;
  createdAt: string;
  updatedAt: string;
}

export interface AssignRolesRequest {
  userId: number;
  roleNames: string[];
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export type RoleName = 
  | 'ROLE_ADMIN' 
  | 'ROLE_MANAGER' 
  | 'ROLE_EMPLOYEE' 
  | 'ROLE_COWORKER';

export const AVAILABLE_ROLES: { value: RoleName; label: string; description: string }[] = [
  { value: 'ROLE_ADMIN', label: 'Admin', description: 'Full system access' },
  { value: 'ROLE_MANAGER', label: 'Manager', description: 'Can manage employees and approve requests' },
  { value: 'ROLE_EMPLOYEE', label: 'Employee', description: 'Standard employee access' },
  { value: 'ROLE_COWORKER', label: 'Coworker', description: 'Limited access to view colleagues' },
];
