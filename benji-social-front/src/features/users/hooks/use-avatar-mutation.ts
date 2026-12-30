"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { userService } from "../api/user.service";
import type { UserAvatarDto, UserProfileDto } from "../types/user.types";
import { userQueryKeys } from "./use-profile";

/**
 * Uploads/replaces the signed-in user's avatar.
 *
 * The backend persists the new object key on the user row inside the upload
 * transaction, so no follow-up PATCH is needed. On success the cached profile
 * is updated immediately with the returned presigned URL, then invalidated so a
 * fresh profile read (and fresh URL) is fetched in the background.
 */
export function useUploadAvatar() {
  const queryClient = useQueryClient();

  return useMutation<UserAvatarDto, unknown, File>({
    mutationFn: (file) => userService.uploadMyAvatar(file),
    onSuccess: (avatar) => {
      queryClient.setQueryData<UserProfileDto>(
        userQueryKeys.me(),
        (previous) =>
          previous ? { ...previous, avatarUrl: avatar.url ?? undefined } : previous,
      );
      queryClient.invalidateQueries({ queryKey: userQueryKeys.me() });
    },
  });
}
