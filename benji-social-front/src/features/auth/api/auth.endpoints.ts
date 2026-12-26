export const AUTH_ENDPOINTS = {
  requestOtp: "/api/auth/otp",
  verifyOtp: "/api/auth/otp/verify",
  refresh: "/api/auth/otp/refresh",
  logout: "/api/auth/otp/logout",
  logoutAll: "/api/auth/otp/logout/all",
} as const;
