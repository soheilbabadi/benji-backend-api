/**
 * Blog DTOs mirroring the backend Swagger contract (BlogPostDto,
 * BlogCommentDto, CreateBlogPostDto, UpdateBlogPostDto, CreateBlogCommentDto)
 * and the Spring Data `Page` envelope used by paginated list endpoints.
 */

export type BlogPostStatus = "DRAFT" | "PENDING_REVIEW" | "PUBLISHED" | "ARCHIVED";

export type CommentStatus = "PENDING" | "APPROVED" | "SPAM" | "DELETED";

export interface BlogPostDto {
  id: string;
  title: string;
  slug: string;
  content: string;
  authorId: string;
  authorName: string;
  tags: string[];
  categories: string[];
  attachmentIds: string[];
  blogPostStatus: BlogPostStatus;
  views: number;
  createdAt: string;
  updatedAt: string;
}

export interface BlogCommentDto {
  id: string;
  blogPostId: string;
  authorId: string;
  authorName: string;
  content: string;
  parentId: string | null;
  rootCommentId: string | null;
  topLevel: boolean;
  depth: number;
  repliesCount: number;
  status: CommentStatus;
  edited: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreateBlogPostDto {
  title: string;
  content: string;
  tags: string[];
  categories: string[];
  attachmentIds: string[];
  blogPostStatus: BlogPostStatus;
  /** Optional display-name snapshot; falls back to masked mobile when absent. */
  authorName?: string;
}

export interface UpdateBlogPostDto {
  title: string;
  content: string;
  tags: string[];
  categories: string[];
  attachmentIds: string[];
  blogPostStatus: BlogPostStatus;
}

export interface CreateBlogCommentDto {
  blogPostId: string;
  content: string;
  /** Immediate parent comment id; null for top-level comments. */
  parentId?: string | null;
  /** Client-generated id for idempotent submission. */
  clientRequestId?: string;
}

export interface Page<T> {
  content: T[];
  empty: boolean;
  first: boolean;
  last: boolean;
  number: number;
  numberOfElements: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ListPostsParams {
  status?: BlogPostStatus;
  page?: number;
  size?: number;
}

export interface ListCommentsParams {
  page?: number;
  size?: number;
}

export type ModerateStatus = Extract<CommentStatus, "APPROVED" | "SPAM" | "DELETED">;