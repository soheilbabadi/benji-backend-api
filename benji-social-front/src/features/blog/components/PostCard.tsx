"use client";

import Card from "@mui/material/Card";
import CardContent from "@mui/material/CardContent";
import CardActionArea from "@mui/material/CardActionArea";
import Typography from "@mui/material/Typography";
import Box from "@mui/material/Box";
import Chip from "@mui/material/Chip";
import AppLink from "@/components/Link";
import type { BlogPostDto } from "../types/blog.types";
import { formatDateTime, POST_STATUS_LABELS } from "../lib/format";
import { hasHtmlTags, stripPostHtml } from "../lib/html";

interface PostCardProps {
  post: BlogPostDto;
  href: string;
}

export default function PostCard({ post, href }: PostCardProps) {
  return (
    <Card elevation={0} sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2 }}>
      <CardActionArea component={AppLink} href={href}>
        {post.coverImageUrl ? (
          <Box
            component="img"
            src={post.coverImageUrl}
            alt=""
            sx={{ width: "100%", height: 160, objectFit: "cover" }}
          />
        ) : null}
        <CardContent sx={{ p: 3 }}>
          <Box
            sx={{
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
              gap: 1,
              mb: 1,
            }}
          >
            <Chip
              label={POST_STATUS_LABELS[post.blogPostStatus]}
              size="small"
              color={post.blogPostStatus === "PUBLISHED" ? "success" : "default"}
              variant="outlined"
            />
            <Typography variant="caption" color="text.secondary">
              {formatDateTime(post.createdAt)}
            </Typography>
          </Box>
          <Typography variant="h6" component="h2" sx={{ fontWeight: 700, mb: 1 }}>
            {post.title}
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
            {post.excerpt ||
              (hasHtmlTags(post.content) ? stripPostHtml(post.content) : post.content)}
          </Typography>
          <Typography variant="caption" color="text.secondary">
            نویسنده: {post.authorName || "—"}
          </Typography>
        </CardContent>
      </CardActionArea>
    </Card>
  );
}