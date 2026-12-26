import Typography from "@mui/material/Typography";

// Dashboard pages are gated client-side by AuthGuard; allow navigation to block.
export const instant = false;

export default function NotificationsPage() {
  return <Typography variant="h5">اعلان‌ها</Typography>;
}
