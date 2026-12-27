"use client";

import { useMemo } from "react";
import { useQueries } from "@tanstack/react-query";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import List from "@mui/material/List";
import ListItem from "@mui/material/ListItem";
import ListItemText from "@mui/material/ListItemText";
import IconButton from "@mui/material/IconButton";
import Chip from "@mui/material/Chip";
import Alert from "@mui/material/Alert";
import CircularProgress from "@mui/material/CircularProgress";
import CheckIcon from "@mui/icons-material/Check";
import ReportIcon from "@mui/icons-material/Report";
import DeleteOutlinedIcon from "@mui/icons-material/DeleteOutlined";
import { useToast } from "@/lib/toast-provider";
import { useBlogPosts } from "@/features/blog/hooks/use-blog-posts";
import {
  blogCommentQueryKeys,
  useDeleteBlogComment,
  useModerateBlogComment,
} from "@/features/blog/hooks/use-blog-comments";
import { blogService } from "@/features/blog/api/blog.service";
import type { BlogCommentDto } from "@/features/blog/types/blog.types";
import { COMMENT_STATUS_LABELS, formatDateTime } from "@/features/blog/lib/format";
import { getApiErrorMessage } from "@/features/blog/lib/blog-errors";

export default function BlogAdminModerationPage() {
  const { showToast } = useToast();
  const { data: postsData, isLoading: postsLoading, isError: postsError } = useBlogPosts({
    page: 0,
    size: 100,
  });

  const posts = useMemo(() => postsData?.content ?? [], [postsData]);

  const commentQueries = useQueries({
    queries: posts.map((post) => ({
      queryKey: blogCommentQueryKeys.allByPost(post.id),
      queryFn: () => blogService.listAllCommentsByPost(post.id),
    })),
  });

  const pendingComments = useMemo(() => {
    const pending: Array<{ comment: BlogCommentDto; postTitle: string }> = [];
    commentQueries.forEach((query, index) => {
      const post = posts[index];
      for (const comment of query.data ?? []) {
        if (comment.status === "PENDING") {
          pending.push({ comment, postTitle: post?.title ?? "—" });
        }
      }
    });
    return pending;
  }, [commentQueries, posts]);

  const deleteComment = useDeleteBlogComment();
  const moderateComment = useModerateBlogComment();

  const isLoadingAny = commentQueries.some((q) => q.isLoading);

  const handleModerate = (id: string, status: "APPROVED" | "SPAM" | "DELETED") => {
    moderateComment.mutate(
      { id, status },
      {
        onSuccess: () => showToast("وضعیت به‌روزرسانی شد.", "success"),
        onError: (error) => showToast(getApiErrorMessage(error), "error"),
      },
    );
  };

  const handleDelete = (id: string) => {
    deleteComment.mutate(id, {
      onSuccess: () => showToast("دیدگاه حذف شد.", "success"),
      onError: (error) => showToast(getApiErrorMessage(error), "error"),
    });
  };

  if (postsLoading) {
    return (
      <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
        <CircularProgress aria-label="در حال بارگذاری" />
      </Box>
    );
  }

  if (postsError) {
    return <Alert severity="error">خطا در دریافت مقالات.</Alert>;
  }

  if (isLoadingAny) {
    return (
      <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
        <CircularProgress aria-label="در حال بارگذاری دیدگاه‌های در انتظار" />
      </Box>
    );
  }

  return (
    <Box>
      <Typography variant="h5" sx={{ fontWeight: 700, mb: 1 }}>
        مدیریت محتوا
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
        دیدگاه‌های در انتظار بررسی، تایید یا به‌عنوان هرزنامه علامت‌گذاری کنید.
      </Typography>

      {pendingComments.length === 0 ? (
        <Alert severity="info">دیدگاه در انتظار بررسی وجود ندارد.</Alert>
      ) : (
        <List sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2 }}>
          {pendingComments.map(({ comment, postTitle }) => (
            <ListItem
              key={comment.id}
              alignItems="flex-start"
              secondaryAction={
                <Box sx={{ display: "flex", gap: 0.5 }}>
                  <IconButton
                    aria-label="تایید"
                    color="success"
                    size="small"
                    onClick={() => handleModerate(comment.id, "APPROVED")}
                  >
                    <CheckIcon />
                  </IconButton>
                  <IconButton
                    aria-label="هرزنامه"
                    color="warning"
                    size="small"
                    onClick={() => handleModerate(comment.id, "SPAM")}
                  >
                    <ReportIcon />
                  </IconButton>
                  <IconButton
                    aria-label="حذف"
                    color="error"
                    size="small"
                    onClick={() => handleDelete(comment.id)}
                  >
                    <DeleteOutlinedIcon />
                  </IconButton>
                </Box>
              }
            >
              <ListItemText
                primary={
                  <Box sx={{ display: "flex", alignItems: "center", gap: 1, flexWrap: "wrap" }}>
                    <Typography variant="subtitle2">
                      {comment.authorName || "کاربر"}
                    </Typography>
                    <Chip
                      label={COMMENT_STATUS_LABELS[comment.status]}
                      size="small"
                      variant="outlined"
                    />
                    <Typography variant="caption" color="text.secondary">
                      {formatDateTime(comment.createdAt)}
                    </Typography>
                  </Box>
                }
                secondary={
                  <>
                    <Box component="span" sx={{ display: "block", color: "text.secondary" }}>
                      مقاله: {postTitle}
                    </Box>
                    <Box component="span" sx={{ display: "block", whiteSpace: "pre-wrap" }}>
                      {comment.content}
                    </Box>
                  </>
                }
              />
            </ListItem>
          ))}
        </List>
      )}
    </Box>
  );
}