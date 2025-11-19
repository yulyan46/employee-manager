export interface EmployeeResponse {
  id: number;
  userId?: number;
  username?: string;
  firstName: string;
  lastName: string;
  fullName: string;
  email: string;
  phoneNumber?: string;
  department?: string;
  jobTitle?: string;
  hireDate: string;
  managerId?: number;
  managerName?: string;
  roles?: string[];
}

export interface EmployeeUpdateRequest {
  firstName?: string;
  lastName?: string;
  email?: string;
  phoneNumber?: string;
  department?: string;
  jobTitle?: string;
  hireDate?: string;
  managerId?: number;
}
