"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import type { AxiosError } from "axios";
import Alert from "@mui/material/Alert";
import Button from "@mui/material/Button";
import TextField from "@mui/material/TextField";
import Typography from "@mui/material/Typography";
import Box from "@mui/material/Box";
import { otpStepSchema, type OtpStepValues } from "../validation/auth.schema";
import { getAuthErrorMessage } from "../lib/auth-errors";
import OtpCountdown from "./OtpCountdown";

interface CodeStepProps {
  /** The address the code was sent to, shown for confirmation. */
  email: string;
  isSubmitting?: boolean;
  isResending?: boolean;
  error?: AxiosError | null;
  /** Seconds until the resend button unlocks. */
  resendCooldownSeconds: number;
  onCountdownComplete: () => void;
  onResend: () => void;
  onChangeEmail: () => void;
  /** Receives the validated, digit-normalized code. */
  onSubmit: (code: string) => void;
}

/**
 * Second step of the email-OTP flow: enter the received code to sign in (or
 * register on first use), with a timed resend and a way back to the email step.
 */
export default function CodeStep({
  email,
  isSubmitting = false,
  isResending = false,
  error = null,
  resendCooldownSeconds,
  onCountdownComplete,
  onResend,
  onChangeEmail,
  onSubmit,
}: CodeStepProps) {
  const {
    control,
    handleSubmit,
  } = useForm<OtpStepValues>({
    resolver: zodResolver(otpStepSchema),
    defaultValues: { code: "" },
  });

  return (
    <Box
      component="form"
      onSubmit={handleSubmit((values) => onSubmit(values.code))}
      noValidate
      sx={{ display: "flex", flexDirection: "column", gap: 2.5 }}
    >
      {error ? <Alert severity="error">{getAuthErrorMessage(error)}</Alert> : null}

      <Controller
        name="code"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            label="کد تأیید"
            variant="outlined"
            fullWidth
            required
            autoFocus
            slotProps={{ htmlInput: { inputMode: "numeric" } }}
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
          />
        )}
      />

      <Button type="submit" variant="contained" size="large" loading={isSubmitting}>
       ورود
      </Button>

      <Box sx={{ display: "flex", flexDirection: "column", gap: 1 }}>
        {resendCooldownSeconds > 0 ? (
          <Typography variant="caption" color="text.secondary">
            <OtpCountdown
              seconds={resendCooldownSeconds}
              onComplete={onCountdownComplete}
            />
          </Typography>
        ) : null}

        <Box sx={{ display: "flex", justifyContent: "space-between", gap: 1 }}>
          <Button
            size="small"
            onClick={onResend}
            disabled={resendCooldownSeconds > 0 || isResending}
            loading={isResending}
          >
            ارسال دوباره کد
          </Button>
          <Button size="small" color="inherit" onClick={onChangeEmail}>
            تغییر ایمیل
          </Button>
        </Box>
      </Box>

      <Typography variant="caption" color="text.secondary" sx={{ textAlign: "center" }}>
        کد به {email} ارسال شد.
      </Typography>
    </Box>
  );
}