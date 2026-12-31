import type { AxiosError } from "axios";

interface ErrorBody {
  message?: string;
  detail?: string;
  error?: string;
  title?: string;
  code?: string;
  errors?: Record<string, string[]>;
}

/**
 * Maps Lost & Found API failures to Persian user-facing messages. The backend
 * returns ErrorResponse ({status, message, path}) and ProblemDetail bodies;
 * status codes (and a few known message keywords) drive the Persian text so
 * raw English backend messages are never shown to users.
 */
export function getAdvertisementErrorMessage(error: unknown): string {
  const err = error as AxiosError<ErrorBody>;
  const body = err?.response?.data;

  if (!err?.response) {
    return "اتصال به سرور برقرار نشد. اتصال اینترنت خود را بررسی کنید.";
  }

  if (body?.code === "VALIDATION_FAILED") {
    return "اطلاعات واردشده نامعتبر است. لطفاً مقادیر فرم را بررسی کنید.";
  }

  switch (err.response.status) {
    case 400:
      return "درخواست یا اطلاعات واردشده نامعتبر است.";
    case 401:
      return "برای این عملیات ابتدا وارد حساب کاربری خود شوید.";
    case 403:
      if (body?.message?.includes("Contact reveal limit")) {
        return "محدودیت نمایش شماره تماس فعال شده است؛ لطفاً کمی بعد دوباره تلاش کنید.";
      }
      return "شما مجاز به انجام این عملیات نیستید.";
    case 404:
      return "آگهی موردنظر یافت نشد یا در دسترس نیست.";
    case 406:
      return "این عملیات با وضعیت فعلی آگهی سازگار نیست.";
    case 409:
      return "آگهی هم‌زمان تغییر کرده است؛ لطفاً صفحه را تازه کنید و دوباره تلاش کنید.";
    case 422:
      return "اطلاعات واردشده نامعتبر است.";
    default:
      if (err.response.status >= 500) {
        return "خطایی در سرور رخ داد. لطفاً دوباره تلاش کنید.";
      }
      return "خطایی رخ داد. لطفاً دوباره تلاش کنید.";
  }
}
