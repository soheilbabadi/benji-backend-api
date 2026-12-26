"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useRouter } from "next/navigation";
import { ROUTES } from "@/config/navigation";
import { authService } from "../api/auth.service";
import type {
  AuthResponseDto,
  OtpRequestDto,
  OtpVerifyRequestDto,
} from "../types/auth.types";
import { useAuth } from "./use-auth";

export function useRequestOtp() {
  return useMutation<void, unknown, OtpRequestDto>({
    mutationFn: (data) => authService.requestOtp(data),
  });
}

export function useVerifyOtp() {
  const { signIn } = useAuth();

  return useMutation<AuthResponseDto, unknown, OtpVerifyRequestDto>({
    mutationFn: (data) => authService.verifyOtp(data),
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