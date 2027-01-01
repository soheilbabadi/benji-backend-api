"use client";

import { keepPreviousData, useMutation, useQuery } from "@tanstack/react-query";
import { advertisementService } from "../api/advertisement.service";
import type {
  PublicAdvertisementListParams,
  ContactRevealResponse,
} from "../types/advertisement.types";

export const publicAdvertisementQueryKeys = {
  all: ["lost-found", "public"] as const,
  list: (params: PublicAdvertisementListParams) =>
    [...publicAdvertisementQueryKeys.all, "list", params] as const,
  detail: (publicId: string) =>
    [...publicAdvertisementQueryKeys.all, "detail", publicId] as const,
};

/** Paginated PUBLISHED advertisements from the public search endpoint. */
export function usePublicAdvertisements(params: PublicAdvertisementListParams) {
  return useQuery({
    queryKey: publicAdvertisementQueryKeys.list(params),
    queryFn: () => advertisementService.listPublic(params),
    placeholderData: keepPreviousData,
  });
}

/** One PUBLISHED advertisement (throws 404 for unavailable/inaccessible ads). */
export function usePublicAdvertisement(publicId: string) {
  return useQuery({
    queryKey: publicAdvertisementQueryKeys.detail(publicId),
    queryFn: () => advertisementService.getPublic(publicId),
    enabled: !!publicId,
  });
}

/** Authenticated, rate-limited phone reveal (backend logs and limits reveals). */
export function useRevealAdvertisementContact() {
  return useMutation<ContactRevealResponse, unknown, string>({
    mutationFn: (publicId) => advertisementService.revealContact(publicId),
  });
}
