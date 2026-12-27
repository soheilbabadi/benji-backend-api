/** `POST /api/auth/otp/email` — primary signup/login entry point. */
export interface EmailOtpRequestDto {
  email: string;
  /** Optional phone, attached to the account on first sign-in. */
  phone?: string | null;
}

/** `POST /api/auth/login` and `POST /api/auth/otp/email/verify`. */
export interface EmailOtpVerifyRequestDto {
  email: string;
  code: string;
}

export interface RefreshRequestDto {
  refreshToken: string;
}

export interface LogoutRequestDto {
  refreshToken: string;
}

export interface AuthResponseDto {
  accessToken: string;
  refreshToken: string;
  expiresInSeconds: number;
  userId: string;
}

export type AuthStatus = "loading" | "authenticated" | "anonymous";

export type SignOutCause = "user" | "session_expired" | null;

export interface AuthState {
  status: AuthStatus;
  userId: string | null;
  signOutCause: SignOutCause;
}
