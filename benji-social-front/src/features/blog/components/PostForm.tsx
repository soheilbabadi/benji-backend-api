"use client";

import { useEffect } from "react";
import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import Button from "@mui/material/Button";
import TextField from "@mui/material/TextField";
import MenuItem from "@mui/material/MenuItem";
import Box from "@mui/material/Box";
import Alert from "@mui/material/Alert";
import CircularProgress from "@mui/material/CircularProgress";
import type { BlogPostDto } from "../types/blog.types";
import {
  BLOG_POST_STATUSES,
  postFormSchema,
  type PostFormValues,
} from "../validation/blog.schema";
import { POST_STATUS_LABELS } from "../lib/format";
import RichTextEditor from "./RichTextEditor";

interface PostFormProps {
  initial?: BlogPostDto;
  isSubmitting?: boolean;
  isLoading?: boolean;
  error?: string | null;
  onSubmit: (values: PostFormValues) => void;
}

function toArray(value: string): string[] {
  return value
    .split(/[،,]/)
    .map((x) => x.trim())
    .filter(Boolean);
}

function fromArray(value?: string[]): string {
  return (value ?? []).join("، ");
}

export default function PostForm({
  initial,
  isSubmitting = false,
  isLoading = false,
  error = null,
  onSubmit,
}: PostFormProps) {
  const {
    control,
    handleSubmit,
    reset,
    setValue,
  } = useForm<PostFormValues>({
    resolver: zodResolver(postFormSchema),
    defaultValues: {
      title: initial?.title ?? "",
      content: initial?.content ?? "",
      tags: initial?.tags ?? [],
      categories: initial?.categories ?? [],
      blogPostStatus: initial?.blogPostStatus ?? "DRAFT",
    },
  });

  // Re-sync the form when a different post is loaded for editing. Keyed on the
  // post id (not the object reference) so a background refetch of the same post
  // does not clobber in-progress edits.
  const initialId = initial?.id;
  useEffect(() => {
    if (initial) {
      reset({
        title: initial.title ?? "",
        content: initial.content ?? "",
        tags: initial.tags ?? [],
        categories: initial.categories ?? [],
        blogPostStatus: initial.blogPostStatus ?? "DRAFT",
      });
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [initialId, reset]);

  if (isLoading) {
    return (
      <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
        <CircularProgress aria-label="در حال بارگذاری" />
      </Box>
    );
  }

  return (
    <Box
      component="form"
      onSubmit={handleSubmit(onSubmit)}
      noValidate
      sx={{ display: "flex", flexDirection: "column", gap: 2.5, maxWidth: 720 }}
    >
      {error ? <Alert severity="error">{error}</Alert> : null}

      <Controller
        name="title"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            label="عنوان"
            variant="outlined"
            fullWidth
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
            onChange={(e) => setValue("title", e.target.value, { shouldValidate: true })}
          />
        )}
      />

      <Controller
        name="content"
        control={control}
        render={({ field, fieldState }) => (
          <Box>
            <RichTextEditor value={field.value} onChange={field.onChange} />
            <Box
              sx={{
                mt: 0.5,
                px: 1.75,
                color: fieldState.error ? "error.main" : "text.secondary",
                typography: "caption",
              }}
            >
              {fieldState.error?.message ??
                "متن مقاله با قالب‌بندی دلخواه نوشته و ذخیره میشود."}
            </Box>
          </Box>
        )}
      />

      <Controller
        name="tags"
        control={control}
        render={({ field }) => (
          <TextField
            label="برچسب‌ها (با ویرگول جدا کنید)"
            variant="outlined"
            fullWidth
            value={fromArray(field.value)}
            onChange={(e) => setValue("tags", toArray(e.target.value))}
            helperText="مثال: گربه، سلامت، تغذیه"
          />
        )}
      />

      <Controller
        name="categories"
        control={control}
        render={({ field }) => (
          <TextField
            label="دسته‌بندی‌ها (با ویرگول جدا کنید)"
            variant="outlined"
            fullWidth
            value={fromArray(field.value)}
            onChange={(e) => setValue("categories", toArray(e.target.value))}
            helperText="مثال: مراقبت، آموزش"
          />
        )}
      />

      <Controller
        name="blogPostStatus"
        control={control}
        render={({ field }) => (
          <TextField
            select
            label="وضعیت"
            variant="outlined"
            fullWidth
            value={field.value}
            onChange={(e) =>
              setValue("blogPostStatus", e.target.value as PostFormValues["blogPostStatus"])
            }
            // Label stays in the shrunk (notched) position at all times so it
            // can never drop back down onto the selected value on blur.
            slotProps={{ inputLabel: { shrink: true } }}
          >
            {BLOG_POST_STATUSES.map((s) => (
              <MenuItem key={s} value={s}>
                {POST_STATUS_LABELS[s]}
              </MenuItem>
            ))}
          </TextField>
        )}
      />

      <Box sx={{ display: "flex", gap: 2 }}>
        <Button type="submit" variant="contained" size="large" loading={isSubmitting}>
          ذخیره
        </Button>
      </Box>
    </Box>
  );
}