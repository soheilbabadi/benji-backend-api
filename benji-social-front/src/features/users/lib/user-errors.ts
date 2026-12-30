import type { AxiosError } from "axios";

/**
 * Stable backend error codes for the avatar endpoints, produced by
 * `BenjiCustomException` and rendered as RFC 7807 ProblemDetail with a `code`
 * property. Mapped to Persian user-facing messages.
 */
const USER_ERROR_MESSAGES: Record<string, string> = {
  INVALID_AVATAR: "فقط تصویر با فرمت JPEG، PNG یا WebP مجاز است.",
  AVATAR_TOO_LARGE: "حجم تصویر نباید بیشتر از ۵ مگابایت باشد.",
  AVATAR_STORAGE_UNAVAILABLE:
    "سرویس ذخیره‌سازی تصویر در حال حاضر در دسترس نیست. لطفاً بعداً تلاش کنید.",
  PROFILE_NOT_FOUND: "پروفایل کاربر یافت نشد.",
};

interface ErrorBody {
  code?: string;
  message?: string;
  detail?: string;
  title?: string;
  error?: string;
}

/**
 * Map a failed user/avatar request to a Persian message. Prefers the backend's
 * stable error code, then its ProblemDetail `detail`/`message`, then a
 * status-based default. Never surfaces raw technical details.
 */
export function getUserErrorMessage(error: unknown): string {
  const err = error as AxiosError<ErrorBody>;

  if (!err?.response) {
    return "اتصال به سرور برقرار نشد. اتصال اینترنت خود را بررسی کنید.";
  }

  const body = err.response.data;
  if (body?.code && USER_ERROR_MESSAGES[body.code]) {
    return USER_ERROR_MESSAGES[body.code];
  }

  const status = err.response.status;
  if (status === 401) {
    return "نشست شما منقضی شده است. لطفاً دوباره وارد شوید.";
  }
  if (status === 403) {
    return "شما مجاز به انجام این عملیات نیستید.";
  }
  if (status === 413) {
    return "حجم تصویر نباید بیشتر از ۵ مگابایت باشد.";
  }
  if (status === 503) {
    return "سرویس ذخیره‌سازی تصویر در حال حاضر در دسترس نیست. لطفاً بعداً تلاش کنید.";
  }
  if (body?.detail) {
    return body.detail;
  }
  if (body?.message) {
    return body.message;
  }
  return "خطایی در بارگذاری تصویر رخ داد. لطفاً دوباره تلاش کنید.";
}
