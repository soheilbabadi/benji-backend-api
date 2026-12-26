"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useForm, Controller } from "react-hook-form";
import Button from "@mui/material/Button";
import TextField from "@mui/material/TextField";
import Box from "@mui/material/Box";
import Alert from "@mui/material/Alert";
import Typography from "@mui/material/Typography";
import type { AxiosError } from "axios";
import { otpStepSchema, type OtpStepValues } from "../validation/auth.schema";
import { normalizeDigits } from "../lib/normalize-mobile";
import { getAuthErrorMessage } from "../lib/auth-errors";
import OtpCountdown from "./OtpCountdown";

interface OtpStepProps {
  mobile: string;
  isSubmitting: boolean;
  isResending: boolean;
  error: AxiosError | null;
  resendCooldownSeconds: number;
  onCountdownComplete: () => void;
  onResend: () => void;
  onChangeNumber: () => void;
  onSubmit: (code: string) => void;
}

/**
 * Step 2: enter the 6-digit code. Tracks a resend cooldown via
 * `OtpCountdown`; a disabled "ارسال مجدد" button becomes active once the
 * cooldown elapses.
 */
export default function OtpStep({
  mobile,
  isSubmitting,
  isResending,
  error,
  resendCooldownSeconds,
  onCountdownComplete,
  onResend,
  onChangeNumber,
  onSubmit,
}: OtpStepProps) {
  const {
    control,
    handleSubmit,
    setValue,
  } = useForm<OtpStepValues>({
    resolver: zodResolver(otpStepSchema),
    defaultValues: { code: "" },
  });

  return (
    <Box>
      {error ? (
        <Alert severity="error" sx={{ mb: 2 }}>
          {getAuthErrorMessage(error)}
        </Alert>
      ) : null}

      <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
        کد تأیید برای شماره <b dir="ltr">{mobile}</b> ارسال شد.
      </Typography>

      <Box
        component="form"
        onSubmit={handleSubmit((values) => onSubmit(normalizeDigits(values.code)))}
        noValidate
      >
        <Controller
          name="code"
          control={control}
          render={({ field, fieldState }) => (
            <TextField
              {...field}
              fullWidth
              label="کد تأیید"
              variant="outlined"
              dir="ltr"
              inputMode="numeric"
              autoComplete="one-time-code"
              autoFocus
              error={!!fieldState.error}
              helperText={fieldState.error?.message}
              slotProps={{
                htmlInput: {
                  placeholder: "••••••",
                  maxLength: 8,
                  sx: { textAlign: "center", letterSpacing: "0.5em" },
                },
              }}
              onChange={(e) => {
            setValue("code", e.target.value, { shouldValidate: true });
          }}
            />
          )}
        />

        <Button
          type="submit"
          fullWidth
          size="large"
          variant="contained"
          loading={isSubmitting}
          sx={{ mt: 3 }}
        >
          ورود
        </Button>
      </Box>

      <Box sx={{ mt: 2, textAlign: "center" }}>
        <OtpCountdown
          key={resendCooldownSeconds}
          seconds={resendCooldownSeconds}
          onComplete={onCountdownComplete}
        />
        <Button
          size="small"
          color="primary"
          disabled={resendCooldownSeconds > 0}
          loading={isResending}
          onClick={onResend}
          sx={{ mt: 0.5 }}
        >
          ارسال مجدد کد
        </Button>
        <Typography variant="caption" color="text.secondary" component="div" sx={{ mt: 0.5 }}>
          یا{" "}
          <Typography
            component="button"
            type="button"
            variant="caption"
            color="primary"
            sx={{
              background: "none",
              border: "none",
              padding: 0,
              cursor: "pointer",
              textDecoration: "underline",
            }}
            onClick={onChangeNumber}
          >
            تغییر شماره
          </Typography>
        </Typography>
      </Box>
    </Box>
  );
}