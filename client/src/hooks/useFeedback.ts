import { useState, useEffect, useCallback } from 'react';
import { feedbackApi } from '@/api/feedback.api';
import type { PaginationParams } from '@/types/common.types';
import type { FeedbackCreateRequest, FeedbackUpdateRequest } from '@/types/feedback.types';

export function useFeedback(employeeId: number, params: PaginationParams) {
  const [data, setData] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    if (!employeeId) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await feedbackApi.getMyFeedback(employeeId, params);
      setData(result);
    } catch (err) {
      setError(err as Error);
    } finally {
      setIsLoading(false);
    }
  }, [employeeId, JSON.stringify(params)]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useFeedbackForEmployee(employeeId: number, params: PaginationParams) {
  const [data, setData] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    if (!employeeId) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await feedbackApi.getFeedbackForEmployee(employeeId, params);
      setData(result);
    } catch (err) {
      setError(err as Error);
    } finally {
      setIsLoading(false);
    }
  }, [employeeId, JSON.stringify(params)]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useCreateFeedback() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async (data: FeedbackCreateRequest, options?: { onSuccess?: () => void }) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await feedbackApi.createFeedback(data);
      if (options?.onSuccess) {
        options.onSuccess();
      }
      return result;
    } catch (err) {
      setError(err as Error);
      throw err;
    } finally {
      setIsLoading(false);
    }
  };

  return { mutate, mutateAsync: mutate, isLoading, isPending: isLoading, error };
}

export function useUpdateFeedback() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async (
    { id, data }: { id: number; data: FeedbackUpdateRequest },
    options?: { onSuccess?: () => void }
  ) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await feedbackApi.updateFeedback(id, data);
      if (options?.onSuccess) {
        options.onSuccess();
      }
      return result;
    } catch (err) {
      setError(err as Error);
      throw err;
    } finally {
      setIsLoading(false);
    }
  };

  return { mutate, mutateAsync: mutate, isLoading, isPending: isLoading, error };
}

export function useDeleteFeedback() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async (id: number, options?: { onSuccess?: () => void }) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await feedbackApi.deleteFeedback(id);
      if (options?.onSuccess) {
        options.onSuccess();
      }
      return result;
    } catch (err) {
      setError(err as Error);
      throw err;
    } finally {
      setIsLoading(false);
    }
  };

  return { mutate, mutateAsync: mutate, isLoading, isPending: isLoading, error };
}
