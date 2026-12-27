"use client";

import { useMemo } from "react";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Alert from "@mui/material/Alert";
import CircularProgress from "@mui/material/CircularProgress";
import Button from "@mui/material/Button";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import type { BlogCommentDto } from "../types/blog.types";
import CommentItem from "./CommentItem";
import CommentForm from "./CommentForm";

interface CommentsSectionProps {
  isAuthenticated: boolean;
  comments: BlogCommentDto[];
  isLoading: boolean;
  isError: boolean;
  isSubmitting: boolean;
  onCreateComment: (content: string) => void;
  onReplyComment: (parentId: string, content: string) => void;
}

function buildTree(comments: BlogCommentDto[]): BlogCommentDto[] {
  const byId = new Map(comments.map((c) => [c.id, c]));
  const roots: BlogCommentDto[] = [];
  for (const comment of comments) {
    if (comment.topLevel || !comment.parentId || !byId.has(comment.parentId)) {
      roots.push(comment);
    }
  }
  return roots;
}

function renderComments(
  comments: BlogCommentDto[],
  byId: Map<string, BlogCommentDto>,
  canReply: boolean,
  onReply: (parentId: string, content: string) => void,
): React.ReactNode[] {
  return comments.map((comment) => {
    const children = Array.from(byId.values()).filter(
      (c) => c.parentId === comment.id,
    );
    return (
      <Box key={comment.id} sx={{ pl: { xs: 0, sm: 3 } }}>
        <CommentItem comment={comment} canReply={canReply} onReply={onReply} />
        {children.length > 0
          ? renderComments(children, byId, canReply, onReply)
          : null}
      </Box>
    );
  });
}

export default function CommentsSection({
  isAuthenticated,
  comments,
  isLoading,
  isError,
  isSubmitting,
  onCreateComment,
  onReplyComment,
}: CommentsSectionProps) {
  const byId = useMemo(() => new Map(comments.map((c) => [c.id, c])), [comments]);
  const roots = useMemo(() => buildTree(comments), [comments]);

  return (
    <Box sx={{ mt: 4 }}>
      <Typography variant="h5" component="h2" sx={{ fontWeight: 700, mb: 2 }}>
        دیدگاه‌ها ({comments.length})
      </Typography>

      {isAuthenticated ? (
        <Box sx={{ mb: 3 }}>
          <CommentForm isSubmitting={isSubmitting} onSubmit={onCreateComment} />
        </Box>
      ) : (
        <Alert severity="info" sx={{ mb: 3 }}>
          برای ثبت دیدگاه باید وارد شوید.{" "}
          <Button component={AppLink} href={ROUTES.login} size="small" sx={{ verticalAlign: "middle" }}>
            ورود / ثبت‌نام
          </Button>
        </Alert>
      )}

      {isLoading ? (
        <Box sx={{ display: "flex", justifyContent: "center", py: 4 }}>
          <CircularProgress aria-label="در حال بارگذاری دیدگاه‌ها" />
        </Box>
      ) : isError ? (
        <Alert severity="error">خطا در بارگذاری دیدگاه‌ها.</Alert>
      ) : comments.length === 0 ? (
        <Typography variant="body2" color="text.secondary">
          هنوز دیدگاهی ثبت نشده است.
        </Typography>
      ) : (
        <Box>{renderComments(roots, byId, isAuthenticated, onReplyComment)}</Box>
      )}
    </Box>
  );
}