import AlbumDetailPage from "@/features/pets/pages/AlbumDetailPage";

// Dashboard pages are gated client-side by AuthGuard; allow navigation to block.
export const instant = false;

interface PageProps {
  params: Promise<{ petId: string; albumId: string }>;
}

export default async function Page({ params }: PageProps) {
  const { petId, albumId } = await params;
  return <AlbumDetailPage petId={petId} albumId={albumId} />;
}