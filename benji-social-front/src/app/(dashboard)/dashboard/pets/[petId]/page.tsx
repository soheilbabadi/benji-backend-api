import PetDetailPage from "@/features/pets/pages/PetDetailPage";

// Dashboard pages are gated client-side by AuthGuard; allow navigation to block.
export const instant = false;

interface PageProps {
  params: Promise<{ petId: string }>;
}

export default async function Page({ params }: PageProps) {
  const { petId } = await params;
  return <PetDetailPage petId={petId} />;
}