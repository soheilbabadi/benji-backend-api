import AdvertisementDetailView from "@/features/lost-found/pages/AdvertisementDetailPage";

export const instant = false;

interface PageProps {
  params: Promise<{ publicId: string }>;
}

export default async function Page({ params }: PageProps) {
  const { publicId } = await params;
  return <AdvertisementDetailView publicId={publicId} />;
}
