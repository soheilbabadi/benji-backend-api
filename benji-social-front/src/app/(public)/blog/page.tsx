"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Grid from "@mui/material/Grid";
import Pagination from "@mui/material/Pagination";
import CircularProgress from "@mui/material/CircularProgress";
import Alert from "@mui/material/Alert";
import { ROUTES } from "@/config/navigation";
import PostCard from "@/features/blog/components/PostCard";
import { useBlogPosts } from "@/features/blog/hooks/use-blog-posts";

const PAGE_SIZE = 9;

export default function BlogPage() {
  const [page, setPage] = useState(0);
  const { data, isLoading, isError } = useBlogPosts({ page, size: PAGE_SIZE });

  const posts = data?.content ?? [];
  const totalPages = Math.max(1, data?.totalPages ?? 1);

  return (
    <Box>
      <Box sx={{ mb: 3 }}>
        <Typography variant="h4" component="h1" sx={{ fontWeight: 700, mb: 1 }}>
          وبلاگ بنجی
        </Typography>
        <Typography variant="body1" color="text.secondary">
          مقالات و مطالب آموزشی درباره‌ی مراقبت از حیوانات خانگی.
        </Typography>
      </Box>

      {isLoading ? (
        <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
          <CircularProgress aria-label="در حال بارگذاری مقالات" />
        </Box>
      ) : isError ? (
        <Alert severity="error">خطا در دریافت مقالات. لطفاً دوباره تلاش کنید.</Alert>
      ) : posts.length === 0 ? (
        <Alert severity="info">هنوز مقاله‌ای منتشر نشده است.</Alert>
      ) : (
        <>
          <Grid container spacing={2}>
            {posts.map((post) => (
              <Grid key={post.id} size={{ xs: 12, sm: 6, md: 4 }}>
                <PostCard post={post} href={`${ROUTES.blog}/posts/${post.id}`} />
              </Grid>
            ))}
          </Grid>

          {totalPages > 1 ? (
            <Box sx={{ display: "flex", justifyContent: "center", mt: 4 }}>
              <Pagination
                count={totalPages}
                page={page + 1}
                onChange={(_, value) => setPage(value - 1)}
                color="primary"
              />
            </Box>
          ) : null}
        </>
      )}
    </Box>
  );
}