import apiClient from './client';
import type { EmployeeResponse, EmployeeUpdateRequest } from '@/types/employee.types';
import type { PageResponse, PaginationParams } from '@/types/common.types';

export const employeeApi = {
  getEmployees: async (params?: PaginationParams): Promise<PageResponse<EmployeeResponse>> => {
    const response = await apiClient.get<PageResponse<EmployeeResponse>>('/api/employees', { params });
    return response.data;
  },

  getEmployee: async (id: number): Promise<EmployeeResponse> => {
    const response = await apiClient.get<EmployeeResponse>(`/api/employees/${id}`);
    return response.data;
  },

  getCurrentEmployee: async (): Promise<EmployeeResponse> => {
    const user = localStorage.getItem('user');
    if (!user) {
      throw new Error('User not authenticated');
    }
    const { employeeId } = JSON.parse(user);
    const response = await apiClient.get<EmployeeResponse>(`/api/employees/${employeeId}`);
    return response.data;
  },

  updateEmployee: async (id: number, employee: EmployeeUpdateRequest): Promise<EmployeeResponse> => {
    const response = await apiClient.put<EmployeeResponse>(`/api/employees/${id}`, employee);
    return response.data;
  },

  deleteEmployee: async (id: number): Promise<void> => {
    await apiClient.delete(`/api/employees/${id}`);
  },

  searchEmployees: async (query: string, params?: PaginationParams): Promise<PageResponse<EmployeeResponse>> => {
    const response = await apiClient.get<PageResponse<EmployeeResponse>>('/api/employees/search', {
      params: { keyword: query, ...params },
    });
    return response.data;
  },

  getSubordinates: async (managerId: number): Promise<EmployeeResponse[]> => {
    const response = await apiClient.get<EmployeeResponse[]>(`/api/employees/${managerId}/subordinates`);
    return response.data;
  },
};
