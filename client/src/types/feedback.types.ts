export interface FeedbackCreateRequest {
  toEmployeeId: number;
  message: string;
}

export interface FeedbackUpdateRequest {
  message?: string;
}

export interface FeedbackResponse {
  id: number;
  fromEmployeeId: number;
  fromEmployeeName: string;
  toEmployeeId: number;
  toEmployeeName: string;
  message: string;
  createdAt: string;
  updatedAt: string;
}
