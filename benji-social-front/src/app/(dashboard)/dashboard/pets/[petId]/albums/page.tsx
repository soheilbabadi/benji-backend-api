import AlbumsPage from "@/features/pets/pages/AlbumsPage";

// Dashboard pages are gated client-side by AuthGuard; allow navigation to block.
export const instant = false;

interface PageProps {
  params: Promise<{ petId: string }>;
}

export default async function Page({ params }: PageProps) {
  const { petId } = await params;
  return <AlbumsPage petId={petId} />;
}