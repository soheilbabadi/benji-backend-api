"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useRouter } from "next/navigation";
import { ROUTES } from "@/config/navigation";
import { authService } from "../api/auth.service";
import type {
  AuthResponseDto,
  EmailOtpRequestDto,
  EmailOtpVerifyRequestDto,
} from "../types/auth.types";
import { useAuth } from "./use-auth";

/**
 * Request an email OTP (signup/login entry point; phone is optional). Drives
 * step 1 of the auth flow.
 */
export function useRequestEmailOtp() {
  return useMutation<void, unknown, EmailOtpRequestDto>({
    mutationFn: (data) => authService.requestEmailOtp(data),
  });
}

/**
 * One-call sign-in: verify a presented email code and store the session.
 * Driven by step 2 of the auth flow.
 */
export function useLogin() {
  const { signIn } = useAuth();

  return useMutation<AuthResponseDto, unknown, EmailOtpVerifyRequestDto>({
    mutationFn: (data) => authService.login(data),
    onSuccess: (response) => {
      signIn(response);
    },
  });
}

export function useLogout() {
  const { logout } = useAuth();
  const queryClient = useQueryClient();
  const router = useRouter();

  return useMutation<void, unknown, void>({
    mutationFn: async () => {
      await logout();
    },
    onSettled: () => {
      queryClient.clear();
    },
    onSuccess: () => {
      router.push(ROUTES.home);
    },
  });
}