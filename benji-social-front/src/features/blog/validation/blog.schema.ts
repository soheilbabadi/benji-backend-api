import { z } from "zod";
import type { BlogPostStatus, CommentStatus } from "../types/blog.types";

export const BLOG_POST_STATUSES: BlogPostStatus[] = [
  "DRAFT",
  "PENDING_REVIEW",
  "PUBLISHED",
  "ARCHIVED",
];

export const postFormSchema = z.object({
  title: z
    .string()
    .trim()
    .min(1, "عنوان مقاله را وارد کنید.")
    .max(300, "عنوان باید حداکثر ۳۰۰ نویسه باشد."),
  content: z.string().trim().min(1, "متن مقاله را وارد کنید."),
  tags: z
    .array(z.string().trim().min(1).max(50, "هر برچسب باید حداکثر ۵۰ نویسه باشد."))
    .max(20, "حداکثر ۲۰ برچسب مجاز است.")
    .optional(),
  categories: z
    .array(z.string().trim().min(1).max(50, "هر دسته‌بندی باید حداکثر ۵۰ نویسه باشد."))
    .max(10, "حداکثر ۱۰ دسته‌بندی مجاز است.")
    .optional(),
  blogPostStatus: z.enum(BLOG_POST_STATUSES as [BlogPostStatus, ...BlogPostStatus[]]),
});

export type PostFormValues = z.infer<typeof postFormSchema>;

/**
 * Anonymous comment form. Mirrors the backend contract: `authorName` is required
 * and capped at 120 characters, `authorEmail` is optional, `content` is required.
 */
export const commentFormSchema = z.object({
  authorName: z
    .string()
    .trim()
    .min(1, "نام خود را وارد کنید.")
    .max(120, "نام باید حداکثر ۱۲۰ نویسه باشد."),
  authorEmail: z
    .string()
    .trim()
    .max(254, "ایمیل باید حداکثر ۲۵۴ نویسه باشد.")
    .optional()
    .or(z.literal("")),
  content: z
    .string()
    .trim()
    .min(1, "متن دیدگاه را وارد کنید.")
    .max(5000, "متن دیدگاه باید حداکثر ۵۰۰۰ نویسه باشد."),
});

export type CommentFormValues = z.infer<typeof commentFormSchema>;

export type { CommentStatus };