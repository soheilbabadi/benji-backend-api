import Typography from "@mui/material/Typography";

// Dashboard pages are gated client-side by AuthGuard; allow navigation to block.
export const instant = false;

export default function PetsPage() {
  return <Typography variant="h5">حیوانات من</Typography>;
}
