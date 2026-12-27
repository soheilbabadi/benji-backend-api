export const AUTH_ENDPOINTS = {
  requestEmailOtp: "/api/auth/otp/email",
  /** One-call sign-in facade: verify a presented email OTP and issue tokens. */
  login: "/api/auth/login",
  refresh: "/api/auth/otp/refresh",
  logout: "/api/auth/otp/logout",
  logoutAll: "/api/auth/otp/logout/all",
} as const;
