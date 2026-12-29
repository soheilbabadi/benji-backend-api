"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import Button from "@mui/material/Button";
import TextField from "@mui/material/TextField";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import { commentFormSchema, type CommentFormValues } from "../validation/blog.schema";

interface CommentFormProps {
  onSubmit: (values: CommentFormValues, clientRequestId: string) => void;
  /** True while the submission request is in flight. */
  isSubmitting?: boolean;
  /**
   * Terminal success state for this form instance. Once set, the submit button
   * stays disabled so the same comment cannot be sent twice; a reset (new form)
   * clears it.
   */
  isSubmitted?: boolean;
  submitLabel?: string;
  autoFocus?: boolean;
}

/**
 * A comment compose box for anonymous visitors. Uses RHF + Zod; the backend
 * accepts submissions without authentication and holds them for moderation.
 */
export default function CommentForm({
  onSubmit,
  isSubmitting = false,
  isSubmitted = false,
  submitLabel = "ارسال دیدگاه",
  autoFocus = false,
}: CommentFormProps) {
  const {
    control,
    handleSubmit,
  } = useForm<CommentFormValues>({
    resolver: zodResolver(commentFormSchema),
    defaultValues: { authorName: "", authorEmail: "", content: "" },
  });

  return (
    <Box
      component="form"
      onSubmit={handleSubmit((values) => {
        onSubmit(values, crypto.randomUUID());
      })}
      noValidate
      sx={{ display: "flex", flexDirection: "column", gap: 2 }}
    >
      <Controller
        name="authorName"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            label="نام"
            variant="outlined"
            fullWidth
            required
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
          />
        )}
      />

      <Controller
        name="authorEmail"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            label="ایمیل (اختیاری)"
            variant="outlined"
            fullWidth
            type="email"
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
          />
        )}
      />

      <Controller
        name="content"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            fullWidth
            label="متن دیدگاه"
            variant="outlined"
            multiline
            minRows={3}
            required
            autoFocus={autoFocus}
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
          />
        )}
      />

      <Box sx={{ display: "flex", justifyContent: "flex-start" }}>
        <Button
          type="submit"
          variant="contained"
          loading={isSubmitting}
          // Disabled while pending and permanently after a successful send.
          disabled={isSubmitting || isSubmitted}
        >
          {isSubmitted ? "دیدگاه ارسال شد" : submitLabel}
        </Button>
      </Box>

      {isSubmitted ? (
        <Typography variant="caption" color="text.secondary">
          دیدگاه شما ثبت شد و پس از بررسی نمایش داده می‌شود.
        </Typography>
      ) : null}
    </Box>
  );
}