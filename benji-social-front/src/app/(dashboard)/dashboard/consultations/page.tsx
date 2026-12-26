import Typography from "@mui/material/Typography";

// Dashboard pages are gated client-side by AuthGuard; allow navigation to block.
export const instant = false;

export default function ConsultationsPage() {
  return <Typography variant="h5">مشاوره‌ها</Typography>;
}
