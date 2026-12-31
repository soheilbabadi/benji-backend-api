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
import Button from "@mui/material/Button";
import Alert from "@mui/material/Alert";
import CircularProgress from "@mui/material/CircularProgress";
import Divider from "@mui/material/Divider";
import CheckIcon from "@mui/icons-material/Check";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogContentText from "@mui/material/DialogContentText";
import DialogTitle from "@mui/material/DialogTitle";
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
import type { CommentStatus, ModerateStatus } from "@/features/blog/types/blog.types";

const COMMENT_STATUSES: CommentStatus[] = ["PENDING", "APPROVED", "SPAM", "DELETED"];

export default function BlogAdminCommentsPage() {
  const { showToast } = useToast();
  const [postId, setPostId] = useState<string>("");
  const [statusFilter, setStatusFilter] = useState<CommentStatus | "">("");
  const [deleteTarget, setDeleteTarget] = useState<string | null>(null);

  const {
    data: postsData,
    isLoading: postsLoading,
    isError: postsError,
  } = useBlogPosts({ page: 0, size: 100 });
  // Administrators receive every status by default; the filter narrows it.
  const {
    data: comments,
    isLoading: commentsLoading,
    isError: commentsError,
  } = useAllBlogCommentsByPost(postId, statusFilter || undefined);

  const deleteComment = useDeleteBlogComment();
  const moderateComment = useModerateBlogComment();

  const handleDelete = (id: string) => {
    deleteComment.mutate(id, {
      onSuccess: () => showToast("دیدگاه حذف شد.", "success"),
      onError: (error) => showToast(getApiErrorMessage(error), "error"),
    });
  };

  const handleModerate = (id: string, status: ModerateStatus) => {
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

      <Box sx={{ display: "flex", gap: 2, mb: 2, flexWrap: "wrap" }}>
        <TextField
          select
          label="انتخاب مقاله"
          size="small"
          value={postId}
          onChange={(e) => setPostId(e.target.value)}
          disabled={postsLoading}
          sx={{ minWidth: 280 }}
        >
          <MenuItem value="" disabled>
            {postsLoading ? "در حال بارگذاری…" : "انتخاب کنید…"}
          </MenuItem>
          {(postsData?.content ?? []).map((post) => (
            <MenuItem key={post.id} value={post.id}>
              {post.title}
            </MenuItem>
          ))}
        </TextField>

        <TextField
          select
          label="وضعیت"
          size="small"
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value as CommentStatus | "")}
          // `displayEmpty` renders the selected "همه" item as the field text;
          // `inputLabel.shrink` keeps the label notched so it never overlaps it.
          slotProps={{ select: { displayEmpty: true }, inputLabel: { shrink: true } }}
          sx={{ minWidth: 180 }}
        >
          <MenuItem value="">همه</MenuItem>
          {COMMENT_STATUSES.map((s) => (
            <MenuItem key={s} value={s}>
              {COMMENT_STATUS_LABELS[s]}
            </MenuItem>
          ))}
        </TextField>
      </Box>

      {postsError ? (
        <Alert severity="error" sx={{ mb: 2 }}>
          خطا در دریافت مقالات. لطفاً دوباره تلاش کنید.
        </Alert>
      ) : null}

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
                      onClick={() => setDeleteTarget(comment.id)}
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

      <Dialog open={!!deleteTarget} onClose={() => setDeleteTarget(null)}>
        <DialogTitle>حذف دیدگاه</DialogTitle>
        <DialogContent>
          <DialogContentText>
            آیا از حذف این دیدگاه مطمئن هستید؟ این عمل قابل بازگشت نیست.
          </DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteTarget(null)}>انصراف</Button>
          <Button
            color="error"
            loading={deleteComment.isPending}
            onClick={() => {
              if (deleteTarget) {
                handleDelete(deleteTarget);
                setDeleteTarget(null);
              }
            }}
          >
            حذف
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}