import type { BlogPostStatus, CommentStatus } from "../types/blog.types";

/** Format an ISO instant to a Persian/Gregorian date-time string. */
export function formatDateTime(iso?: string): string {
  if (!iso) {
    return "—";
  }
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) {
    return "—";
  }
  return new Intl.DateTimeFormat("fa-IR", {
    year: "numeric",
    month: "long",
    day: "numeric",
  }).format(date);
}

export const POST_STATUS_LABELS: Record<BlogPostStatus, string> = {
  DRAFT: "پیش‌نویس",
  PENDING_REVIEW: "در انتظار بررسی",
  PUBLISHED: "منتشر شده",
  ARCHIVED: "بایگانی شده",
};

export const COMMENT_STATUS_LABELS: Record<CommentStatus, string> = {
  PENDING: "در انتظار بررسی",
  APPROVED: "تایید شده",
  SPAM: "هرزنامه",
  DELETED: "حذف شده",
};