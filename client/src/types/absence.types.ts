import { AbsenceType, AbsenceStatus } from "./common.types";

export interface AbsenceCreateRequest {
  startDate: string;
  endDate: string;
  absenceType: AbsenceType;
  reason?: string;
}

export interface AbsenceResponse {
  id: number;
  employeeId: number;
  employeeName: string;
  startDate: string;
  endDate: string;
  absenceType: AbsenceType;
  status: AbsenceStatus;
  reason?: string;
  approvedById?: number;
  approvedByName?: string;
  approvedAt?: string;
  rejectionReason?: string;
  createdAt: string;
  updatedAt: string;
}
