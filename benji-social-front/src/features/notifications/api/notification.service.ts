import apiClient from "@/lib/axios";
import type { PageDto, PageRequest } from "@/types/api.types";
import type { NotificationDto } from "../types/notification.types";
import { NOTIFICATION_ENDPOINTS } from "./notification.endpoints";

export const notificationService = {
  getUnread: async (): Promise<NotificationDto[]> => {
    const response = await apiClient.get<NotificationDto[]>(
      NOTIFICATION_ENDPOINTS.unread,
    );
    return response.data;
  },

  getAll: async (params?: PageRequest): Promise<PageDto<NotificationDto>> => {
    const response = await apiClient.get<PageDto<NotificationDto>>(
      NOTIFICATION_ENDPOINTS.all,
      { params },
    );
    return response.data;
  },

  markRead: async (id: string): Promise<NotificationDto> => {
    const response = await apiClient.patch<NotificationDto>(
      NOTIFICATION_ENDPOINTS.markRead(id),
    );
    return response.data;
  },
};
