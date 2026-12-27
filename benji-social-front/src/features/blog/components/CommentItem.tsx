"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Button from "@mui/material/Button";
import Avatar from "@mui/material/Avatar";
import type { BlogCommentDto } from "../types/blog.types";
import { formatDateTime } from "../lib/format";
import CommentForm from "./CommentForm";

interface CommentItemProps {
  comment: BlogCommentDto;
  canReply: boolean;
  onReply: (parentId: string, content: string) => void;
  isReplying?: boolean;
}

export default function CommentItem({ comment, canReply, onReply, isReplying }: CommentItemProps) {
  const [showReply, setShowReply] = useState(false);

  return (
    <Box sx={{ mb: 2 }}>
      <Box sx={{ display: "flex", gap: 1.5 }}>
        <Avatar sx={{ width: 36, height: 36, flexShrink: 0 }}>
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
          </Box>
          <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5, whiteSpace: "pre-wrap" }}>
            {comment.content}
          </Typography>
          {canReply ? (
            <Box sx={{ mt: 0.5 }}>
              <Button
                size="small"
                color="primary"
                onClick={() => setShowReply((v) => !v)}
              >
                پاسخ
              </Button>
              {showReply ? (
                <Box sx={{ mt: 1 }}>
                  <CommentForm
                    submitLabel="ارسال پاسخ"
                    isSubmitting={isReplying}
                    onSubmit={(content) => {
                      onReply(comment.id, content);
                      setShowReply(false);
                    }}
                  />
                </Box>
              ) : null}
            </Box>
          ) : null}
        </Box>
      </Box>
    </Box>
  );
}