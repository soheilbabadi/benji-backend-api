import ProfilePage from "@/features/users/pages/ProfilePage";

// Dashboard pages are gated client-side by AuthGuard; allow navigation to block.
export const instant = false;

export default function DashboardProfilePage() {
  return <ProfilePage />;
}
