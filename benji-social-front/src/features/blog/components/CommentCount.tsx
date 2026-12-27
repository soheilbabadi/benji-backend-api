"use client";

import Typography from "@mui/material/Typography";
import CircularProgress from "@mui/material/CircularProgress";
import { useAllBlogCommentsByPost } from "../hooks/use-blog-comments";

interface CommentCountProps {
  postId: string;
}

/** Shows the total comment count for a post by fetching its full comment list. */
export default function CommentCount({ postId }: CommentCountProps) {
  const { data, isLoading } = useAllBlogCommentsByPost(postId);

  if (isLoading) {
    return <CircularProgress size={16} aria-label="در حال شمارش دیدگاه‌ها" />;
  }
  return <Typography variant="body2">{data?.length ?? 0}</Typography>;
}