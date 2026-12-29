import apiClient from "@/lib/axios";
import type {
  BlogCommentDto,
  BlogPostDto,
  CommentStatus,
  CreateBlogCommentDto,
  CreateBlogPostDto,
  ListCommentsParams,
  ListPostsParams,
  ModerateStatus,
  Page,
  UpdateBlogPostDto,
} from "../types/blog.types";
import { BLOG_ENDPOINTS } from "./blog.endpoints";

export const blogService = {
  listPosts: async (params: ListPostsParams): Promise<Page<BlogPostDto>> => {
    const response = await apiClient.get<Page<BlogPostDto>>(BLOG_ENDPOINTS.listPosts, {
      params,
    });
    return response.data;
  },

  getPostById: async (id: string): Promise<BlogPostDto> => {
    const response = await apiClient.get<BlogPostDto>(BLOG_ENDPOINTS.getPostById(id));
    return response.data;
  },

  getPostBySlug: async (slug: string): Promise<BlogPostDto> => {
    const response = await apiClient.get<BlogPostDto>(BLOG_ENDPOINTS.getPostBySlug(slug));
    return response.data;
  },

  listPostsByAuthor: async (authorId: string): Promise<BlogPostDto[]> => {
    const response = await apiClient.get<BlogPostDto[]>(BLOG_ENDPOINTS.listPostsByAuthor(authorId));
    return response.data;
  },

  createPost: async (dto: CreateBlogPostDto): Promise<BlogPostDto> => {
    const response = await apiClient.post<BlogPostDto>(BLOG_ENDPOINTS.createPost, dto);
    return response.data;
  },

  updatePost: async (id: string, dto: UpdateBlogPostDto): Promise<BlogPostDto> => {
    const response = await apiClient.put<BlogPostDto>(BLOG_ENDPOINTS.updatePost(id), dto);
    return response.data;
  },

  deletePost: async (id: string): Promise<void> => {
    await apiClient.delete<void>(BLOG_ENDPOINTS.deletePost(id));
  },

  listCommentsByPost: async (
    blogPostId: string,
    params: ListCommentsParams,
  ): Promise<Page<BlogCommentDto>> => {
    const response = await apiClient.get<Page<BlogCommentDto>>(
      BLOG_ENDPOINTS.listCommentsByPost(blogPostId),
      { params },
    );
    return response.data;
  },

  /**
   * Full comment list for a post. Administrators receive every status; `status`
   * narrows that view. Other callers always receive approved comments.
   */
  listAllCommentsByPost: async (
    blogPostId: string,
    status?: CommentStatus,
  ): Promise<BlogCommentDto[]> => {
    const response = await apiClient.get<BlogCommentDto[]>(
      BLOG_ENDPOINTS.listAllCommentsByPost(blogPostId),
      { params: { status: status || undefined } },
    );
    return response.data;
  },

  getCommentThread: async (rootCommentId: string): Promise<BlogCommentDto[]> => {
    const response = await apiClient.get<BlogCommentDto[]>(
      BLOG_ENDPOINTS.getCommentThread(rootCommentId),
    );
    return response.data;
  },

  getCommentById: async (id: string): Promise<BlogCommentDto> => {
    const response = await apiClient.get<BlogCommentDto>(BLOG_ENDPOINTS.getCommentById(id));
    return response.data;
  },

  createComment: async (dto: CreateBlogCommentDto): Promise<BlogCommentDto> => {
    const response = await apiClient.post<BlogCommentDto>(BLOG_ENDPOINTS.createComment, dto);
    return response.data;
  },

  moderateComment: async (id: string, status: ModerateStatus, note?: string): Promise<void> => {
    await apiClient.patch<void>(BLOG_ENDPOINTS.moderateComment(id), null, {
      params: { status, note: note || undefined },
    });
  },

  deleteComment: async (id: string): Promise<void> => {
    await apiClient.delete<void>(BLOG_ENDPOINTS.deleteComment(id));
  },
};