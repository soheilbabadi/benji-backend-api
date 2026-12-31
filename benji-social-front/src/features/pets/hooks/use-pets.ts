"use client";

import { useQuery } from "@tanstack/react-query";
import { petsService } from "../api/pets.service";
import type { PetSpecies } from "../types/pet.types";

export const petQueryKeys = {
  all: ["pets"] as const,
  lists: () => [...petQueryKeys.all, "list"] as const,
  list: (includeArchived: boolean) =>
    [...petQueryKeys.lists(), { includeArchived }] as const,
  detail: (petId: string) => [...petQueryKeys.all, "detail", petId] as const,
  breeds: (species: PetSpecies) => [...petQueryKeys.all, "breeds", species] as const,
};

/** The owner's pets; archived/deceased/lost/found/rehomed opt-in. */
export function usePets(includeArchived = false) {
  return useQuery({
    queryKey: petQueryKeys.list(includeArchived),
    queryFn: () => petsService.list(includeArchived),
  });
}

/** Full profile of one owned pet. */
export function usePet(petId: string) {
  return useQuery({
    queryKey: petQueryKeys.detail(petId),
    queryFn: () => petsService.get(petId),
    enabled: !!petId,
  });
}

/** Breed catalog for a species, used by the breed selector. */
export function useBreeds(species: PetSpecies) {
  return useQuery({
    queryKey: petQueryKeys.breeds(species),
    queryFn: () => petsService.breeds(species),
    enabled: !!species,
    staleTime: 60 * 60 * 1000,
  });
}

/** Presigned URL for a pet photo variant; fetched on demand for the viewer. */
export function usePetPhotoUrl(petId: string, enabled = true) {
  return useQuery({
    queryKey: [...petQueryKeys.detail(petId), "photo-url"],
    queryFn: () => petsService.getPhotoUrl(petId),
    enabled: enabled && !!petId,
    staleTime: 5 * 60 * 1000,
  });
}