import axios from './client';
import type { UserResponse, AssignRolesRequest, ApiResponse } from '../types/user.types';

/**
 * Get user by ID (Admin only)
 */
export const getUserById = async (userId: number): Promise<UserResponse> => {
  const response = await axios.get<UserResponse>(`/api/users/${userId}`);
  return response.data;
};

/**
 * Get user by username (Admin only)
 */
export const getUserByUsername = async (username: string): Promise<UserResponse> => {
  const response = await axios.get<UserResponse>(`/api/users/username/${username}`);
  return response.data;
};

/**
 * Assign roles to a user (Admin only)
 */
export const assignRoles = async (
  request: AssignRolesRequest
): Promise<ApiResponse<UserResponse>> => {
  const response = await axios.post<ApiResponse<UserResponse>>('/api/users/assign-roles', request);
  return response.data;
};

/**
 * Remove a role from a user (Admin only)
 */
export const removeRole = async (
  userId: number,
  roleName: string
): Promise<ApiResponse<UserResponse>> => {
  const response = await axios.delete<ApiResponse<UserResponse>>(
    `/api/users/${userId}/roles/${roleName}`
  );
  return response.data;
};
