"use client";

import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Grid from "@mui/material/Grid";
import CircularProgress from "@mui/material/CircularProgress";
import Alert from "@mui/material/Alert";
import { ROUTES } from "@/config/navigation";
import PostCard from "@/features/blog/components/PostCard";
import { useBlogPostsByAuthor } from "@/features/blog/hooks/use-blog-posts";

interface AuthorPostsClientProps {
  authorId: string;
}

export default function AuthorPostsClient({ authorId }: AuthorPostsClientProps) {
  const { data: posts, isLoading, isError } = useBlogPostsByAuthor(authorId);

  return (
    <Box>
      <Box sx={{ mb: 3 }}>
        <Typography variant="h4" component="h1" sx={{ fontWeight: 700, mb: 1 }}>
          مقالات نویسنده
        </Typography>
        <Typography variant="body1" color="text.secondary">
          مقالات منتشرشده‌ی این نویسنده.
        </Typography>
      </Box>

      {isLoading ? (
        <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
          <CircularProgress aria-label="در حال بارگذاری مقالات" />
        </Box>
      ) : isError ? (
        <Alert severity="error">خطا در دریافت مقالات نویسنده.</Alert>
      ) : (posts ?? []).length === 0 ? (
        <Alert severity="info">این نویسنده هنوز مقاله‌ای منتشر نکرده است.</Alert>
      ) : (
        <Grid container spacing={2}>
          {(posts ?? []).map((post) => (
            <Grid key={post.id} size={{ xs: 12, sm: 6, md: 4 }}>
              <PostCard post={post} href={`${ROUTES.blog}/posts/${post.id}`} />
            </Grid>
          ))}
        </Grid>
      )}
    </Box>
  );
}