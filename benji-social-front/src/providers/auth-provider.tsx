"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { usePathname } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";
import { toStoredAuthTokens } from "@/features/auth/api/auth.mapper";
import { authService } from "@/features/auth/api/auth.service";
import {
  AuthContext,
  type AuthContextValue,
} from "@/features/auth/hooks/use-auth";
import type {
  AuthResponseDto,
  AuthStatus,
  SignOutCause,
} from "@/features/auth/types/auth.types";
import { AUTH_EXPIRED_EVENT } from "@/lib/axios";
import {
  clearStoredTokens,
  getStoredTokens,
  setStoredTokens,
} from "@/lib/token-storage";

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const queryClient = useQueryClient();
  const pathname = usePathname();
  const [status, setStatus] = useState<AuthStatus>("loading");
  const [userId, setUserId] = useState<string | null>(null);
  const [signOutCause, setSignOutCause] = useState<SignOutCause>(null);
  const [lastPathname, setLastPathname] = useState(pathname);

  // Clear the transient sign-out cause once navigation has moved on.
  if (lastPathname !== pathname) {
    setLastPathname(pathname);
    if (signOutCause !== null) {
      setSignOutCause(null);
    }
  }

  useEffect(() => {
    let cancelled = false;

    const resolve = async () => {
      const stored = getStoredTokens();
      if (!stored) {
        if (!cancelled) {
          setStatus("anonymous");
          setUserId(null);
        }
        return;
      }

      if (stored.expiresAt > Date.now()) {
        if (!cancelled) {
          setStatus("authenticated");
          setUserId(stored.userId);
        }
        return;
      }

      try {
        const refreshed = await authService.refresh(stored.refreshToken);
        if (cancelled) {
          return;
        }
        const next = toStoredAuthTokens(refreshed);
        setStoredTokens(next);
        setStatus("authenticated");
        setUserId(next.userId);
      } catch {
        if (cancelled) {
          return;
        }
        clearStoredTokens();
        setStatus("anonymous");
        setUserId(null);
      }
    };

    void resolve();

    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(() => {
    const handleAuthExpired = () => {
      setStatus("anonymous");
      setUserId(null);
      setSignOutCause("session_expired");
      queryClient.clear();
    };
    window.addEventListener(AUTH_EXPIRED_EVENT, handleAuthExpired);
    return () => {
      window.removeEventListener(AUTH_EXPIRED_EVENT, handleAuthExpired);
    };
  }, [queryClient]);

  const signIn = useCallback((response: AuthResponseDto) => {
    setStoredTokens(toStoredAuthTokens(response));
    setStatus("authenticated");
    setUserId(response.userId);
    setSignOutCause(null);
  }, []);

  const logout = useCallback(async () => {
    try {
      await authService.logoutAll();
    } catch {
      // Local session is cleared even if the server call fails.
    } finally {
      clearStoredTokens();
      setStatus("anonymous");
      setUserId(null);
      setSignOutCause("user");
      queryClient.clear();
    }
  }, [queryClient]);

  const value = useMemo<AuthContextValue>(
    () => ({ status, userId, signOutCause, signIn, logout }),
    [status, userId, signOutCause, signIn, logout],
  );

  return <AuthContext value={value}>{children}</AuthContext>;
}
