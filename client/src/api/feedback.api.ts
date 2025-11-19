import apiClient from './client';
import type { PageResponse, PaginationParams } from '@/types/common.types';
import type { FeedbackCreateRequest, FeedbackUpdateRequest, FeedbackResponse } from '@/types/feedback.types';

export const feedbackApi = {
  createFeedback: async (feedback: FeedbackCreateRequest): Promise<FeedbackResponse> => {
    const response = await apiClient.post<FeedbackResponse>('/api/feedback', feedback);
    return response.data;
  },

  getMyFeedback: async (employeeId: number, params: PaginationParams): Promise<PageResponse<FeedbackResponse>> => {
    const id = Number(employeeId);
    if (!id || isNaN(id)) {
      throw new Error('Invalid employee ID');
    }
    const response = await apiClient.get<PageResponse<FeedbackResponse>>(`/api/feedback/employee/${id}/received`, { params });
    return response.data;
  },

  getFeedbackForEmployee: async (employeeId: number, params: PaginationParams): Promise<PageResponse<FeedbackResponse>> => {
    const id = Number(employeeId);
    if (!id || isNaN(id)) {
      throw new Error('Invalid employee ID');
    }
    const response = await apiClient.get<PageResponse<FeedbackResponse>>(`/api/feedback/employee/${id}/received`, { params });
    return response.data;
  },

  updateFeedback: async (id: number, feedback: FeedbackUpdateRequest): Promise<FeedbackResponse> => {
    const response = await apiClient.put<FeedbackResponse>(`/api/feedback/${id}`, feedback);
    return response.data;
  },

  deleteFeedback: async (id: number): Promise<void> => {
    await apiClient.delete(`/api/feedback/${id}`);
  },
};

