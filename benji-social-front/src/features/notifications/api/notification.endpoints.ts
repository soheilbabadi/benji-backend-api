export const NOTIFICATION_ENDPOINTS = {
  unread: "/api/v1/notifications",
  all: "/api/v1/notifications/all",
  markRead: (id: string) =>
    `/api/v1/notifications/${encodeURIComponent(id)}/read`,
} as const;
