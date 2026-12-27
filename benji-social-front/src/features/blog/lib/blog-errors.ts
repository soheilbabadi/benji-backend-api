import type { AxiosError } from "axios";

interface ErrorBody {
  message?: string;
  detail?: string;
  error?: string;
  title?: string;
}

/**
 * Extract a readable message from an Axios error, preferring the backend's
 * ProblemDetail `detail`/`message`, then falling back to a status-based default.
 */
export function getApiErrorMessage(error: unknown): string {
  const err = error as AxiosError<ErrorBody>;
  const body = err?.response?.data;
  if (body?.detail) {
    return body.detail;
  }
  if (body?.message) {
    return body.message;
  }
  if (body?.title) {
    return body.title;
  }
  if (!err?.response) {
    return "اتصال به سرور برقرار نشد. اتصال اینترنت خود را بررسی کنید.";
  }
  if (err.response.status === 401) {
    return "برای این عملیات ابتدا وارد شوید.";
  }
  if (err.response.status === 403) {
    return "شما مجاز به انجام این عملیات نیستید.";
  }
  if (err.response.status === 404) {
    return "مورد درخواستی یافت نشد.";
  }
  return "خطایی رخ داد. لطفاً دوباره تلاش کنید.";
}