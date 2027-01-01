import { API_BASE_URL } from "@/lib/axios";
import { LOST_FOUND_ENDPOINTS } from "../api/advertisement.endpoints";

/**
 * Resolves the URL of a public advertisement image. The backend endpoint is a
 * 302 redirect to a short-lived presigned storage URL, so consumers use a
 * plain `<img>` element and never a Next.js optimized image component.
 */
export function buildAdvertisementImageUrl(publicId: string, imageId: string): string {
  return `${API_BASE_URL}${LOST_FOUND_ENDPOINTS.publicAdImage(publicId, imageId)}`;
}

/** Returns the primary (lowest sort order) image id, or null when none exist. */
export function primaryImageId(images: { imageId: string; sortOrder: number }[]): string | null {
  if (images.length === 0) {
    return null;
  }
  return [...images].sort((a, b) => a.sortOrder - b.sortOrder)[0].imageId;
}
