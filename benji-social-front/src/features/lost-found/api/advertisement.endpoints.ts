export const LOST_FOUND_ENDPOINTS = {
  listPublicAds: "/api/public/lost-found/ads",
  getPublicAd: (publicId: string) => `/api/public/lost-found/ads/${publicId}`,
  publicAdImage: (publicId: string, imageId: string) =>
    `/api/public/lost-found/ads/${publicId}/images/${imageId}`,
  revealContact: (publicId: string) => `/api/public/lost-found/ads/${publicId}/contact`,
  listMyAds: "/api/v1/lost-found/ads",
  getMyAd: (publicId: string) => `/api/v1/lost-found/ads/${publicId}`,
  updateMyAd: (publicId: string) => `/api/v1/lost-found/ads/${publicId}`,
  initiatePayment: (publicId: string) => `/api/v1/lost-found/ads/${publicId}/payment`,
  resolveMyAd: (publicId: string) => `/api/v1/lost-found/ads/${publicId}/resolve`,
  resubmitMyAd: (publicId: string) => `/api/v1/lost-found/ads/${publicId}/resubmit`,
  deleteMyAd: (publicId: string) => `/api/v1/lost-found/ads/${publicId}`,
} as const;
