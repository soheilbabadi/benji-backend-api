"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import Alert from "@mui/material/Alert";
import Button from "@mui/material/Button";
import TextField from "@mui/material/TextField";
import Box from "@mui/material/Box";
import { emailStepSchema, type EmailStepValues } from "../validation/auth.schema";
import { getAuthErrorMessage } from "../lib/auth-errors";
import type { AxiosError } from "axios";

interface EmailStepProps {
  onSubmit: (values: { email: string; phone?: string }) => void;
  isSubmitting?: boolean;
  error?: AxiosError | null;
}

/**
 * First step of the email-OTP flow: collect the email (the account handle) and
 * an optional phone, then request the code.
 */
export default function EmailStep({
  onSubmit,
  isSubmitting = false,
  error = null,
}: EmailStepProps) {
  const {
    control,
    handleSubmit,
  } = useForm<EmailStepValues>({
    resolver: zodResolver(emailStepSchema),
    defaultValues: { email: "", phone: "" },
  });

  return (
    <Box
      component="form"
      onSubmit={handleSubmit((values) =>
        onSubmit({ email: values.email, phone: values.phone || undefined }),
      )}
      noValidate
      sx={{ display: "flex", flexDirection: "column", gap: 2.5 }}
    >
      {error ? <Alert severity="error">{getAuthErrorMessage(error)}</Alert> : null}

      <Controller
        name="email"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            label="ایمیل"
            variant="outlined"
            fullWidth
            required
            autoComplete="email"
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
          />
        )}
      />

      <Controller
        name="phone"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            label="شماره موبایل (اختیاری)"
            variant="outlined"
            fullWidth
            error={!!fieldState.error}
            helperText={fieldState.error?.message ?? "به حساب شما هنگام ثبت‌نام اضافه می‌شود."}
          />
        )}
      />

      <Button type="submit" variant="contained" size="large" loading={isSubmitting}>
        ارسال کد تأیید
      </Button>
    </Box>
  );
}