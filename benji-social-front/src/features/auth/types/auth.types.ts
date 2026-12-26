export interface OtpRequestDto {
  mobile: string;
}

export interface OtpVerifyRequestDto {
  mobile: string;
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
