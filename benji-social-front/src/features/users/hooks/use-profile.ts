"use client";

import { useQuery } from "@tanstack/react-query";
import { userService } from "../api/user.service";
import type { UserProfileDto } from "../types/user.types";

export const userQueryKeys = {
  all: ["users"] as const,
  me: () => [...userQueryKeys.all, "me"] as const,
};

export function useProfile(options?: { enabled?: boolean }) {
  return useQuery<UserProfileDto>({
    queryKey: userQueryKeys.me(),
    queryFn: () => userService.getMe(),
    enabled: options?.enabled ?? true,
    staleTime: 5 * 60 * 1000,
  });
}
