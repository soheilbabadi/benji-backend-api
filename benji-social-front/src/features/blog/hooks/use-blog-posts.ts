"use client";

import {
  keepPreviousData,
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";
import { blogService } from "../api/blog.service";
import type {
  BlogPostDto,
  CreateBlogPostDto,
  ListPostsParams,
  UpdateBlogPostDto,
} from "../types/blog.types";

export const blogPostQueryKeys = {
  all: ["blog", "posts"] as const,
  list: (params: ListPostsParams) => [...blogPostQueryKeys.all, "list", params] as const,
  detail: (id: string) => [...blogPostQueryKeys.all, "detail", id] as const,
  byAuthor: (authorId: string) => [...blogPostQueryKeys.all, "author", authorId] as const,
};

export function useBlogPosts(params: ListPostsParams) {
  return useQuery({
    queryKey: blogPostQueryKeys.list(params),
    queryFn: () => blogService.listPosts(params),
    placeholderData: keepPreviousData,
  });
}

export function useBlogPost(id: string) {
  return useQuery({
    queryKey: blogPostQueryKeys.detail(id),
    queryFn: () => blogService.getPostById(id),
    enabled: !!id,
  });
}

export function useBlogPostsByAuthor(authorId: string) {
  return useQuery({
    queryKey: blogPostQueryKeys.byAuthor(authorId),
    queryFn: () => blogService.listPostsByAuthor(authorId),
    enabled: !!authorId,
  });
}

export function useCreateBlogPost() {
  const queryClient = useQueryClient();
  return useMutation<BlogPostDto, unknown, CreateBlogPostDto>({
    mutationFn: (dto) => blogService.createPost(dto),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: blogPostQueryKeys.all });
    },
  });
}

export function useUpdateBlogPost(id: string) {
  const queryClient = useQueryClient();
  return useMutation<BlogPostDto, unknown, UpdateBlogPostDto>({
    mutationFn: (dto) => blogService.updatePost(id, dto),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: blogPostQueryKeys.all });
      queryClient.invalidateQueries({ queryKey: blogPostQueryKeys.detail(id) });
    },
  });
}

export function useDeleteBlogPost() {
  const queryClient = useQueryClient();
  return useMutation<void, unknown, string>({
    mutationFn: (id) => blogService.deletePost(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: blogPostQueryKeys.all });
    },
  });
}