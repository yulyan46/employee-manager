export enum AbsenceType {
  VACATION = "VACATION",
  SICK_LEAVE = "SICK_LEAVE",
  PERSONAL_LEAVE = "PERSONAL_LEAVE"
}

export enum AbsenceStatus {
  PENDING = "PENDING",
  APPROVED = "APPROVED",
  REJECTED = "REJECTED",
  CANCELLED = "CANCELLED",
}

export interface PaginationParams {
  page?: number;
  size?: number;
  sort?: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}
