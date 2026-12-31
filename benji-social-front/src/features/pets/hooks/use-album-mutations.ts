"use client";

import { useMutation, useQueryClient } from "@tanstack/react-query";
import { albumsService } from "../api/albums.service";
import type {
  AlbumDto,
  AlbumPhotoDto,
  CreateAlbumDto,
  MovePhotoDto,
  SetCoverDto,
  UpdateAlbumDto,
} from "../types/album.types";
import { albumQueryKeys } from "./use-albums";

/**
 * Invalidates the album lists and the touched album's detail/photo caches so
 * the UI reflects the change immediately.
 */
function useAlbumInvalidation() {
  const queryClient = useQueryClient();
  return (petId: string, albumId?: string) => {
    queryClient.invalidateQueries({ queryKey: albumQueryKeys.lists() });
    if (albumId) {
      queryClient.invalidateQueries({
        queryKey: albumQueryKeys.detail(petId, albumId),
      });
      queryClient.invalidateQueries({
        queryKey: albumQueryKeys.photos(petId, albumId),
      });
    }
  };
}

export function useCreateAlbum(petId: string) {
  const invalidate = useAlbumInvalidation();
  return useMutation<AlbumDto, unknown, CreateAlbumDto>({
    mutationFn: (dto) => albumsService.create(petId, dto),
    onSuccess: () => invalidate(petId),
  });
}

export function useUpdateAlbum(petId: string, albumId: string) {
  const invalidate = useAlbumInvalidation();
  return useMutation<AlbumDto, unknown, UpdateAlbumDto>({
    mutationFn: (dto) => albumsService.update(petId, albumId, dto),
    onSuccess: () => invalidate(petId, albumId),
  });
}

export function useDeleteAlbum(petId: string) {
  const invalidate = useAlbumInvalidation();
  return useMutation<void, unknown, string>({
    mutationFn: (albumId) => albumsService.delete(petId, albumId),
    onSuccess: () => invalidate(petId),
  });
}

export function useSetAlbumCover(petId: string, albumId: string) {
  const invalidate = useAlbumInvalidation();
  return useMutation<AlbumDto, unknown, SetCoverDto>({
    mutationFn: (dto) => albumsService.setCover(petId, albumId, dto),
    onSuccess: () => invalidate(petId, albumId),
  });
}

export function useUploadAlbumPhotos(petId: string, albumId: string) {
  const invalidate = useAlbumInvalidation();
  return useMutation<AlbumPhotoDto[], unknown, File[]>({
    mutationFn: (files) => albumsService.uploadPhotos(petId, albumId, files),
    onSuccess: () => invalidate(petId, albumId),
  });
}

export function useDeleteAlbumPhoto(petId: string, albumId: string) {
  const invalidate = useAlbumInvalidation();
  return useMutation<void, unknown, string>({
    mutationFn: (photoId) => albumsService.deletePhoto(petId, albumId, photoId),
    onSuccess: () => invalidate(petId, albumId),
  });
}

export function useMoveAlbumPhoto(petId: string, albumId: string) {
  const invalidate = useAlbumInvalidation();
  return useMutation<AlbumPhotoDto, unknown, { photoId: string } & MovePhotoDto>({
    mutationFn: ({ photoId, ...dto }) =>
      albumsService.movePhoto(petId, albumId, photoId, dto),
    onSuccess: () => {
      invalidate(petId);
      invalidate(petId, albumId);
    },
  });
}