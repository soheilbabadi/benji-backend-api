export type NotificationType = "REMINDER_DUE";

export interface NotificationDto {
  id: string;
  type: NotificationType;
  title: string;
  body: string;
  referenceType?: string;
  referenceId?: string;
  isRead: boolean;
  createdAt: string;
}
