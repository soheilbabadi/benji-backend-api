"use client";

import { useCallback, useState } from "react";
import { useRouter } from "next/navigation";
import type { AxiosError } from "axios";
import { ROUTES } from "@/config/navigation";
import AuthCard from "../components/AuthCard";
import MobileStep from "../components/MobileStep";
import OtpStep from "../components/OtpStep";
import { useRequestOtp, useVerifyOtp } from "../hooks/use-auth-mutations";

/** Seconds the user must wait before the "resend" button re-enables. */
const DEFAULT_RESEND_COOLDOWN = 60;

export default function AuthPage() {
  const router = useRouter();
  const [mobile, setMobile] = useState<string | null>(null);
  const [resendCooldownSeconds, setResendCooldownSeconds] = useState(0);
  const [requestError, setRequestError] = useState<AxiosError | null>(null);

  const requestOtp = useRequestOtp();
  const verifyOtp = useVerifyOtp();

  const handleRequestOtp = useCallback(
    (number: string) => {
      setMobile(number);
      setRequestError(null);
      setResendCooldownSeconds(DEFAULT_RESEND_COOLDOWN);
      requestOtp.mutate(
        { mobile: number },
        {
          onError: (error) => {
            setRequestError(error as AxiosError);
            setMobile(null);
            setResendCooldownSeconds(0);
          },
        },
      );
    },
    [requestOtp],
  );

  const handleResend = useCallback(() => {
    if (!mobile) {
      return;
    }
    setRequestError(null);
    setResendCooldownSeconds(DEFAULT_RESEND_COOLDOWN);
    requestOtp.mutate(
      { mobile },
      {
        onError: (error) => setRequestError(error as AxiosError),
      },
    );
  }, [mobile, requestOtp]);

  const handleCountdownComplete = useCallback(() => {
    setResendCooldownSeconds(0);
  }, []);

  const handleVerifyOtp = useCallback(
    (code: string) => {
      if (!mobile) {
        return;
      }
      setRequestError(null);
      verifyOtp.mutate(
        { mobile, code },
        {
          onSuccess: () => {
            router.replace(ROUTES.home);
          },
          onError: (error) => setRequestError(error as AxiosError),
        },
      );
    },
    [mobile, router, verifyOtp],
  );

  const handleChangeNumber = useCallback(() => {
    setMobile(null);
    setRequestError(null);
    setResendCooldownSeconds(0);
  }, []);

  const isSending = requestOtp.isPending;
  const isVerifying = verifyOtp.isPending;

  if (mobile === null) {
    return (
      <AuthCard
        title="ورود / ثبت‌نام"
        subtitle="برای ورود، شماره موبایل خود را وارد کنید"
      >
        <MobileStep
          onSubmit={handleRequestOtp}
          isSubmitting={isSending}
          error={requestError}
        />
      </AuthCard>
    );
  }

  return (
    <AuthCard
      title="کد تأیید"
      subtitle={`کد ۶ رقمی ارسال شد`}
    >
      <OtpStep
        mobile={mobile}
        isSubmitting={isVerifying}
        isResending={isSending}
        error={requestError}
        resendCooldownSeconds={resendCooldownSeconds}
        onCountdownComplete={handleCountdownComplete}
        onResend={handleResend}
        onChangeNumber={handleChangeNumber}
        onSubmit={handleVerifyOtp}
      />
    </AuthCard>
  );
}