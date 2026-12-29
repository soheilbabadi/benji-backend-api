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
  /** Short SEO/social preview text; null until content is set. */
  excerpt: string | null;
  /** Cover/hero image URL; null when unset. */
  coverImageUrl: string | null;
  content: string;
  authorId: string;
  authorName: string;
  tags: string[];
  categories: string[];
  attachmentIds: string[];
  blogPostStatus: BlogPostStatus;
  views: number;
  /** Cached count of approved comments; null on legacy posts. */
  commentsCount: number | null;
  /** Cached count of likes/reactions; null on legacy posts. */
  likesCount: number | null;
  /** True when pinned/featured in feeds; null on legacy posts. */
  featured: boolean | null;
  /** True once the post has been published; null on legacy posts. */
  published: boolean | null;
  /** When the post actually went live; null while unpublished. */
  publishedAt: string | null;
  /** Optional future scheduling date; null when unscheduled. */
  scheduledFor: string | null;
  /** Estimated read time in minutes; 0 when content is empty. */
  readingTimeMinutes: number | null;
  createdAt: string;
  updatedAt: string;
}

export interface BlogCommentDto {
  id: string;
  blogPostId: string;
  /** Author user id; null for legacy anonymous comments. */
  authorId: string | null;
  authorName: string;
  /** Author email snapshot; rarely populated, may be null. */
  authorEmail: string | null;
  /** Author avatar URL snapshot; may be null. */
  authorAvatarUrl: string | null;
  content: string;
  parentId: string | null;
  rootCommentId: string | null;
  /** True when this comment starts a thread; null on legacy comments. */
  topLevel: boolean | null;
  /** Nesting depth (0 = top level); null on legacy comments. */
  depth: number | null;
  /** Number of direct replies; null on legacy comments. */
  repliesCount: number | null;
  status: CommentStatus;
  /** Reason recorded by a moderator; null when not moderated. */
  moderationNote: string | null;
  /** Id of the moderator who last changed status; null when unmoderated. */
  moderatedBy: string | null;
  /** When the comment was last moderated; null when unmoderated. */
  moderatedAt: string | null;
  /** True when edited after posting; null on legacy comments. */
  edited: boolean | null;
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

/**
 * Partial update payload: every field is optional and only the fields present
 * in the payload are applied by the backend (null values are ignored).
 */
export interface UpdateBlogPostDto {
  title?: string;
  content?: string;
  tags?: string[];
  categories?: string[];
  attachmentIds?: string[];
  blogPostStatus?: BlogPostStatus;
}

export interface CreateBlogCommentDto {
  blogPostId: string;
  content: string;
  /** Immediate parent comment id; null for top-level comments. */
  parentId?: string | null;
  /**
   * Display name for an anonymous submission. Required when the visitor is not
   * authenticated; ignored by the backend for authenticated authors.
   */
  authorName?: string;
  /** Optional contact address for an anonymous submission. */
  authorEmail?: string;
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
  /**
   * Status filter, honored for administrators only. Omitted for everyone else,
   * who always receives approved comments.
   */
  status?: CommentStatus;
}

export type ModerateStatus = Extract<CommentStatus, "APPROVED" | "SPAM" | "DELETED">;