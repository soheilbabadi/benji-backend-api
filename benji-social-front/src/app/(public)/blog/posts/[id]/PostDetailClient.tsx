"use client";

import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Chip from "@mui/material/Chip";
import Divider from "@mui/material/Divider";
import CircularProgress from "@mui/material/CircularProgress";
import Alert from "@mui/material/Alert";
import { useToast } from "@/lib/toast-provider";
import AppLink from "@/components/Link";
import Button from "@mui/material/Button";
import { ROUTES } from "@/config/navigation";
import CommentsSection from "@/features/blog/components/CommentsSection";
import { useBlogPost } from "@/features/blog/hooks/use-blog-posts";
import {
  useCreateBlogComment,
  useInfiniteBlogCommentsByPost,
} from "@/features/blog/hooks/use-blog-comments";
import { formatDateTime, POST_STATUS_LABELS } from "@/features/blog/lib/format";
import { getApiErrorMessage } from "@/features/blog/lib/blog-errors";

export default function PostDetailClient({ id }: { id: string }) {
  const { showToast } = useToast();

  const { data: post, isLoading, isError } = useBlogPost(id);
  const {
    data: commentsPage,
    isLoading: commentsLoading,
    isError: commentsError,
    fetchNextPage,
    hasNextPage,
    isFetchingNextPage,
  } = useInfiniteBlogCommentsByPost(id, 10);
  const createComment = useCreateBlogComment({
    onError: (error) => showToast(getApiErrorMessage(error), "error"),
    onSuccess: () => showToast("دیدگاه شما ثبت شد و پس از بررسی نمایش داده می‌شود.", "success"),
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

  const comments = commentsPage?.pages.flatMap((page) => page.content) ?? [];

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
          نویسنده:{" "}
          {post.authorId ? (
            <Button
              component={AppLink}
              href={ROUTES.blogAuthor(post.authorId)}
              size="small"
              sx={{ color: "inherit", textDecoration: "underline", p: 0, minWidth: 0 }}
            >
              {post.authorName || "—"}
            </Button>
          ) : (
            post.authorName || "—"
          )}
        </Typography>
        <Typography variant="caption" color="text.secondary">
          {formatDateTime(post.createdAt)}
        </Typography>
        {post.readingTimeMinutes ? (
          <Typography variant="caption" color="text.secondary">
            {post.readingTimeMinutes} دقیقه مطالعه
          </Typography>
        ) : null}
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
        comments={comments}
        isLoading={commentsLoading}
        isError={commentsError}
        isSubmitting={createComment.isPending}
        hasMoreComments={Boolean(hasNextPage)}
        isLoadingMoreComments={isFetchingNextPage}
        onLoadMoreComments={() => fetchNextPage()}
        onCreateComment={(values, clientRequestId) =>
          createComment.mutate({
            blogPostId: post.id,
            content: values.content,
            authorName: values.authorName,
            authorEmail: values.authorEmail || undefined,
            clientRequestId,
          })
        }
        onReplyComment={(parentId, values, clientRequestId) =>
          createComment.mutate({
            blogPostId: post.id,
            content: values.content,
            parentId,
            authorName: values.authorName,
            authorEmail: values.authorEmail || undefined,
            clientRequestId,
          })
        }
      />
    </Box>
  );
}