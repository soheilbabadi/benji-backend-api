"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import Box from "@mui/material/Box";
import CircularProgress from "@mui/material/CircularProgress";
import AppShell from "@/components/layout/AppShell";
import { ROUTES } from "@/config/navigation";
import { useAuth } from "@/features/auth/hooks/use-auth";

export default function AuthLayout({
  children,
}: Readonly<{ children: React.ReactNode }>) {
  const { status } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (status === "authenticated") {
      router.replace(ROUTES.home);
    }
  }, [status, router]);

  return (
    <AppShell>
      {status === "loading" ? (
        <Box
          sx={{
            minHeight: "60vh",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
          }}
        >
          <CircularProgress aria-label="در حال بررسی ورود" />
        </Box>
      ) : (
        <Box
          sx={{
            minHeight: "60vh",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
          }}
        >
          {children}
        </Box>
      )}
    </AppShell>
  );
}