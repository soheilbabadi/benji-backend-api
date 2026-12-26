"use client";

import { useQuery } from "@tanstack/react-query";
import { notificationService } from "../api/notification.service";
import type { NotificationDto } from "../types/notification.types";

export const notificationQueryKeys = {
  all: ["notifications"] as const,
  unread: () => [...notificationQueryKeys.all, "unread"] as const,
};

export function useUnreadNotifications(enabled: boolean) {
  return useQuery<NotificationDto[]>({
    queryKey: notificationQueryKeys.unread(),
    queryFn: () => notificationService.getUnread(),
    enabled,
    staleTime: 60 * 1000,
  });
}
