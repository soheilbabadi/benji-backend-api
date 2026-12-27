"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import Button from "@mui/material/Button";
import TextField from "@mui/material/TextField";
import Box from "@mui/material/Box";
import { commentFormSchema, type CommentFormValues } from "../validation/blog.schema";

interface CommentFormProps {
  onSubmit: (content: string) => void;
  isSubmitting?: boolean;
  submitLabel?: string;
  autoFocus?: boolean;
}

/**
 * A comment compose box. Uses RHF + Zod; the parent decides whether the user is
 * authenticated (the backend requires a Bearer token to create comments).
 */
export default function CommentForm({
  onSubmit,
  isSubmitting = false,
  submitLabel = "ارسال دیدگاه",
  autoFocus = false,
}: CommentFormProps) {
  const {
    control,
    handleSubmit,
    reset,
    setValue,
  } = useForm<CommentFormValues>({
    resolver: zodResolver(commentFormSchema),
    defaultValues: { content: "" },
  });

  return (
    <Box
      component="form"
      onSubmit={handleSubmit((values) => {
        onSubmit(values.content);
        reset();
      })}
      noValidate
    >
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
            autoFocus={autoFocus}
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
            onChange={(e) => setValue("content", e.target.value, { shouldValidate: true })}
          />
        )}
      />
      <Box sx={{ display: "flex", justifyContent: "flex-start", mt: 1.5 }}>
        <Button type="submit" variant="contained" loading={isSubmitting}>
          {submitLabel}
        </Button>
      </Box>
    </Box>
  );
}