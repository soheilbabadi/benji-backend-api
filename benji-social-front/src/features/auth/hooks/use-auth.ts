"use client";

import { createContext, useContext } from "react";
import type { AuthResponseDto, AuthState } from "../types/auth.types";

export interface AuthContextValue extends AuthState {
  signIn: (response: AuthResponseDto) => void;
  logout: () => Promise<void>;
}

export const ANONYMOUS_AUTH_STATE: AuthContextValue = {
  status: "anonymous",
  userId: null,
  signOutCause: null,
  signIn: () => {},
  logout: async () => {},
};

export const AuthContext = createContext<AuthContextValue | null>(null);

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  return context ?? ANONYMOUS_AUTH_STATE;
}
