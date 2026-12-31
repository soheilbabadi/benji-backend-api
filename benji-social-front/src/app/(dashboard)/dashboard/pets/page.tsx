import PetsPage from "@/features/pets/pages/PetsPage";

// Dashboard pages are gated client-side by AuthGuard; allow navigation to block.
export const instant = false;

export default function Page() {
  return <PetsPage />;
}