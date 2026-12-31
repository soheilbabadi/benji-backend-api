import apiClient from "@/lib/axios";
import type {
  AlbumDto,
  AlbumPhotoDto,
  AlbumPhotoUrlDto,
  CreateAlbumDto,
  MovePhotoDto,
  SetCoverDto,
  UpdateAlbumDto,
} from "../types/album.types";
import { ALBUM_ENDPOINTS } from "./albums.endpoints";

export const albumsService = {
  list: async (petId: string): Promise<AlbumDto[]> => {
    const response = await apiClient.get<AlbumDto[]>(
      ALBUM_ENDPOINTS.list(petId),
    );
    return response.data;
  },

  get: async (petId: string, albumId: string): Promise<AlbumDto> => {
    const response = await apiClient.get<AlbumDto>(
      ALBUM_ENDPOINTS.detail(petId, albumId),
    );
    return response.data;
  },

  create: async (petId: string, dto: CreateAlbumDto): Promise<AlbumDto> => {
    const response = await apiClient.post<AlbumDto>(
      ALBUM_ENDPOINTS.create(petId),
      dto,
    );
    return response.data;
  },

  update: async (
    petId: string,
    albumId: string,
    dto: UpdateAlbumDto,
  ): Promise<AlbumDto> => {
    const response = await apiClient.patch<AlbumDto>(
      ALBUM_ENDPOINTS.update(petId, albumId),
      dto,
    );
    return response.data;
  },

  delete: async (petId: string, albumId: string): Promise<void> => {
    await apiClient.delete(ALBUM_ENDPOINTS.delete(petId, albumId));
  },

  setCover: async (
    petId: string,
    albumId: string,
    dto: SetCoverDto,
  ): Promise<AlbumDto> => {
    const response = await apiClient.put<AlbumDto>(
      ALBUM_ENDPOINTS.setCover(petId, albumId),
      dto,
    );
    return response.data;
  },

  listPhotos: async (petId: string, albumId: string): Promise<AlbumPhotoDto[]> => {
    const response = await apiClient.get<AlbumPhotoDto[]>(
      ALBUM_ENDPOINTS.listPhotos(petId, albumId),
    );
    return response.data;
  },

  /**
   * Uploads one or more photos to an album. The backend expects a multipart
   * `files` part (array of binaries); the multipart content type is set
   * explicitly because the shared Axios instance defaults to application/json.
   */
  uploadPhotos: async (
    petId: string,
    albumId: string,
    files: File[],
  ): Promise<AlbumPhotoDto[]> => {
    const formData = new FormData();
    files.forEach((file) => formData.append("files", file));
    const response = await apiClient.post<AlbumPhotoDto[]>(
      ALBUM_ENDPOINTS.uploadPhotos(petId, albumId),
      formData,
      { headers: { "Content-Type": "multipart/form-data" } },
    );
    return response.data;
  },

  deletePhoto: async (
    petId: string,
    albumId: string,
    photoId: string,
  ): Promise<void> => {
    await apiClient.delete(
      ALBUM_ENDPOINTS.deletePhoto(petId, albumId, photoId),
    );
  },

  movePhoto: async (
    petId: string,
    albumId: string,
    photoId: string,
    dto: MovePhotoDto,
  ): Promise<AlbumPhotoDto> => {
    const response = await apiClient.put<AlbumPhotoDto>(
      ALBUM_ENDPOINTS.movePhoto(petId, albumId, photoId),
      dto,
    );
    return response.data;
  },

  /** Short-lived presigned URL for one album photo. */
  getPhotoUrl: async (
    petId: string,
    albumId: string,
    photoId: string,
  ): Promise<string> => {
    const response = await apiClient.get<AlbumPhotoUrlDto>(
      ALBUM_ENDPOINTS.photoUrl(petId, albumId, photoId),
    );
    return response.data.url;
  },
};