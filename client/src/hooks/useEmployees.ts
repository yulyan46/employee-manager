import { useState, useEffect, useCallback } from "react";
import { employeeApi } from "@/api/employee.api";
import type { EmployeeUpdateRequest } from "@/types/employee.types";
import type { PaginationParams } from "@/types/common.types";

export function useEmployees(params?: PaginationParams) {
  const [data, setData] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await employeeApi.getEmployees(params);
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

export function useEmployee(id: number) {
  const [data, setData] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    if (!id) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await employeeApi.getEmployee(id);
      setData(result);
    } catch (err) {
      setError(err as Error);
    } finally {
      setIsLoading(false);
    }
  }, [id]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useCurrentEmployee() {
  const [data, setData] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await employeeApi.getCurrentEmployee();
      setData(result);
    } catch (err) {
      setError(err as Error);
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useSearchEmployees(query: string) {
  const [data, setData] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    if (query.length === 0) {
      setData(null);
      return;
    }
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await employeeApi.searchEmployees(query);
      setData(result);
    } catch (err) {
      setError(err as Error);
    } finally {
      setIsLoading(false);
    }
  }, [query]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useSubordinates(managerId: number) {
  const [data, setData] = useState<any>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const refetch = useCallback(async () => {
    if (!managerId) return;
    
    setIsLoading(true);
    setError(null);
    try {
      const result = await employeeApi.getSubordinates(managerId);
      setData(result);
    } catch (err) {
      setError(err as Error);
    } finally {
      setIsLoading(false);
    }
  }, [managerId]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useUpdateEmployee() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async (
    { id, data }: { id: number; data: EmployeeUpdateRequest },
    options?: { onSuccess?: () => void }
  ) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await employeeApi.updateEmployee(id, data);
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

export function useDeleteEmployee() {
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const mutate = async (id: number, options?: { onSuccess?: () => void }) => {
    setIsLoading(true);
    setError(null);
    try {
      const result = await employeeApi.deleteEmployee(id);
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
