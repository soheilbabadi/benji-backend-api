import type { AxiosError } from "axios";

interface ErrorBody {
  message?: string;
  detail?: string;
  error?: string;
  title?: string;
  /** Backend error code, e.g. PET_NOT_FOUND. */
  code?: string;
}

/**
 * Extracts a readable Persian message from an Axios error for pet operations.
 * Prefers the backend's ProblemDetail `detail`/`message`, then maps common
 * status codes; the backend's pet errors use the PET_API format
 * ({code, message}).
 */
export function getPetApiErrorMessage(error: unknown): string {
  const err = error as AxiosError<ErrorBody>;
  const body = err?.response?.data;

  if (!err?.response) {
    return "اتصال به سرور برقرار نشد. اتصال اینترنت خود را بررسی کنید.";
  }

  if (body?.detail) {
    return body.detail;
  }
  if (body?.message) {
    return body.message;
  }
  if (body?.title) {
    return body.title;
  }

  switch (err.response.status) {
    case 400:
      return "درخواست نامعتبر است. لطفاً مقادیر وارد شده را بررسی کنید.";
    case 401:
      return "برای این عملیات ابتدا وارد شوید.";
    case 403:
      return "شما مجاز به انجام این عملیات نیستید.";
    case 404:
      return "حیوان مورد نظر یافت نشد.";
    case 409:
      return "این عملیات با وضعیت فعلی حیوان سازگار نیست.";
    case 413:
      return "حجم تصویر انتخاب‌شده بیشتر از حد مجاز است.";
    case 415:
      return "فرمت تصویر پشتیبانی نمی‌شود. فقط JPEG، PNG یا WebP مجاز است.";
    default:
      return "خطایی رخ داد. لطفاً دوباره تلاش کنید.";
  }
}