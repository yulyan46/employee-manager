import { useState, useEffect, useCallback } from 'react';
import { getUserById, getUserByUsername, assignRoles, removeRole } from '@/api/user.api';
import type { UserResponse, AssignRolesRequest, ApiResponse } from '@/types/user.types';

export function useUser(userId?: number) {
  const [data, setData] = useState<UserResponse | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    if (!userId) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await getUserById(userId);
      setData(result);
    } catch (err) {
      setError(err as Error);
    } finally {
      setIsLoading(false);
    }
  }, [userId]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useUserByUsername(username?: string) {
  const [data, setData] = useState<UserResponse | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    if (!username) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await getUserByUsername(username);
      setData(result);
    } catch (err) {
      setError(err as Error);
    } finally {
      setIsLoading(false);
    }
  }, [username]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useAssignRoles() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async (
    data: AssignRolesRequest,
    options?: { onSuccess?: (data: ApiResponse<UserResponse>) => void; onError?: (error: Error) => void }
  ) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await assignRoles(data);
      if (options?.onSuccess) {
        options.onSuccess(result);
      } else {
        alert(result.message || 'Roles assigned successfully');
      }
      return result;
    } catch (err) {
      const error = err as Error;
      setError(error);
      if (options?.onError) {
        options.onError(error);
      } else {
        alert(error.message || 'Failed to assign roles');
      }
      throw error;
    } finally {
      setIsLoading(false);
    }
  };

  return { mutate, mutateAsync: mutate, isLoading, isPending: isLoading, error };
}

export function useRemoveRole() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async (
    { userId, roleName }: { userId: number; roleName: string },
    options?: { onSuccess?: (data: ApiResponse<UserResponse>) => void; onError?: (error: Error) => void }
  ) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await removeRole(userId, roleName);
      if (options?.onSuccess) {
        options.onSuccess(result);
      } else {
        alert(result.message || 'Role removed successfully');
      }
      return result;
    } catch (err) {
      const error = err as Error;
      setError(error);
      if (options?.onError) {
        options.onError(error);
      } else {
        alert(error.message || 'Failed to remove role');
      }
      throw error;
    } finally {
      setIsLoading(false);
    }
  };

  return { mutate, mutateAsync: mutate, isLoading, isPending: isLoading, error };
}
