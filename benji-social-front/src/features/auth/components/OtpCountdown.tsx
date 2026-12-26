"use client";

import { useEffect, useState } from "react";
import Typography from "@mui/material/Typography";

function formatSeconds(total: number): string {
  const m = Math.floor(total / 60);
  const s = total % 60;
  return `${m}:${s.toString().padStart(2, "0")}`;
}

interface OtpCountdownProps {
  /** Seconds remaining until the resend button is enabled. */
  seconds: number;
  onComplete?: () => void;
}

/**
 * Shows the remaining time before an OTP can be resent, ticking every second.
 * Calls `onComplete` once the countdown reaches zero.
 *
 * Treats `seconds` as the initial value for this mount. Reset the countdown by
 * changing the parent's `key` (remount) rather than by mutating `seconds`.
 */
export default function OtpCountdown({ seconds, onComplete }: OtpCountdownProps) {
  const [remaining, setRemaining] = useState(seconds);

  useEffect(() => {
    if (seconds <= 0) {
      return;
    }
    const timer = setInterval(() => {
      setRemaining((prev) => {
        const next = prev - 1;
        if (next <= 0) {
          clearInterval(timer);
          onComplete?.();
        }
        return Math.max(0, next);
      });
    }, 1000);
    return () => clearInterval(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [seconds]);

  if (remaining <= 0) {
    return null;
  }

  return (
    <Typography variant="body2" color="text.secondary" aria-live="polite">
      ارسال مجدد کد تا {formatSeconds(remaining)} دیگر
    </Typography>
  );
}