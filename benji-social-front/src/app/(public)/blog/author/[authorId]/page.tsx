import { Suspense } from "react";
import Box from "@mui/material/Box";
import CircularProgress from "@mui/material/CircularProgress";
import AuthorPostsClient from "./AuthorPostsClient";

export const instant = false;

export default async function AuthorPostsPage({
  params,
}: {
  params: Promise<{ authorId: string }>;
}) {
  const { authorId } = await params;
  return (
    <Suspense
      fallback={
        <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
          <CircularProgress aria-label="در حال بارگذاری" />
        </Box>
      }
    >
      <AuthorPostsClient authorId={authorId} />
    </Suspense>
  );
}