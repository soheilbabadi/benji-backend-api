import ManagedAdvertisementDetailPage from "@/features/lost-found/pages/ManagedAdvertisementDetailPage";

// Dashboard pages are gated client-side by AuthGuard; allow navigation to block.
export const instant = false;

interface PageProps {
  params: Promise<{ publicId: string }>;
}

export default async function Page({ params }: PageProps) {
  const { publicId } = await params;
  return <ManagedAdvertisementDetailPage publicId={publicId} />;
}
