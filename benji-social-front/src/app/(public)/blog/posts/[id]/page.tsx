import { Suspense } from "react";
import Box from "@mui/material/Box";
import CircularProgress from "@mui/material/CircularProgress";
import PostDetailClient from "./PostDetailClient";

export const instant = false;

export default async function BlogPostDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return (
    <Suspense
      fallback={
        <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
          <CircularProgress aria-label="در حال بارگذاری" />
        </Box>
      }
    >
      <PostDetailClient id={id} />
    </Suspense>
  );
}