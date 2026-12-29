"use client";

import { useInfiniteQuery, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { blogService } from "../api/blog.service";
import type {
  BlogCommentDto,
  CommentStatus,
  CreateBlogCommentDto,
  ModerateStatus,
  Page,
} from "../types/blog.types";

export const blogCommentQueryKeys = {
  all: ["blog", "comments"] as const,
  infiniteByPost: (blogPostId: string, size: number) =>
    [...blogCommentQueryKeys.all, "infiniteByPost", blogPostId, size] as const,
  allByPost: (blogPostId: string) =>
    [...blogCommentQueryKeys.all, "allByPost", blogPostId] as const,
};

/**
 * Incremental ("load more") paginated comments for a post. The backend returns
 * a Spring `Page` sorted newest-first; `getNextPageParam` advances while more
 * pages exist.
 */
export function useInfiniteBlogCommentsByPost(blogPostId: string, size = 10) {
  return useInfiniteQuery({
    queryKey: blogCommentQueryKeys.infiniteByPost(blogPostId, size),
    queryFn: ({ pageParam }) =>
      blogService.listCommentsByPost(blogPostId, { page: pageParam, size }),
    initialPageParam: 0,
    getNextPageParam: (lastPage: Page<BlogCommentDto>) =>
      lastPage.last ? undefined : lastPage.number + 1,
    enabled: !!blogPostId,
  });
}

/**
 * Comment list for a post. The backend returns every status to an administrator
 * and approved-only to anyone else; `status` narrows the administrator's view.
 */
export function useAllBlogCommentsByPost(blogPostId: string, status?: CommentStatus) {
  return useQuery({
    queryKey: [...blogCommentQueryKeys.allByPost(blogPostId), status ?? "all"],
    queryFn: () => blogService.listAllCommentsByPost(blogPostId, status),
    enabled: !!blogPostId,
  });
}

export function useCreateBlogComment(
  options?: { onSuccess?: (data: BlogCommentDto, variables: CreateBlogCommentDto) => void; onError?: (error: unknown) => void },
) {
  const queryClient = useQueryClient();
  return useMutation<BlogCommentDto, unknown, CreateBlogCommentDto>({
    mutationFn: (dto) => blogService.createComment(dto),
    onSuccess: (data, variables) => {
      // Refresh every comment query (paginated, infinite, all, thread) so a
      // newly created comment appears everywhere it is displayed.
      queryClient.invalidateQueries({ queryKey: blogCommentQueryKeys.all });
      options?.onSuccess?.(data, variables);
    },
    onError: (error) => {
      options?.onError?.(error);
    },
  });
}

export function useModerateBlogComment() {
  const queryClient = useQueryClient();
  return useMutation<void, unknown, { id: string; status: ModerateStatus; note?: string }>({
    mutationFn: ({ id, status, note }) => blogService.moderateComment(id, status, note),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: blogCommentQueryKeys.all });
    },
  });
}

export function useDeleteBlogComment(
  options?: { onSuccess?: () => void; onError?: (error: unknown) => void },
) {
  const queryClient = useQueryClient();
  return useMutation<void, unknown, string>({
    mutationFn: (id) => blogService.deleteComment(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: blogCommentQueryKeys.all });
      options?.onSuccess?.();
    },
    onError: (error) => {
      options?.onError?.(error);
    },
  });
}