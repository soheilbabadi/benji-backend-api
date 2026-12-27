import { z } from "zod";
import type { BlogPostStatus, CommentStatus } from "../types/blog.types";

export const BLOG_POST_STATUSES: BlogPostStatus[] = [
  "DRAFT",
  "PENDING_REVIEW",
  "PUBLISHED",
  "ARCHIVED",
];

export const COMMENT_MODERATION_STATUSES = ["APPROVED", "SPAM", "DELETED"] as const;

export const postFormSchema = z.object({
  title: z.string().trim().min(1, "عنوان مقاله را وارد کنید."),
  content: z.string().trim().min(1, "متن مقاله را وارد کنید."),
  tags: z.array(z.string().trim().min(1)).optional(),
  categories: z.array(z.string().trim().min(1)).optional(),
  blogPostStatus: z.enum(BLOG_POST_STATUSES as [BlogPostStatus, ...BlogPostStatus[]]),
});

export type PostFormValues = z.infer<typeof postFormSchema>;

export const commentFormSchema = z.object({
  content: z.string().trim().min(1, "متن دیدگاه را وارد کنید."),
});

export type CommentFormValues = z.infer<typeof commentFormSchema>;

export type CommentModerationStatus = (typeof COMMENT_MODERATION_STATUSES)[number];

export type { CommentStatus };