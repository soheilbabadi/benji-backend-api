import apiClient from "@/lib/axios";
import type {
  AuthResponseDto,
  OtpRequestDto,
  OtpVerifyRequestDto,
} from "../types/auth.types";
import { AUTH_ENDPOINTS } from "./auth.endpoints";

export const authService = {
  requestOtp: async (data: OtpRequestDto): Promise<void> => {
    await apiClient.post<void>(AUTH_ENDPOINTS.requestOtp, data, {
      _skipAuthRefresh: true,
    });
  },

  verifyOtp: async (data: OtpVerifyRequestDto): Promise<AuthResponseDto> => {
    const response = await apiClient.post<AuthResponseDto>(
      AUTH_ENDPOINTS.verifyOtp,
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
