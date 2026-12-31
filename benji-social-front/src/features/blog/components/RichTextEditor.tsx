"use client";

import { useEffect } from "react";
import type { ReactNode } from "react";
import { EditorContent, useEditor } from "@tiptap/react";
import StarterKit from "@tiptap/starter-kit";
import Placeholder from "@tiptap/extension-placeholder";
import Box from "@mui/material/Box";
import IconButton from "@mui/material/IconButton";
import Tooltip from "@mui/material/Tooltip";
import Divider from "@mui/material/Divider";
import FormatBoldIcon from "@mui/icons-material/FormatBold";
import FormatItalicIcon from "@mui/icons-material/FormatItalic";
import StrikethroughSIcon from "@mui/icons-material/StrikethroughS";
import LinkIcon from "@mui/icons-material/Link";
import UndoIcon from "@mui/icons-material/Undo";
import RedoIcon from "@mui/icons-material/Redo";
import TitleIcon from "@mui/icons-material/Title";
import FormatSizeIcon from "@mui/icons-material/FormatSize";
import FormatListBulletedIcon from "@mui/icons-material/FormatListBulleted";
import FormatListNumberedIcon from "@mui/icons-material/FormatListNumbered";
import FormatQuoteIcon from "@mui/icons-material/FormatQuote";
import CodeIcon from "@mui/icons-material/Code";
import HorizontalRuleIcon from "@mui/icons-material/HorizontalRule";
import UndoRoundedIcon from "@mui/icons-material/UndoRounded";

interface RichTextEditorProps {
  value: string;
  onChange: (html: string) => void;
  placeholder?: string;
}

/** TipTap emits an empty doc as `null` instead of `""`. */
function normalizeHtml(html: string | null): string {
  return html ?? "";
}

export default function RichTextEditor({
  value,
  onChange,
  placeholder = "متن مقاله را اینجا بنویسید…",
}: RichTextEditorProps) {
  const editor = useEditor(
    {
      extensions: [
        StarterKit.configure({
          heading: { levels: [1, 2, 3] },
          link: { openOnClick: false, autolink: true },
        }),
        Placeholder.configure({ placeholder }),
      ],
      content: value || undefined,
      editorProps: {
        attributes: {
          dir: "auto",
          class: "tiptap-content",
        },
      },
      onUpdate: ({ editor }) => {
        onChange(normalizeHtml(editor.getHTML()));
      },
    },
    [],
  );

  // Keep external resets (e.g. switching the post being edited) in sync with
  // the editor document. The contentEqual guard prevents a reset loop while
  // typing since onUpdate already mirrors every keystroke into `value`.
  useEffect(() => {
    if (!editor) return;
    if (editor.isFocused) return;
    const current = normalizeHtml(editor.getHTML());
    const incoming = value.trim() === "" && current.trim() === "" ? "" : value;
    if (current !== incoming && incoming !== "") {
      editor.commands.setContent(incoming);
    } else if (incoming === "" && current !== "") {
      editor.commands.clearContent();
    }
  }, [editor, value]);

  if (!editor) {
    return null;
  }

  const toggleButton = (
    active: boolean | "partial" | undefined,
    title: string,
    onClick: () => void,
    icon: ReactNode,
  ) => (
    <Tooltip key={title} title={title} enterDelay={400}>
      <IconButton
        size="small"
        onMouseDown={(e) => e.preventDefault()}
        onClick={onClick}
        color={active ? "primary" : "default"}
        sx={{ borderRadius: 1 }}
      >
        {icon}
      </IconButton>
    </Tooltip>
  );

  return (
    <Box
      sx={{
        border: (theme) => `1px solid ${theme.palette.divider}`,
        borderRadius: 1,
        overflow: "hidden",
      }}
    >
      <Box
        sx={{
          display: "flex",
          flexWrap: "wrap",
          alignItems: "center",
          gap: 0.25,
          px: 0.75,
          py: 0.5,
          borderBottom: 1,
          borderColor: "divider",
          backgroundColor: "action.hover",
        }}
      >
        {toggleButton(
          undefined,
          "¶ متن ساده",
          () => editor.chain().focus().setParagraph().run(),
          <TitleIcon fontSize="small" />,
        )}
        {toggleButton(
          editor.isActive("heading", { level: 1 }),
          "سرتیتر ۱",
          () => editor.chain().focus().toggleHeading({ level: 1 }).run(),
          <FormatSizeIcon fontSize="small" />,
        )}
        {toggleButton(
          editor.isActive("heading", { level: 2 }),
          "سرتیتر ۲",
          () => editor.chain().focus().toggleHeading({ level: 2 }).run(),
          <FormatSizeIcon sx={{ fontWeight: 700 }} fontSize="small" />,
        )}
        <Divider orientation="vertical" flexItem sx={{ mx: 0.5 }} />
        {toggleButton(
          editor.isActive("bold"),
          "درشت (Ctrl+B)",
          () => editor.chain().focus().toggleBold().run(),
          <FormatBoldIcon fontSize="small" />,
        )}
        {toggleButton(
          editor.isActive("italic"),
          "کج (Ctrl+I)",
          () => editor.chain().focus().toggleItalic().run(),
          <FormatItalicIcon fontSize="small" />,
        )}
        {toggleButton(
          editor.isActive("strike"),
          "خط‌خورده",
          () => editor.chain().focus().toggleStrike().run(),
          <StrikethroughSIcon fontSize="small" />,
        )}
        {toggleButton(
          editor.isActive("code"),
          "کد درون‌خطی",
          () => editor.chain().focus().toggleCode().run(),
          <CodeIcon fontSize="small" />,
        )}
        <Divider orientation="vertical" flexItem sx={{ mx: 0.5 }} />
        {toggleButton(
          editor.isActive("bulletList"),
          "لیست نقطه‌ای",
          () => editor.chain().focus().toggleBulletList().run(),
          <FormatListBulletedIcon fontSize="small" />,
        )}
        {toggleButton(
          editor.isActive("orderedList"),
          "لیست شماره‌دار",
          () => editor.chain().focus().toggleOrderedList().run(),
          <FormatListNumberedIcon fontSize="small" />,
        )}
        {toggleButton(
          editor.isActive("blockquote"),
          "گلومه‌نوشته",
          () => editor.chain().focus().toggleBlockquote().run(),
          <FormatQuoteIcon fontSize="small" />,
        )}
        {toggleButton(
          undefined,
          "خط جداکننده",
          () => editor.chain().focus().setHorizontalRule().run(),
          <HorizontalRuleIcon fontSize="small" />,
        )}
        <Divider orientation="vertical" flexItem sx={{ mx: 0.5 }} />
        {toggleButton(
          editor.isActive("link"),
          "پیوند",
          () => {
            if (editor.isActive("link")) {
              editor.chain().focus().unsetLink().run();
            } else {
              const url = window.prompt("آدرس پیوند (URL):");
              if (url) editor.chain().focus().setLink({ href: url }).run();
            }
          },
          <LinkIcon fontSize="small" />,
        )}
        <Divider orientation="vertical" flexItem sx={{ mx: 0.5 }} />
        {toggleButton(
          undefined,
          "بازگردانی (Ctrl+Z)",
          () => editor.chain().focus().undo().run(),
          <UndoIcon fontSize="small" />,
        )}
        {toggleButton(
          undefined,
          "ازنو (Ctrl+Y)",
          () => editor.chain().focus().redo().run(),
          <RedoIcon fontSize="small" />,
        )}
        {toggleButton(
          undefined,
          "پاک‌کردن قالب متن",
          () => editor.chain().focus().clearNodes().unsetAllMarks().run(),
          <UndoRoundedIcon fontSize="small" />,
        )}
      </Box>

      {/* dir=rtl + RTL-aware spacing for Persian; min height like the old multiline field */}
      <Box
        dir="rtl"
        sx={{
          minHeight: 260,
          px: 2,
          py: 1.5,
          "& .tiptap-content": {
            outline: "none",
            lineHeight: 1.9,
            "& p": { my: 1 },
            "& h1": { fontSize: "1.6rem", fontWeight: 700, mt: 2.5, mb: 1.5 },
            "& h2": { fontSize: "1.35rem", fontWeight: 700, mt: 2, mb: 1 },
            "& h3": { fontSize: "1.15rem", fontWeight: 700, mt: 2, mb: 1 },
            "& ul, & ol": { paddingInlineStart: 3, my: 1 },
            "& blockquote": {
              borderInlineStart: "4px solid",
              borderColor: "divider",
              ps: 2,
              color: "text.secondary",
              my: 1.5,
            },
            "& code": {
              fontFamily: "monospace",
              backgroundColor: "action.hover",
              px: 0.5,
              borderRadius: 1,
              fontSize: "0.9em",
            },
            "& pre": {
              backgroundColor: "action.hover",
              p: 1.5,
              borderRadius: 2,
              overflowX: "auto",
              direction: "ltr",
              textAlign: "left",
              "& code": { backgroundColor: "transparent" },
            },
            "& hr": { border: 0, borderTop: 1, borderColor: "divider", my: 2 },
            "& img": { maxWidth: "100%", borderRadius: 2 },
            "& a": { color: "primary.main", textDecoration: "underline" },
            "& p.is-editor-empty:first-child::before": {
              content: "attr(data-placeholder)",
              float: "right",
              pointerEvents: "none",
              color: "text.disabled",
              height: 0,
            },
          },
        }}
      >
        <EditorContent editor={editor} />
      </Box>
    </Box>
  );
}