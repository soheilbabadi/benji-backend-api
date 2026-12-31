import apiClient from "@/lib/axios";
import type {
  BreedDto,
  CreatePetDto,
  PetDto,
  PetPhotoUrlDto,
  PetSpecies,
  PetSummaryDto,
  UpdateBasicInfoDto,
  UpdateBehaviorDto,
  UpdateIdentificationDto,
  UpdateNutritionDto,
  UpdatePetDto,
  UpdatePhysicalDto,
} from "../types/pet.types";
import { PETS_ENDPOINTS } from "./pets.endpoints";

export const petsService = {
  list: async (includeArchived = false): Promise<PetSummaryDto[]> => {
    const response = await apiClient.get<PetSummaryDto[]>(PETS_ENDPOINTS.list, {
      params: { includeArchived },
    });
    return response.data;
  },

  get: async (petId: string): Promise<PetDto> => {
    const response = await apiClient.get<PetDto>(PETS_ENDPOINTS.detail(petId));
    return response.data;
  },

  create: async (dto: CreatePetDto): Promise<PetDto> => {
    const response = await apiClient.post<PetDto>(PETS_ENDPOINTS.create, dto);
    return response.data;
  },

  update: async (petId: string, dto: UpdatePetDto): Promise<PetDto> => {
    const response = await apiClient.patch<PetDto>(
      PETS_ENDPOINTS.update(petId),
      dto,
    );
    return response.data;
  },

  archive: async (petId: string): Promise<void> => {
    await apiClient.delete(PETS_ENDPOINTS.archive(petId));
  },

  restore: async (petId: string): Promise<PetDto> => {
    const response = await apiClient.post<PetDto>(
      PETS_ENDPOINTS.restore(petId),
    );
    return response.data;
  },

  markDeceased: async (petId: string): Promise<PetDto> => {
    const response = await apiClient.post<PetDto>(
      PETS_ENDPOINTS.markDeceased(petId),
    );
    return response.data;
  },

  markLost: async (petId: string): Promise<PetDto> => {
    const response = await apiClient.post<PetDto>(PETS_ENDPOINTS.markLost(petId));
    return response.data;
  },

  markFound: async (petId: string): Promise<PetDto> => {
    const response = await apiClient.post<PetDto>(PETS_ENDPOINTS.markFound(petId));
    return response.data;
  },

  markRecovered: async (petId: string): Promise<PetDto> => {
    const response = await apiClient.post<PetDto>(
      PETS_ENDPOINTS.markRecovered(petId),
    );
    return response.data;
  },

  markRehomed: async (petId: string): Promise<PetDto> => {
    const response = await apiClient.post<PetDto>(
      PETS_ENDPOINTS.markRehomed(petId),
    );
    return response.data;
  },

  updateBasicInfo: async (petId: string, dto: UpdateBasicInfoDto): Promise<PetDto> => {
    const response = await apiClient.patch<PetDto>(
      PETS_ENDPOINTS.updateBasicInfo(petId),
      dto,
    );
    return response.data;
  },

  updatePhysical: async (petId: string, dto: UpdatePhysicalDto): Promise<PetDto> => {
    const response = await apiClient.patch<PetDto>(
      PETS_ENDPOINTS.updatePhysical(petId),
      dto,
    );
    return response.data;
  },

  updateIdentification: async (
    petId: string,
    dto: UpdateIdentificationDto,
  ): Promise<PetDto> => {
    const response = await apiClient.patch<PetDto>(
      PETS_ENDPOINTS.updateIdentification(petId),
      dto,
    );
    return response.data;
  },

  updateBehavior: async (petId: string, dto: UpdateBehaviorDto): Promise<PetDto> => {
    const response = await apiClient.patch<PetDto>(
      PETS_ENDPOINTS.updateBehavior(petId),
      dto,
    );
    return response.data;
  },

  updateNutrition: async (petId: string, dto: UpdateNutritionDto): Promise<PetDto> => {
    const response = await apiClient.patch<PetDto>(
      PETS_ENDPOINTS.updateNutrition(petId),
      dto,
    );
    return response.data;
  },

  /**
   * Uploads or replaces the pet's profile photo. The backend expects
   * `multipart/form-data` with a single `file` field; the multipart content
   * type is set explicitly because the shared Axios instance defaults to
   * application/json.
   */
  uploadPhoto: async (petId: string, file: File): Promise<void> => {
    const formData = new FormData();
    formData.append("file", file);
    await apiClient.put(PETS_ENDPOINTS.uploadPhoto(petId), formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
  },

  /** Short-lived presigned URL for the requested photo variant. */
  getPhotoUrl: async (
    petId: string,
    size: "original" | "standard" | "thumb" = "standard",
  ): Promise<string> => {
    const response = await apiClient.get<PetPhotoUrlDto>(
      PETS_ENDPOINTS.photoUrl(petId, size),
    );
    return response.data.url;
  },

  deletePhoto: async (petId: string): Promise<void> => {
    await apiClient.delete(PETS_ENDPOINTS.deletePhoto(petId));
  },

  breeds: async (species: PetSpecies): Promise<BreedDto[]> => {
    const response = await apiClient.get<BreedDto[]>(PETS_ENDPOINTS.breeds, {
      params: { species },
    });
    return response.data;
  },
};