"use client";

import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { advertisementService } from "../api/advertisement.service";
import type {
  ManagedAdvertisementDto,
  MyAdvertisementListParams,
  PaymentResponse,
  ResolveAdvertisementDto,
  UpdateAdvertisementDto,
} from "../types/advertisement.types";

export const myAdvertisementQueryKeys = {
  all: ["lost-found", "mine"] as const,
  list: (params: MyAdvertisementListParams) =>
    [...myAdvertisementQueryKeys.all, "list", params] as const,
  detail: (publicId: string) =>
    [...myAdvertisementQueryKeys.all, "detail", publicId] as const,
};

function useMyAdvertisementInvalidation() {
  const queryClient = useQueryClient();
  return (publicId?: string) => {
    queryClient.invalidateQueries({ queryKey: myAdvertisementQueryKeys.all });
    if (publicId) {
      queryClient.invalidateQueries({ queryKey: myAdvertisementQueryKeys.detail(publicId) });
    }
  };
}

/** Paginated advertisements owned by the authenticated user. */
export function useMyAdvertisements(params: MyAdvertisementListParams) {
  return useQuery({
    queryKey: myAdvertisementQueryKeys.list(params),
    queryFn: () => advertisementService.listMine(params),
    placeholderData: keepPreviousData,
  });
}

/** Full managed view of one owned advertisement. */
export function useMyAdvertisement(publicId: string) {
  return useQuery({
    queryKey: myAdvertisementQueryKeys.detail(publicId),
    queryFn: () => advertisementService.getMine(publicId),
    enabled: !!publicId,
  });
}

/** PATCH: only allowed by the backend while the advertisement is REJECTED. */
export function useUpdateMyAdvertisement(publicId: string) {
  const invalidate = useMyAdvertisementInvalidation();
  return useMutation<ManagedAdvertisementDto, unknown, UpdateAdvertisementDto>({
    mutationFn: (dto) => advertisementService.updateMine(publicId, dto),
    onSuccess: () => invalidate(publicId),
  });
}

/** POST /resubmit: REJECTED -> UNDER_REVIEW. */
export function useResubmitMyAdvertisement() {
  const invalidate = useMyAdvertisementInvalidation();
  return useMutation<ManagedAdvertisementDto, unknown, string>({
    mutationFn: (publicId) => advertisementService.resubmitMine(publicId),
    onSuccess: (ad) => invalidate(ad.publicId),
  });
}

/** POST /payment: only for LOST ads in PAYMENT_PENDING before the deadline. */
export function useInitiateLostPayment() {
  const invalidate = useMyAdvertisementInvalidation();
  return useMutation<PaymentResponse, unknown, { publicId: string; idempotencyKey: string }>({
    mutationFn: ({ publicId, idempotencyKey }) =>
      advertisementService.initiatePayment(publicId, idempotencyKey),
    onSuccess: (_, { publicId }) => invalidate(publicId),
  });
}

/** POST /resolve: PUBLISHED -> permanent deletion (owner marked it found). */
export function useResolveMyAdvertisement() {
  const invalidate = useMyAdvertisementInvalidation();
  return useMutation<void, unknown, { publicId: string; dto: ResolveAdvertisementDto }>({
    mutationFn: ({ publicId, dto }) => advertisementService.resolveMine(publicId, dto),
    onSuccess: (_, { publicId }) => invalidate(publicId),
  });
}

/** DELETE: owner cancels/closes and permanently deletes the advertisement. */
export function useDeleteMyAdvertisement() {
  const invalidate = useMyAdvertisementInvalidation();
  return useMutation<void, unknown, string>({
    mutationFn: (publicId) => advertisementService.deleteMine(publicId),
    onSuccess: (_, publicId) => invalidate(publicId),
  });
}
