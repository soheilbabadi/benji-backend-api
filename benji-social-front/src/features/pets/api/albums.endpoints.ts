export const ALBUM_ENDPOINTS = {
  list: (petId: string) => `/api/v1/pets/${petId}/albums`,
  create: (petId: string) => `/api/v1/pets/${petId}/albums`,
  detail: (petId: string, albumId: string) =>
    `/api/v1/pets/${petId}/albums/${albumId}`,
  update: (petId: string, albumId: string) =>
    `/api/v1/pets/${petId}/albums/${albumId}`,
  delete: (petId: string, albumId: string) =>
    `/api/v1/pets/${petId}/albums/${albumId}`,
  setCover: (petId: string, albumId: string) =>
    `/api/v1/pets/${petId}/albums/${albumId}/cover`,
  listPhotos: (petId: string, albumId: string) =>
    `/api/v1/pets/${petId}/albums/${albumId}/photos`,
  uploadPhotos: (petId: string, albumId: string) =>
    `/api/v1/pets/${petId}/albums/${albumId}/photos`,
  deletePhoto: (petId: string, albumId: string, photoId: string) =>
    `/api/v1/pets/${petId}/albums/${albumId}/photos/${photoId}`,
  movePhoto: (petId: string, albumId: string, photoId: string) =>
    `/api/v1/pets/${petId}/albums/${albumId}/photos/${photoId}/move`,
  photoUrl: (petId: string, albumId: string, photoId: string) =>
    `/api/v1/pets/${petId}/albums/${albumId}/photos/${photoId}/url`,
} as const;