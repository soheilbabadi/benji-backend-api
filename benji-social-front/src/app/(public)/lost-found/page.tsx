import { Suspense } from "react";
import Box from "@mui/material/Box";
import CircularProgress from "@mui/material/CircularProgress";
import LostFoundPage from "@/features/lost-found/pages/LostFoundPage";

// Advertisements are fetched client-side (TanStack Query), so allow navigation to block.
export const instant = false;

export default function Page() {
  return (
    <Suspense
      fallback={
        <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
          <CircularProgress aria-label="در حال بارگذاری آگهی‌ها" />
        </Box>
      }
    >
      <LostFoundPage />
    </Suspense>
  );
}

