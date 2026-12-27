"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import TextField from "@mui/material/TextField";
import MenuItem from "@mui/material/MenuItem";
import List from "@mui/material/List";
import ListItem from "@mui/material/ListItem";
import ListItemText from "@mui/material/ListItemText";
import IconButton from "@mui/material/IconButton";
import Chip from "@mui/material/Chip";
import Alert from "@mui/material/Alert";
import CircularProgress from "@mui/material/CircularProgress";
import Divider from "@mui/material/Divider";
import CheckIcon from "@mui/icons-material/Check";
import ReportIcon from "@mui/icons-material/Report";
import DeleteOutlinedIcon from "@mui/icons-material/DeleteOutlined";
import { useToast } from "@/lib/toast-provider";
import { useBlogPosts } from "@/features/blog/hooks/use-blog-posts";
import {
  useAllBlogCommentsByPost,
  useDeleteBlogComment,
  useModerateBlogComment,
} from "@/features/blog/hooks/use-blog-comments";
import { COMMENT_STATUS_LABELS, formatDateTime } from "@/features/blog/lib/format";
import { getApiErrorMessage } from "@/features/blog/lib/blog-errors";

export default function BlogAdminCommentsPage() {
  const { showToast } = useToast();
  const [postId, setPostId] = useState<string>("");

  const { data: postsData } = useBlogPosts({ page: 0, size: 100 });
  const {
    data: comments,
    isLoading: commentsLoading,
    isError: commentsError,
  } = useAllBlogCommentsByPost(postId);

  const deleteComment = useDeleteBlogComment();
  const moderateComment = useModerateBlogComment();

  const handleDelete = (id: string) => {
    deleteComment.mutate(id, {
      onSuccess: () => showToast("دیدگاه حذف شد.", "success"),
      onError: (error) => showToast(getApiErrorMessage(error), "error"),
    });
  };

  const handleModerate = (id: string, status: "APPROVED" | "SPAM" | "DELETED") => {
    moderateComment.mutate(
      { id, status },
      {
        onSuccess: () => showToast("وضعیت دیدگاه به‌روزرسانی شد.", "success"),
        onError: (error) => showToast(getApiErrorMessage(error), "error"),
      },
    );
  };

  return (
    <Box>
      <Typography variant="h5" sx={{ fontWeight: 700, mb: 2 }}>
        دیدگاه‌ها
      </Typography>

      <TextField
        select
        label="انتخاب مقاله"
        size="small"
        value={postId}
        onChange={(e) => setPostId(e.target.value)}
        sx={{ mb: 2, minWidth: 280 }}
      >
        <MenuItem value="" disabled>
          انتخاب کنید…
        </MenuItem>
        {(postsData?.content ?? []).map((post) => (
          <MenuItem key={post.id} value={post.id}>
            {post.title}
          </MenuItem>
        ))}
      </TextField>

      {!postId ? (
        <Alert severity="info">برای مدیریت دیدگاه‌ها ابتدا یک مقاله انتخاب کنید.</Alert>
      ) : commentsLoading ? (
        <Box sx={{ display: "flex", justifyContent: "center", py: 6 }}>
          <CircularProgress aria-label="در حال بارگذاری دیدگاه‌ها" />
        </Box>
      ) : commentsError ? (
        <Alert severity="error">خطا در دریافت دیدگاه‌ها.</Alert>
      ) : (comments ?? []).length === 0 ? (
        <Alert severity="info">برای این مقاله دیدگاهی ثبت نشده است.</Alert>
      ) : (
        <List sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2 }}>
          {(comments ?? []).map((comment, index) => (
            <Box key={comment.id}>
              {index > 0 ? <Divider component="li" /> : null}
              <ListItem
                alignItems="flex-start"
                secondaryAction={
                  <Box sx={{ display: "flex", gap: 0.5 }}>
                    <IconButton
                      aria-label="تایید"
                      color="success"
                      size="small"
                      onClick={() => handleModerate(comment.id, "APPROVED")}
                      disabled={comment.status === "APPROVED"}
                    >
                      <CheckIcon />
                    </IconButton>
                    <IconButton
                      aria-label="هرزنامه"
                      color="warning"
                      size="small"
                      onClick={() => handleModerate(comment.id, "SPAM")}
                      disabled={comment.status === "SPAM"}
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
                        color={comment.status === "APPROVED" ? "success" : "default"}
                      />
                      <Typography variant="caption" color="text.secondary">
                        {formatDateTime(comment.createdAt)}
                      </Typography>
                    </Box>
                  }
                  secondary={comment.content}
                  slotProps={{ secondary: { sx: { whiteSpace: "pre-wrap", mt: 0.5 } } }}
                />
              </ListItem>
            </Box>
          ))}
        </List>
      )}
    </Box>
  );
}