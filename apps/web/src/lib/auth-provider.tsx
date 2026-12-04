"use client";

import React, { createContext, useCallback, useContext } from "react";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import type { AuthUserSummary } from "@tejas-nirman/contracts";
import { ApiClientError, apiRequest } from "./api-client";

interface AuthContextValue {
  user: AuthUserSummary | null;
  isLoading: boolean;
  isAuthenticated: boolean;
  error: Error | null;
  refetchSession: () => Promise<void>;
  switchOrganization: (orgId: string) => Promise<void>;
  logout: () => Promise<void>;
  hasPermission: (permissionCode: string) => boolean;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export const AUTH_QUERY_KEY = ["auth", "me"] as const;

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const queryClient = useQueryClient();

  const { data, isLoading, error, refetch } = useQuery({
    queryKey: AUTH_QUERY_KEY,
    queryFn: async () => {
      try {
        const res = await apiRequest<AuthUserSummary>("/auth/me");
        return res.data;
      } catch (err) {
        if (err instanceof ApiClientError && err.status === 401) {
          return null;
        }
        throw err;
      }
    }
  });

  const refetchSession = useCallback(async () => {
    await refetch();
  }, [refetch]);

  const switchOrganization = useCallback(
    async (orgId: string) => {
      const res = await apiRequest<AuthUserSummary>(`/orgs/${orgId}/switch`, {
        method: "POST"
      });
      queryClient.setQueryData(AUTH_QUERY_KEY, res.data);
      await queryClient.invalidateQueries({ queryKey: ["org"] });
    },
    [queryClient]
  );

  const logout = useCallback(async () => {
    await apiRequest<void>("/auth/logout", { method: "POST" }).catch(() => undefined);
    queryClient.setQueryData(AUTH_QUERY_KEY, null);
    queryClient.removeQueries({ queryKey: ["org"] });
  }, [queryClient]);

  const hasPermission = useCallback(
    (permissionCode: string) => {
      return Boolean(data?.activeOrganization?.permissions.includes(permissionCode));
    },
    [data]
  );

  return (
    <AuthContext.Provider
      value={{
        user: data ?? null,
        isLoading,
        isAuthenticated: Boolean(data),
        error: error instanceof Error ? error : null,
        refetchSession,
        switchOrganization,
        logout,
        hasPermission
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error("useAuth must be used inside AuthProvider");
  }
  return ctx;
}
