import axios, {
  type AxiosError,
  type AxiosRequestConfig,
  type InternalAxiosRequestConfig,
} from "axios";
import { toStoredAuthTokens } from "@/features/auth/api/auth.mapper";
import { AUTH_ENDPOINTS } from "@/features/auth/api/auth.endpoints";
import type { AuthResponseDto } from "@/features/auth/types/auth.types";
import {
  clearStoredTokens,
  getStoredTokens,
  setStoredTokens,
  type StoredAuthTokens,
} from "@/lib/token-storage";

declare module "axios" {
  export interface AxiosRequestConfig {
    _skipAuthRefresh?: boolean;
  }
}

export const AUTH_EXPIRED_EVENT = "benji:auth-expired";

export const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

function notifyAuthExpired(): void {
  if (typeof window !== "undefined") {
    window.dispatchEvent(new Event(AUTH_EXPIRED_EVENT));
  }
}

apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const tokens = getStoredTokens();
  if (tokens?.accessToken) {
    config.headers.Authorization = `Bearer ${tokens.accessToken}`;
  }
  return config;
});

let refreshPromise: Promise<StoredAuthTokens | null> | null = null;

async function refreshAccessToken(): Promise<StoredAuthTokens | null> {
  const tokens = getStoredTokens();
  if (!tokens?.refreshToken) {
    return null;
  }

  try {
    const response = await axios.post<AuthResponseDto>(
      `${API_BASE_URL}${AUTH_ENDPOINTS.refresh}`,
      { refreshToken: tokens.refreshToken },
      { headers: { "Content-Type": "application/json" } },
    );
    const nextTokens = toStoredAuthTokens(response.data);
    setStoredTokens(nextTokens);
    return nextTokens;
  } catch {
    return null;
  }
}

apiClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config as
      | (AxiosRequestConfig & { _retry?: boolean })
      | undefined;

    if (
      error.response?.status !== 401 ||
      !originalRequest ||
      originalRequest._skipAuthRefresh ||
      originalRequest._retry
    ) {
      return Promise.reject(error);
    }

    originalRequest._retry = true;

    refreshPromise ??= refreshAccessToken().finally(() => {
      refreshPromise = null;
    });

    const tokens = await refreshPromise;
    if (!tokens) {
      clearStoredTokens();
      notifyAuthExpired();
      return Promise.reject(error);
    }

    originalRequest.headers = {
      ...originalRequest.headers,
      Authorization: `Bearer ${tokens.accessToken}`,
    };
    return apiClient(originalRequest);
  },
);

export default apiClient;
