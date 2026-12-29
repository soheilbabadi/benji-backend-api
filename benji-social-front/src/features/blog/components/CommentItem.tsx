"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Button from "@mui/material/Button";
import Avatar from "@mui/material/Avatar";
import type { BlogCommentDto } from "../types/blog.types";
import type { CommentFormValues } from "../validation/blog.schema";
import { formatDateTime } from "../lib/format";
import CommentForm from "./CommentForm";

interface CommentItemProps {
  comment: BlogCommentDto;
  /** True while a comment/reply mutation is in flight; disables the reply submit. */
  isSubmitting?: boolean;
  onReply: (
    parentId: string,
    values: CommentFormValues,
    clientRequestId: string,
  ) => void;
}

export default function CommentItem({
  comment,
  isSubmitting = false,
  onReply,
}: CommentItemProps) {
  const [showReply, setShowReply] = useState(false);
  const [replySubmitted, setReplySubmitted] = useState(false);

  return (
    <Box sx={{ mb: 2 }}>
      <Box sx={{ display: "flex", gap: 1.5 }}>
        <Avatar
          src={comment.authorAvatarUrl ?? undefined}
          alt={comment.authorName || "کاربر"}
          sx={{ width: 36, height: 36, flexShrink: 0 }}
        >
          {(comment.authorName || "؟").slice(0, 1)}
        </Avatar>
        <Box sx={{ flex: 1, minWidth: 0 }}>
          <Box sx={{ display: "flex", alignItems: "baseline", gap: 1, flexWrap: "wrap" }}>
            <Typography variant="subtitle2" sx={{ fontWeight: 700 }}>
              {comment.authorName || "کاربر"}
            </Typography>
            <Typography variant="caption" color="text.secondary">
              {formatDateTime(comment.createdAt)}
            </Typography>
            {comment.edited ? (
              <Typography variant="caption" color="text.secondary">
                (ویرایش‌شده)
              </Typography>
            ) : null}
          </Box>
          <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5, whiteSpace: "pre-wrap" }}>
            {comment.content}
          </Typography>
          <Box sx={{ mt: 0.5 }}>
            <Button
              size="small"
              color="primary"
              onClick={() => setShowReply((v) => !v)}
            >
              پاسخ
            </Button>
          </Box>
          {showReply ? (
            <Box sx={{ mt: 1 }}>
              <CommentForm
                submitLabel="ارسال پاسخ"
                isSubmitting={isSubmitting}
                isSubmitted={replySubmitted}
                onSubmit={(values, clientRequestId) => {
                  onReply(comment.id, values, clientRequestId);
                  setReplySubmitted(true);
                  setShowReply(false);
                }}
              />
            </Box>
          ) : null}
        </Box>
      </Box>
    </Box>
  );
}