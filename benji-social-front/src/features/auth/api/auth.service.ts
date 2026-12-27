import apiClient from "@/lib/axios";
import type {
  AuthResponseDto,
  EmailOtpRequestDto,
  EmailOtpVerifyRequestDto,
} from "../types/auth.types";
import { AUTH_ENDPOINTS } from "./auth.endpoints";

export const authService = {
  /** Send an email OTP (signup/login entry point; phone is optional). */
  requestEmailOtp: async (data: EmailOtpRequestDto): Promise<void> => {
    await apiClient.post<void>(AUTH_ENDPOINTS.requestEmailOtp, data, {
      _skipAuthRefresh: true,
    });
  },

  /** Verify an email OTP and sign in; the account is created on first use. */
  login: async (data: EmailOtpVerifyRequestDto): Promise<AuthResponseDto> => {
    const response = await apiClient.post<AuthResponseDto>(
      AUTH_ENDPOINTS.login,
      data,
      { _skipAuthRefresh: true },
    );
    return response.data;
  },

  refresh: async (refreshToken: string): Promise<AuthResponseDto> => {
    const response = await apiClient.post<AuthResponseDto>(
      AUTH_ENDPOINTS.refresh,
      { refreshToken },
      { _skipAuthRefresh: true },
    );
    return response.data;
  },

  logout: async (refreshToken: string): Promise<void> => {
    await apiClient.post<void>(
      AUTH_ENDPOINTS.logout,
      { refreshToken },
      { _skipAuthRefresh: true },
    );
  },

  logoutAll: async (): Promise<void> => {
    await apiClient.post<void>(AUTH_ENDPOINTS.logoutAll);
  },
};
