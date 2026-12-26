"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useForm, Controller } from "react-hook-form";
import Button from "@mui/material/Button";
import TextField from "@mui/material/TextField";
import Box from "@mui/material/Box";
import Alert from "@mui/material/Alert";
import type { AxiosError } from "axios";
import { mobileStepSchema, type MobileStepValues } from "../validation/auth.schema";
import { normalizeMobile } from "../lib/normalize-mobile";
import { getAuthErrorMessage } from "../lib/auth-errors";

interface MobileStepProps {
  onSubmit: (mobile: string) => void;
  isSubmitting: boolean;
  error: AxiosError | null;
}

/**
 * Step 1: collect the mobile number and request an OTP. Validation lives in the
 * schema; the mutation is driven by the parent so state survives a step change.
 */
export default function MobileStep({ onSubmit, isSubmitting, error }: MobileStepProps) {
  const {
    control,
    handleSubmit,
    setValue,
  } = useForm<MobileStepValues>({
    resolver: zodResolver(mobileStepSchema),
    defaultValues: { mobile: "" },
  });

  return (
    <Box
      component="form"
      onSubmit={handleSubmit((values) => onSubmit(normalizeMobile(values.mobile)))}
      noValidate
    >
      {error ? (
        <Alert severity="error" sx={{ mb: 2 }}>
          {getAuthErrorMessage(error)}
        </Alert>
      ) : null}

      <Controller
        name="mobile"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            fullWidth
            label="شماره موبایل"
            variant="outlined"
            dir="ltr"
            inputMode="tel"
            autoComplete="tel"
            autoFocus
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
            slotProps={{
              htmlInput: {
                placeholder: "۰۹۱۲۳۴۵۶۷۸۹",
                maxLength: 15,
                sx: { textAlign: "left" },
              },
            }}
            onChange={(e) => {
              setValue("mobile", e.target.value, { shouldValidate: true });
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
        دریافت کد تأیید
      </Button>
    </Box>
  );
}