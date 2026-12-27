"use client";

import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { blogService } from "../api/blog.service";
import type {
  BlogCommentDto,
  CreateBlogCommentDto,
  ListCommentsParams,
  ModerateStatus,
} from "../types/blog.types";

export const blogCommentQueryKeys = {
  all: ["blog", "comments"] as const,
  byPost: (blogPostId: string, params?: ListCommentsParams) =>
    [...blogCommentQueryKeys.all, "byPost", blogPostId, params] as const,
  allByPost: (blogPostId: string) =>
    [...blogCommentQueryKeys.all, "allByPost", blogPostId] as const,
  thread: (rootCommentId: string) =>
    [...blogCommentQueryKeys.all, "thread", rootCommentId] as const,
  detail: (id: string) => [...blogCommentQueryKeys.all, "detail", id] as const,
};

export function useBlogCommentsByPost(blogPostId: string, params: ListCommentsParams) {
  return useQuery({
    queryKey: blogCommentQueryKeys.byPost(blogPostId, params),
    queryFn: () => blogService.listCommentsByPost(blogPostId, params),
    enabled: !!blogPostId,
  });
}

export function useAllBlogCommentsByPost(blogPostId: string) {
  return useQuery({
    queryKey: blogCommentQueryKeys.allByPost(blogPostId),
    queryFn: () => blogService.listAllCommentsByPost(blogPostId),
    enabled: !!blogPostId,
  });
}

export function useBlogCommentThread(rootCommentId: string) {
  return useQuery({
    queryKey: blogCommentQueryKeys.thread(rootCommentId),
    queryFn: () => blogService.getCommentThread(rootCommentId),
    enabled: !!rootCommentId,
  });
}

export function useBlogComment(id: string) {
  return useQuery({
    queryKey: blogCommentQueryKeys.detail(id),
    queryFn: () => blogService.getCommentById(id),
    enabled: !!id,
  });
}

export function useCreateBlogComment(
  options?: { onSuccess?: (data: BlogCommentDto, variables: CreateBlogCommentDto) => void; onError?: (error: unknown) => void },
) {
  const queryClient = useQueryClient();
  return useMutation<BlogCommentDto, unknown, CreateBlogCommentDto>({
    mutationFn: (dto) => blogService.createComment(dto),
    onSuccess: (data, variables) => {
      queryClient.invalidateQueries({
        queryKey: blogCommentQueryKeys.byPost(variables.blogPostId),
      });
      queryClient.invalidateQueries({
        queryKey: blogCommentQueryKeys.allByPost(variables.blogPostId),
      });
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

export function useDeleteBlogComment() {
  const queryClient = useQueryClient();
  return useMutation<void, unknown, string>({
    mutationFn: (id) => blogService.deleteComment(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: blogCommentQueryKeys.all });
    },
  });
}