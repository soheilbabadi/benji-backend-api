"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { petsService } from "../api/pets.service";
import type {
  CreatePetDto,
  PetDto,
  UpdateBasicInfoDto,
  UpdateBehaviorDto,
  UpdateIdentificationDto,
  UpdateNutritionDto,
  UpdatePetDto,
  UpdatePhysicalDto,
} from "../types/pet.types";
import { petQueryKeys } from "./use-pets";

/**
 * Invalidates every list and the touched pet's detail cache after a
 * successful mutation so the UI reflects the change immediately.
 */
function usePetInvalidation() {
  const queryClient = useQueryClient();
  return (petId?: string) => {
    queryClient.invalidateQueries({ queryKey: petQueryKeys.lists() });
    if (petId) {
      queryClient.invalidateQueries({ queryKey: petQueryKeys.detail(petId) });
    }
  };
}

export function useCreatePet() {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, CreatePetDto>({
    mutationFn: (dto) => petsService.create(dto),
    onSuccess: () => invalidate(),
  });
}

export function useUpdatePet(petId: string) {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, UpdatePetDto>({
    mutationFn: (dto) => petsService.update(petId, dto),
    onSuccess: () => invalidate(petId),
  });
}

export function useUpdateBasicInfo(petId: string) {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, UpdateBasicInfoDto>({
    mutationFn: (dto) => petsService.updateBasicInfo(petId, dto),
    onSuccess: () => invalidate(petId),
  });
}

export function useUpdatePhysical(petId: string) {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, UpdatePhysicalDto>({
    mutationFn: (dto) => petsService.updatePhysical(petId, dto),
    onSuccess: () => invalidate(petId),
  });
}

export function useUpdateIdentification(petId: string) {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, UpdateIdentificationDto>({
    mutationFn: (dto) => petsService.updateIdentification(petId, dto),
    onSuccess: () => invalidate(petId),
  });
}

export function useUpdateBehavior(petId: string) {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, UpdateBehaviorDto>({
    mutationFn: (dto) => petsService.updateBehavior(petId, dto),
    onSuccess: () => invalidate(petId),
  });
}

export function useUpdateNutrition(petId: string) {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, UpdateNutritionDto>({
    mutationFn: (dto) => petsService.updateNutrition(petId, dto),
    onSuccess: () => invalidate(petId),
  });
}

export function useArchivePet() {
  const invalidate = usePetInvalidation();
  return useMutation<void, unknown, string>({
    mutationFn: (petId) => petsService.archive(petId),
    onSuccess: () => invalidate(),
  });
}

export function useRestorePet() {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, string>({
    mutationFn: (petId) => petsService.restore(petId),
    onSuccess: (pet) => invalidate(pet.id),
  });
}

export function useMarkDeceased() {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, string>({
    mutationFn: (petId) => petsService.markDeceased(petId),
    onSuccess: (pet) => invalidate(pet.id),
  });
}

export function useMarkLost() {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, string>({
    mutationFn: (petId) => petsService.markLost(petId),
    onSuccess: (pet) => invalidate(pet.id),
  });
}

export function useMarkFound() {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, string>({
    mutationFn: (petId) => petsService.markFound(petId),
    onSuccess: (pet) => invalidate(pet.id),
  });
}

export function useMarkRecovered() {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, string>({
    mutationFn: (petId) => petsService.markRecovered(petId),
    onSuccess: (pet) => invalidate(pet.id),
  });
}

export function useMarkRehomed() {
  const invalidate = usePetInvalidation();
  return useMutation<PetDto, unknown, string>({
    mutationFn: (petId) => petsService.markRehomed(petId),
    onSuccess: (pet) => invalidate(pet.id),
  });
}

export function useUploadPetPhoto(petId: string) {
  const invalidate = usePetInvalidation();
  return useMutation<void, unknown, File>({
    mutationFn: (file) => petsService.uploadPhoto(petId, file),
    onSuccess: () => invalidate(petId),
  });
}

export function useDeletePetPhoto(petId: string) {
  const invalidate = usePetInvalidation();
  return useMutation<void, unknown, void>({
    mutationFn: () => petsService.deletePhoto(petId),
    onSuccess: () => invalidate(petId),
  });
}