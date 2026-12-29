import type { AxiosError } from "axios";

interface ErrorBody {
  message?: string;
  detail?: string;
  error?: string;
  title?: string;
  /** Seconds until the next submission is allowed, sent with a 429. */
  retryAfterSeconds?: number;
}

/**
 * Extract a readable message from an Axios error, preferring the backend's
 * ProblemDetail `detail`/`message`, then falling back to a status-based default.
 */
export function getApiErrorMessage(error: unknown): string {
  const err = error as AxiosError<ErrorBody>;
  const body = err?.response?.data;

  if (!err?.response) {
    return "اتصال به سرور برقرار نشد. اتصال اینترنت خود را بررسی کنید.";
  }

  // Rate limit: build the waiting hint from the server's own retry values so the
  // visitor is told precisely how long to wait.
  if (err.response.status === 429) {
    const retryAfter =
      body?.retryAfterSeconds ??
      Number(err.response.headers?.["retry-after"] ?? NaN);
    if (Number.isFinite(retryAfter) && retryAfter > 0) {
      return `حد مجاز ارسال دیدگاه پر شده است. لطفاً ${Math.ceil(retryAfter)} ثانیه دیگر دوباره تلاش کنید.`;
    }
    return "حد مجاز ارسال دیدگاه پر شده است. لطفاً چند دقیقه دیگر دوباره تلاش کنید.";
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