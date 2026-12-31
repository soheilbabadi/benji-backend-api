import apiClient from "@/lib/axios";
import type { PageDto } from "@/types/api.types";
import type {
  ContactRevealResponse,
  ManagedAdvertisementDto,
  MyAdvertisementListParams,
  PaymentResponse,
  PublicAdvertisementDto,
  PublicAdvertisementListParams,
  ResolveAdvertisementDto,
  UpdateAdvertisementDto,
} from "../types/advertisement.types";
import { LOST_FOUND_ENDPOINTS } from "./advertisement.endpoints";

export const advertisementService = {
  listPublic: async (
    params: PublicAdvertisementListParams,
  ): Promise<PageDto<PublicAdvertisementDto>> => {
    const response = await apiClient.get<PageDto<PublicAdvertisementDto>>(
      LOST_FOUND_ENDPOINTS.listPublicAds,
      { params },
    );
    return response.data;
  },

  getPublic: async (publicId: string): Promise<PublicAdvertisementDto> => {
    const response = await apiClient.get<PublicAdvertisementDto>(
      LOST_FOUND_ENDPOINTS.getPublicAd(publicId),
    );
    return response.data;
  },

  revealContact: async (publicId: string): Promise<ContactRevealResponse> => {
    const response = await apiClient.post<ContactRevealResponse>(
      LOST_FOUND_ENDPOINTS.revealContact(publicId),
    );
    return response.data;
  },

  listMine: async (
    params: MyAdvertisementListParams,
  ): Promise<PageDto<ManagedAdvertisementDto>> => {
    const response = await apiClient.get<PageDto<ManagedAdvertisementDto>>(
      LOST_FOUND_ENDPOINTS.listMyAds,
      { params },
    );
    return response.data;
  },

  getMine: async (publicId: string): Promise<ManagedAdvertisementDto> => {
    const response = await apiClient.get<ManagedAdvertisementDto>(
      LOST_FOUND_ENDPOINTS.getMyAd(publicId),
    );
    return response.data;
  },

  updateMine: async (
    publicId: string,
    dto: UpdateAdvertisementDto,
  ): Promise<ManagedAdvertisementDto> => {
    const response = await apiClient.patch<ManagedAdvertisementDto>(
      LOST_FOUND_ENDPOINTS.updateMyAd(publicId),
      dto,
    );
    return response.data;
  },

  resubmitMine: async (publicId: string): Promise<ManagedAdvertisementDto> => {
    const response = await apiClient.post<ManagedAdvertisementDto>(
      LOST_FOUND_ENDPOINTS.resubmitMyAd(publicId),
    );
    return response.data;
  },

  initiatePayment: async (
    publicId: string,
    idempotencyKey: string,
  ): Promise<PaymentResponse> => {
    const response = await apiClient.post<PaymentResponse>(
      LOST_FOUND_ENDPOINTS.initiatePayment(publicId),
      undefined,
      { params: { idempotencyKey } },
    );
    return response.data;
  },

  resolveMine: async (publicId: string, dto: ResolveAdvertisementDto): Promise<void> => {
    await apiClient.post<void>(LOST_FOUND_ENDPOINTS.resolveMyAd(publicId), dto);
  },

  deleteMine: async (publicId: string): Promise<void> => {
    await apiClient.delete<void>(LOST_FOUND_ENDPOINTS.deleteMyAd(publicId));
  },
};
