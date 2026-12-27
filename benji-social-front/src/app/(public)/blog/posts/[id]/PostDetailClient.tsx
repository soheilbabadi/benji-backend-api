"use client";

import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Chip from "@mui/material/Chip";
import Divider from "@mui/material/Divider";
import CircularProgress from "@mui/material/CircularProgress";
import Alert from "@mui/material/Alert";
import { useToast } from "@/lib/toast-provider";
import CommentsSection from "@/features/blog/components/CommentsSection";
import { useAuth } from "@/features/auth/hooks/use-auth";
import { useBlogPost } from "@/features/blog/hooks/use-blog-posts";
import {
  useAllBlogCommentsByPost,
  useCreateBlogComment,
} from "@/features/blog/hooks/use-blog-comments";
import { formatDateTime, POST_STATUS_LABELS } from "@/features/blog/lib/format";
import { getApiErrorMessage } from "@/features/blog/lib/blog-errors";

export default function PostDetailClient({ id }: { id: string }) {
  const { status } = useAuth();
  const isAuthenticated = status === "authenticated";
  const { showToast } = useToast();

  const { data: post, isLoading, isError } = useBlogPost(id);
  const {
    data: comments,
    isLoading: commentsLoading,
    isError: commentsError,
  } = useAllBlogCommentsByPost(id);
  const createComment = useCreateBlogComment({
    onError: (error) => showToast(getApiErrorMessage(error), "error"),
    onSuccess: () => showToast("دیدگاه شما ثبت شد.", "success"),
  });

  if (isLoading) {
    return (
      <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
        <CircularProgress aria-label="در حال بارگذاری مقاله" />
      </Box>
    );
  }

  if (isError || !post) {
    return <Alert severity="error">مقاله موردنظر یافت نشد یا در دسترس نیست.</Alert>;
  }

  return (
    <Box>
      <Typography variant="h4" component="h1" sx={{ fontWeight: 700, mb: 1 }}>
        {post.title}
      </Typography>

      <Box sx={{ display: "flex", alignItems: "center", gap: 1.5, flexWrap: "wrap", mb: 2 }}>
        <Chip
          label={POST_STATUS_LABELS[post.blogPostStatus]}
          size="small"
          variant="outlined"
          color={post.blogPostStatus === "PUBLISHED" ? "success" : "default"}
        />
        <Typography variant="caption" color="text.secondary">
          نویسنده: {post.authorName || "—"}
        </Typography>
        <Typography variant="caption" color="text.secondary">
          {formatDateTime(post.createdAt)}
        </Typography>
      </Box>

      {post.tags.length > 0 ? (
        <Box sx={{ display: "flex", gap: 1, flexWrap: "wrap", mb: 2 }}>
          {post.tags.map((tag) => (
            <Chip key={tag} label={tag} size="small" variant="outlined" />
          ))}
        </Box>
      ) : null}

      <Typography
        variant="body1"
        component="article"
        color="text.primary"
        sx={{ whiteSpace: "pre-wrap", lineHeight: 1.9, mb: 2 }}
      >
        {post.content}
      </Typography>

      <Divider sx={{ my: 3 }} />

      <CommentsSection
        isAuthenticated={isAuthenticated}
        comments={comments ?? []}
        isLoading={commentsLoading}
        isError={commentsError}
        isSubmitting={createComment.isPending}
        onCreateComment={(content) =>
          createComment.mutate({ blogPostId: post.id, content })
        }
        onReplyComment={(parentId, content) =>
          createComment.mutate({ blogPostId: post.id, content, parentId })
        }
      />
    </Box>
  );
}