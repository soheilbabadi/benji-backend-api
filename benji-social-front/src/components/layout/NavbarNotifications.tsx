"use client";

import Badge from "@mui/material/Badge";
import IconButton from "@mui/material/IconButton";
import NotificationsOutlinedIcon from "@mui/icons-material/NotificationsOutlined";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import { useUnreadNotifications } from "@/features/notifications/hooks/use-notifications";

export default function NavbarNotifications() {
  const { data } = useUnreadNotifications(true);
  const unreadCount = data?.length ?? 0;

  return (
    <IconButton
      component={AppLink}
      href={ROUTES.notifications}
      aria-label={
        unreadCount > 0
          ? `اعلان‌ها (${unreadCount} خوانده‌نشده)`
          : "اعلان‌ها"
      }
      color="inherit"
    >
      <Badge badgeContent={unreadCount} color="error" max={99}>
        <NotificationsOutlinedIcon />
      </Badge>
    </IconButton>
  );
}
