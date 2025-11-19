import apiClient from './client';
import type { PageResponse, PaginationParams } from '@/types/common.types';
import type { AbsenceCreateRequest, AbsenceResponse } from '@/types/absence.types';

export const absenceApi = {
  createAbsence: async (data: AbsenceCreateRequest): Promise<AbsenceResponse> => {
    const response = await apiClient.post<AbsenceResponse>('/api/absences', data);
    return response.data;
  },

  getMyAbsences: async (employeeId: number, params: PaginationParams): Promise<PageResponse<AbsenceResponse>> => {
    const id = Number(employeeId);
    if (!id || isNaN(id)) {
      throw new Error('Invalid employee ID');
    }
    const response = await apiClient.get<PageResponse<AbsenceResponse>>(`/api/absences/employee/${id}`, { params });
    return response.data;
  },

  getSubordinateAbsences: async (params: PaginationParams): Promise<PageResponse<AbsenceResponse>> => {
    const response = await apiClient.get<PageResponse<AbsenceResponse>>('/api/absences/pending/subordinates', { params });
    return response.data;
  },

  approveAbsence: async (id: number): Promise<AbsenceResponse> => {
    const response = await apiClient.put<AbsenceResponse>(`/api/absences/${id}/approval`, { approved: true });
    return response.data;
  },

  rejectAbsence: async (id: number): Promise<AbsenceResponse> => {
    const response = await apiClient.put<AbsenceResponse>(`/api/absences/${id}/approval`, { approved: false });
    return response.data;
  },

  cancelAbsence: async (id: number): Promise<AbsenceResponse> => {
    const response = await apiClient.put<AbsenceResponse>(`/api/absences/${id}/cancel`);
    return response.data;
  },
};
