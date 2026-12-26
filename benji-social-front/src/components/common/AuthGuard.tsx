"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import Box from "@mui/material/Box";
import CircularProgress from "@mui/material/CircularProgress";
import { ROUTES } from "@/config/navigation";
import { useAuth } from "@/features/auth/hooks/use-auth";

export default function AuthGuard({ children }: { children: React.ReactNode }) {
  const { status, signOutCause } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (status !== "anonymous") {
      return;
    }
    // A user-initiated logout lands on the home page; direct visits and
    // expired sessions go to the login page.
    router.replace(signOutCause === "user" ? ROUTES.home : ROUTES.login);
  }, [status, signOutCause, router]);

  if (status !== "authenticated") {
    return (
      <Box
        sx={{
          display: "flex",
          justifyContent: "center",
          alignItems: "center",
          py: 10,
        }}
      >
        <CircularProgress aria-label="در حال بررسی ورود" />
      </Box>
    );
  }

  return <>{children}</>;
}
