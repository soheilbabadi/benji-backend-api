import MyAdvertisementsPage from "@/features/lost-found/pages/MyAdvertisementsPage";

// Dashboard pages are gated client-side by AuthGuard; allow navigation to block.
export const instant = false;

export default function MyAdsPage() {
  return <MyAdvertisementsPage />;
}

