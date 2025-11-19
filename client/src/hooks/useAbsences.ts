import { useState, useEffect, useCallback } from 'react';
import { absenceApi } from '@/api/absence.api';
import type { PaginationParams } from '@/types/common.types';
import type { AbsenceCreateRequest } from '@/types/absence.types';

export function useAbsences(employeeId: number, params: PaginationParams) {
  const [data, setData] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    if (!employeeId) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await absenceApi.getMyAbsences(employeeId, params);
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

export function useSubordinateAbsences(params: PaginationParams) {
  const [data, setData] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await absenceApi.getSubordinateAbsences(params);
      setData(result);
    } catch (err) {
      setError(err as Error);
    } finally {
      setIsLoading(false);
    }
  }, [JSON.stringify(params)]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useCreateAbsence() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async (data: AbsenceCreateRequest, options?: { onSuccess?: () => void }) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await absenceApi.createAbsence(data);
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

export function useApproveAbsence() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async ({ id }: { id: number }, options?: { onSuccess?: () => void }) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await absenceApi.approveAbsence(id);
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

export function useRejectAbsence() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async ({ id }: { id: number }, options?: { onSuccess?: () => void }) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await absenceApi.rejectAbsence(id);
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

export function useCancelAbsence() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async (id: number, options?: { onSuccess?: () => void }) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await absenceApi.cancelAbsence(id);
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
