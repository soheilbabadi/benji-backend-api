import Box from "@mui/material/Box";
import { hasHtmlTags, sanitizePostHtml } from "../lib/html";

interface PostContentProps {
  content: string;
}

/**
 * Renders a blog post body as sanitized HTML. Legacy plain-text/markdown posts
 * (content without HTML tags) keep their line breaks via `pre-wrap`.
 */
export default function PostContent({ content }: PostContentProps) {
  const isHtml = hasHtmlTags(content);
  const html = sanitizePostHtml(content);

  return (
    <Box
      component="article"
      dangerouslySetInnerHTML={{ __html: html }}
      sx={(theme) => ({
        lineHeight: 1.9,
        color: theme.palette.text.primary,
        overflowWrap: "break-word",
        ...(isHtml ? {} : { whiteSpace: "pre-wrap" }),
        "& > :first-of-type": { mt: 0 },
        "& > :last-of-type": { mb: 0 },
        "& p": { my: 1.5 },
        "& h1": { ...theme.typography.h4, fontWeight: 700, mt: 3, mb: 1.5 },
        "& h2": { ...theme.typography.h5, fontWeight: 700, mt: 3, mb: 1.5 },
        "& h3": { ...theme.typography.h6, fontWeight: 700, mt: 2.5, mb: 1 },
        "& h4, & h5, & h6": { fontWeight: 700, mt: 2, mb: 1 },
        "& ul, & ol": { paddingInlineStart: theme.spacing(3), my: 1.5 },
        "& li": { mb: 0.5 },
        "& a": { color: theme.palette.primary.main, textDecoration: "underline" },
        "& img": {
          maxWidth: "100%",
          height: "auto",
          borderRadius: 2,
          display: "block",
          my: 2,
        },
        "& figure": { my: 2 },
        "& figcaption": {
          ...theme.typography.caption,
          color: theme.palette.text.secondary,
          textAlign: "center",
          mt: 1,
        },
        "& blockquote": {
          borderInlineStart: `4px solid ${theme.palette.divider}`,
          m: 0,
          my: 2,
          paddingInlineStart: theme.spacing(2),
          color: theme.palette.text.secondary,
        },
        "& pre": {
          backgroundColor: theme.palette.action.hover,
          p: 2,
          borderRadius: 2,
          overflowX: "auto",
          direction: "ltr",
          textAlign: "left",
        },
        "& code": {
          fontFamily: "monospace",
          backgroundColor: theme.palette.action.hover,
          px: 0.5,
          py: 0.25,
          borderRadius: 1,
          fontSize: "0.9em",
        },
        "& pre code": { backgroundColor: "transparent", p: 0 },
        "& table": { width: "100%", borderCollapse: "collapse", my: 2 },
        "& th, & td": {
          border: `1px solid ${theme.palette.divider}`,
          p: 1,
          textAlign: "start",
        },
        "& th": { backgroundColor: theme.palette.action.hover, fontWeight: 700 },
        "& hr": { border: 0, borderTop: `1px solid ${theme.palette.divider}`, my: 3 },
        "& video, & audio": { maxWidth: "100%", display: "block", my: 2 },
      })}
    />
  );
}