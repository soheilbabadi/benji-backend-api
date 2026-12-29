"use client";

import { useMemo, useState } from "react";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Alert from "@mui/material/Alert";
import CircularProgress from "@mui/material/CircularProgress";
import Button from "@mui/material/Button";
import type { BlogCommentDto } from "../types/blog.types";
import type { CommentFormValues } from "../validation/blog.schema";
import CommentItem from "./CommentItem";
import CommentForm from "./CommentForm";

interface CommentsSectionProps {
  comments: BlogCommentDto[];
  isLoading: boolean;
  isError: boolean;
  isSubmitting: boolean;
  hasMoreComments: boolean;
  isLoadingMoreComments: boolean;
  onLoadMoreComments: () => void;
  onCreateComment: (values: CommentFormValues, clientRequestId: string) => void;
  onReplyComment: (
    parentId: string,
    values: CommentFormValues,
    clientRequestId: string,
  ) => void;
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
  isSubmitting: boolean,
  onReply: (
    parentId: string,
    values: CommentFormValues,
    clientRequestId: string,
  ) => void,
): React.ReactNode[] {
  return comments.map((comment) => {
    const children = Array.from(byId.values()).filter(
      (c) => c.parentId === comment.id,
    );
    return (
      <Box key={comment.id} sx={{ pl: { xs: 0, sm: 3 } }}>
        <CommentItem
          comment={comment}
          isSubmitting={isSubmitting}
          onReply={onReply}
        />
        {children.length > 0
          ? renderComments(children, byId, isSubmitting, onReply)
          : null}
      </Box>
    );
  });
}

export default function CommentsSection({
  comments,
  isLoading,
  isError,
  isSubmitting,
  hasMoreComments,
  isLoadingMoreComments,
  onLoadMoreComments,
  onCreateComment,
  onReplyComment,
}: CommentsSectionProps) {
  const byId = useMemo(() => new Map(comments.map((c) => [c.id, c])), [comments]);
  const roots = useMemo(() => buildTree(comments), [comments]);
  // Latches the top-level form after a successful send so the same comment
  // cannot be submitted twice from this instance.
  const [submitted, setSubmitted] = useState(false);

  return (
    <Box sx={{ mt: 4 }}>
      <Typography variant="h5" component="h2" sx={{ fontWeight: 700, mb: 2 }}>
        دیدگاه‌ها ({comments.length})
      </Typography>

      <Box sx={{ mb: 3 }}>
        <CommentForm
          isSubmitting={isSubmitting}
          isSubmitted={submitted}
          onSubmit={(values, clientRequestId) => {
            onCreateComment(values, clientRequestId);
            setSubmitted(true);
          }}
        />
      </Box>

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
        <Box>
          {renderComments(roots, byId, isSubmitting, onReplyComment)}
          {hasMoreComments ? (
            <Box sx={{ display: "flex", justifyContent: "center", mt: 2 }}>
              <Button
                variant="outlined"
                onClick={onLoadMoreComments}
                loading={isLoadingMoreComments}
              >
                دیدگاه‌های بیشتر
              </Button>
            </Box>
          ) : null}
        </Box>
      )}
    </Box>
  );
}