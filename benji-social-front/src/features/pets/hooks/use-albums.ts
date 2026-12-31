"use client";

import { useQuery } from "@tanstack/react-query";
import { albumsService } from "../api/albums.service";

export const albumQueryKeys = {
  all: ["albums"] as const,
  lists: () => [...albumQueryKeys.all, "list"] as const,
  list: (petId: string) => [...albumQueryKeys.lists(), petId] as const,
  detail: (petId: string, albumId: string) =>
    [...albumQueryKeys.all, "detail", petId, albumId] as const,
  photos: (petId: string, albumId: string) =>
    [...albumQueryKeys.all, "photos", petId, albumId] as const,
  photoUrl: (petId: string, albumId: string, photoId: string) =>
    [...albumQueryKeys.all, "photo-url", petId, albumId, photoId] as const,
};

/** All albums of one pet. */
export function useAlbums(petId: string) {
  return useQuery({
    queryKey: albumQueryKeys.list(petId),
    queryFn: () => albumsService.list(petId),
    enabled: !!petId,
  });
}

/** Photos inside one album. */
export function useAlbumPhotos(petId: string, albumId: string) {
  return useQuery({
    queryKey: albumQueryKeys.photos(petId, albumId),
    queryFn: () => albumsService.listPhotos(petId, albumId),
    enabled: !!petId && !!albumId,
  });
}

/** Presigned URL for one album photo, fetched on demand for the viewer. */
export function useAlbumPhotoUrl(petId: string, albumId: string, photoId: string) {
  return useQuery({
    queryKey: albumQueryKeys.photoUrl(petId, albumId, photoId),
    queryFn: () => albumsService.getPhotoUrl(petId, albumId, photoId),
    enabled: !!petId && !!albumId && !!photoId,
    staleTime: 5 * 60 * 1000,
  });
}