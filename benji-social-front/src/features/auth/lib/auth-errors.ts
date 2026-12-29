import type { AxiosError } from "axios";

/**
 * Backend error codes for the OTP/auth flow, as produced by the
 * `BenjiCustomException` auth error types (rendered as RFC 7807 ProblemDetail
 * with a `code` property). Mapped here to stable Persian user-facing messages.
 */
const AUTH_ERROR_MESSAGES: Record<string, string> = {
  INVALID_MOBILE_NUMBER: "شماره موبایل معتبر نیست.",
  OTP_INVALID: "کد وارد شده صحیح نیست. لطفاً دوباره تلاش کنید.",
  OTP_EXPIRED: "کد وارد شده منقضی شده است. لطفاً کد جدید درخواست کنید.",
  OTP_TOO_MANY_ATTEMPTS:
    "تعداد تلاش‌های ناموفق بیش از حد مجاز است. لطفاً کد جدید درخواست کنید.",
  OTP_RATE_LIMITED:
    "درخواست‌های شما بیش از حد مجاز است. لطفاً کمی بعد دوباره تلاش کنید.",
  USER_BLOCKED: "حساب شما اجازه ورود ندارد.",
  INVALID_EMAIL: "ایمیل معتبر نیست.",
  VALIDATION_FAILED: "اطلاعات وارد شده معتبر نیست.",
};

/** Extract the stable error code from an Axios error, if the backend supplied one. */
export function getAuthErrorCode(error: AxiosError): string | null {
  const data = error.response?.data as
    | { code?: string; retryAfterSeconds?: number }
    | undefined;
  if (data && typeof data.code === "string") {
    return data.code;
  }
  return null;
}

/** Extract the backend-provided retry-after (seconds), if present. */
export function getAuthRetryAfterSeconds(error: AxiosError): number | null {
  const data = error.response?.data as { retryAfterSeconds?: number } | undefined;
  const value =
    data?.retryAfterSeconds ??
    (error.response?.headers?.["retry-after"]
      ? Number(error.response.headers["retry-after"])
      : undefined);
  return typeof value === "number" && Number.isFinite(value) && value > 0 ? value : null;
}

/**
 * Map a failed auth request to a Persian message. Prefers the backend error
 * code; falls back to a network-level message when the request never reached
 * the server.
 */
export function getAuthErrorMessage(error: AxiosError): string {
  const code = getAuthErrorCode(error);
  if (code && AUTH_ERROR_MESSAGES[code]) {
    return AUTH_ERROR_MESSAGES[code];
  }
  if (!error.response) {
    return "اتصال به سرور برقرار نشد. اتصال اینترنت خود را بررسی کنید.";
  }
  return "خطایی رخ داد. لطفاً دوباره تلاش کنید.";
}