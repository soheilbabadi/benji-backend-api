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

/** Join a string array (e.g. tags) with a separator, skipping empties. */
export function joinList(items?: string[]): string {
  return (items ?? []).filter((x) => x && x.trim()).join("، ");
}

/** Build a short excerpt from content. */
export function excerpt(content?: string, maxLength = 160): string {
  const text = (content ?? "").trim();
  if (text.length <= maxLength) {
    return text;
  }
  return `${text.slice(0, maxLength).trim()}…`;
}