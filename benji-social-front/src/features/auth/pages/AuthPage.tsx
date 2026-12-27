"use client";

import { useCallback, useState } from "react";
import { useRouter } from "next/navigation";
import type { AxiosError } from "axios";
import { ROUTES } from "@/config/navigation";
import AuthCard from "../components/AuthCard";
import EmailStep from "../components/EmailStep";
import CodeStep from "../components/CodeStep";
import { useRequestEmailOtp, useLogin } from "../hooks/use-auth-mutations";

/**
 * Seconds the user must wait before the "resend" button re-enables. Mirrors the
 * backend's `otp.resend-cooldown-seconds` (default 180) so the button never
 * unlocks before a resend request would be accepted.
 */
const DEFAULT_RESEND_COOLDOWN = 180;

type Step = "email" | "code";

/**
 * Login / register page. The backend treats these as one email-OTP flow —
 * verifying the code creates the account on first use — so there is a single
 * two-step flow: (1) enter the email (with an optional phone), which requests a
 * code via `POST /api/auth/otp/email`; (2) enter the emailed code, which signs
 * in via the `POST /api/auth/login` facade.
 */
export default function AuthPage() {
  const router = useRouter();
  const [step, setStep] = useState<Step>("email");
  const [email, setEmail] = useState<string | null>(null);
  const [resendCooldownSeconds, setResendCooldownSeconds] = useState(0);
  const [requestError, setRequestError] = useState<AxiosError | null>(null);

  const requestEmailOtp = useRequestEmailOtp();
  const login = useLogin();

  const handleRequestOtp = useCallback(
    (values: { email: string; phone?: string }) => {
      setEmail(values.email);
      setStep("code");
      setRequestError(null);
      setResendCooldownSeconds(DEFAULT_RESEND_COOLDOWN);
      requestEmailOtp.mutate(
        { email: values.email, phone: values.phone ?? null },
        {
          onError: (error) => {
            setRequestError(error as AxiosError);
            setEmail(null);
            setStep("email");
            setResendCooldownSeconds(0);
          },
        },
      );
    },
    [requestEmailOtp],
  );

  const handleResend = useCallback(() => {
    if (!email) {
      return;
    }
    setRequestError(null);
    setResendCooldownSeconds(DEFAULT_RESEND_COOLDOWN);
    requestEmailOtp.mutate(
      { email },
      {
        onError: (error) => setRequestError(error as AxiosError),
      },
    );
  }, [email, requestEmailOtp]);

  const handleCountdownComplete = useCallback(() => {
    setResendCooldownSeconds(0);
  }, []);

  const handleLogin = useCallback(
    (code: string) => {
      if (!email) {
        return;
      }
      setRequestError(null);
      login.mutate(
        { email, code },
        {
          onSuccess: () => {
            router.replace(ROUTES.home);
          },
          onError: (error) => setRequestError(error as AxiosError),
        },
      );
    },
    [email, login, router],
  );

  const handleChangeEmail = useCallback(() => {
    setEmail(null);
    setStep("email");
    setRequestError(null);
    setResendCooldownSeconds(0);
  }, []);

  const isSending = requestEmailOtp.isPending;
  const isVerifying = login.isPending;

  if (step === "code" && email !== null) {
    return (
      <AuthCard
        title="کد تأیید"
        subtitle={`کد تأیید به ${email} ارسال شد`}
      >
        <CodeStep
          email={email}
          isSubmitting={isVerifying}
          isResending={isSending}
          error={requestError}
          resendCooldownSeconds={resendCooldownSeconds}
          onCountdownComplete={handleCountdownComplete}
          onResend={handleResend}
          onChangeEmail={handleChangeEmail}
          onSubmit={handleLogin}
        />
      </AuthCard>
    );
  }

  return (
    <AuthCard
      title="ورود / ثبت‌نام"
      subtitle="برای ورود یا ثبت‌نام، ایمیل خود را وارد کنید تا کد تأیید دریافت شود"
    >
      <EmailStep
        onSubmit={handleRequestOtp}
        isSubmitting={isSending}
        error={requestError}
      />
    </AuthCard>
  );
}
