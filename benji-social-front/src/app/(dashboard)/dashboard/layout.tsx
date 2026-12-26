import AuthGuard from "@/components/common/AuthGuard";
import AppShell from "@/components/layout/AppShell";

// The dashboard renders client-side after the auth guard resolves, so its
// content is allowed to block instant-navigation validation.
export const instant = false;

export default function DashboardLayout({
  children,
}: Readonly<{ children: React.ReactNode }>) {
  return (
    <AppShell>
      <AuthGuard>{children}</AuthGuard>
    </AppShell>
  );
}
