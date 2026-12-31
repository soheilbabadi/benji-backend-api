/**
 * Pet album DTOs mirroring the backend Swagger contract (`AlbumResponse`,
 * `CreateAlbumRequest`, `UpdateAlbumRequest`, `PhotoResponse`,
 * `SetCoverRequest`, `MovePhotoRequest`, `AccessUrlResponse`).
 */

export type AlbumMediaType = "PHOTO" | "VIDEO" | "DOCUMENT";

/** Album view returned by the album endpoints; no storage keys exposed. */
export interface AlbumDto {
  id: string;
  petId: string;
  petName: string;
  description: string | null;
  /** Cover photo id; null until a cover is set. */
  coverPhotoId: string | null;
  createdAt: string;
  updatedAt: string;
}

/** `POST /api/v1/pets/{petId}/albums` — name is required. */
export interface CreateAlbumDto {
  name: string;
  description?: string | null;
}

/** `PATCH /api/v1/pets/{petId}/albums/{albumId}` — null fields unchanged. */
export interface UpdateAlbumDto {
  name?: string | null;
  description?: string | null;
}

/** Media descriptor for one album photo; bytes come via the url endpoint. */
export interface AlbumPhotoDto {
  id: string;
  albumId: string;
  type: AlbumMediaType;
  contentType: string;
  size: number;
  width: number | null;
  height: number | null;
  createdAt: string;
}

/** `PUT .../cover` and `PUT .../move` request bodies. */
export interface SetCoverDto {
  photoId: string;
}

export interface MovePhotoDto {
  targetAlbumId: string;
}

/** `GET .../photos/{photoId}/url` response. */
export interface AlbumPhotoUrlDto {
  url: string;
}