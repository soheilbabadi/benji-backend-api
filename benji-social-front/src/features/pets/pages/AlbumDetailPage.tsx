"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Grid from "@mui/material/Grid";
import Typography from "@mui/material/Typography";
import Alert from "@mui/material/Alert";
import Skeleton from "@mui/material/Skeleton";
import ArrowForwardIcon from "@mui/icons-material/ArrowForward";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import { useToast } from "@/lib/toast-provider";
import { useAlbums, useAlbumPhotos } from "../hooks/use-albums";
import {
  useDeleteAlbumPhoto,
  useMoveAlbumPhoto,
  useSetAlbumCover,
  useUploadAlbumPhotos,
} from "../hooks/use-album-mutations";
import { getPetApiErrorMessage } from "../lib/pet-errors";
import type { AlbumPhotoDto } from "../types/album.types";
import AlbumPhotoCard from "../components/AlbumPhotoCard";
import PhotoUploader from "../components/PhotoUploader";
import PhotoViewerDialog from "../components/PhotoViewerDialog";
import MovePhotoDialog from "../components/MovePhotoDialog";

interface AlbumDetailPageProps {
  petId: string;
  albumId: string;
}

/** One album's photo grid: upload, view, delete, set cover, move. */
export default function AlbumDetailPage({ petId, albumId }: AlbumDetailPageProps) {
  const { showToast } = useToast();
  const { data: albums } = useAlbums(petId);
  const { data: photos, isLoading, error } = useAlbumPhotos(petId, albumId);
  const uploadPhotos = useUploadAlbumPhotos(petId, albumId);
  const deletePhoto = useDeleteAlbumPhoto(petId, albumId);
  const setCover = useSetAlbumCover(petId, albumId);
  const movePhoto = useMoveAlbumPhoto(petId, albumId);

  const [viewingPhoto, setViewingPhoto] = useState<AlbumPhotoDto | null>(null);
  const [movingPhotoId, setMovingPhotoId] = useState<string | null>(null);

  const album = (albums ?? []).find((item) => item.id === albumId);

  const handleUpload = (files: File[]) => {
    uploadPhotos.mutate(files, {
      onSuccess: () => showToast("تصاویر بارگذاری شدند.", "success"),
      onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
    });
  };

  const handleDelete = (photoId: string) => {
    deletePhoto.mutate(photoId, {
      onSuccess: () => showToast("تصویر حذف شد.", "success"),
      onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
    });
  };

  const handleSetCover = (photoId: string) => {
    setCover.mutate({ photoId }, {
      onSuccess: () => showToast("تصویر به‌عنوان جلد آلبوم تنظیم شد.", "success"),
      onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
    });
  };

  const handleMove = (targetAlbumId: string) => {
    if (!movingPhotoId) {
      return;
    }
    movePhoto.mutate(
      { photoId: movingPhotoId, targetAlbumId },
      {
        onSuccess: () => {
          showToast("تصویر منتقل شد.", "success");
          setMovingPhotoId(null);
        },
        onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
      },
    );
  };

  return (
    <Box>
      <Box sx={{ mb: 3 }}>
        <Box sx={{ mb: 1 }}>
          <Box
            component={AppLink}
            href={`${ROUTES.pets}/${petId}/albums`}
            sx={{ display: "inline-flex", alignItems: "center", gap: 0.5, fontSize: "0.875rem", color: "text.secondary" }}
          >
            <ArrowForwardIcon fontSize="small" />
            آلبوم‌ها
          </Box>
        </Box>
        <Typography variant="h5" component="h1" sx={{ fontWeight: 700 }}>
          {album?.petName || "آلبوم"}
        </Typography>
        {album?.description ? (
          <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5 }}>
            {album.description}
          </Typography>
        ) : null}
      </Box>

      <Box sx={{ mb: 3 }}>
        <PhotoUploader
          onUpload={handleUpload}
          isUploading={uploadPhotos.isPending}
          uploadError={uploadPhotos.error ? getPetApiErrorMessage(uploadPhotos.error) : null}
        />
      </Box>

      {isLoading ? (
        <Grid container spacing={2}>
          {[0, 1, 2, 3].map((i) => (
            <Grid key={i} size={{ xs: 6, sm: 4, md: 3 }}>
              <Skeleton variant="rounded" height={160} />
            </Grid>
          ))}
        </Grid>
      ) : error ? (
        <Alert severity="error">{getPetApiErrorMessage(error)}</Alert>
      ) : (photos ?? []).length === 0 ? (
        <Box sx={{ textAlign: "center", py: 8 }}>
          <Typography variant="h6" sx={{ mb: 1 }}>
            این آلبوم خالی است
          </Typography>
          <Typography variant="body2" color="text.secondary">
            با «افزودن تصویر» اولین عکس را بارگذاری کنید.
          </Typography>
        </Box>
      ) : (
        <Grid container spacing={2}>
          {(photos ?? []).map((photo) => (
            <Grid key={photo.id} size={{ xs: 6, sm: 4, md: 3 }}>
              <AlbumPhotoCard
                petId={petId}
                albumId={albumId}
                photo={photo}
                isCover={album?.coverPhotoId === photo.id}
                onDelete={handleDelete}
                onSetCover={handleSetCover}
                onMove={setMovingPhotoId}
                onOpen={setViewingPhoto}
              />
            </Grid>
          ))}
        </Grid>
      )}

      <PhotoViewerDialog
        petId={petId}
        albumId={albumId}
        photo={viewingPhoto}
        onClose={() => setViewingPhoto(null)}
      />

      <MovePhotoDialog
        petId={petId}
        currentAlbumId={albumId}
        photoId={movingPhotoId}
        isMoving={movePhoto.isPending}
        onMove={handleMove}
        onClose={() => setMovingPhotoId(null)}
      />
    </Box>
  );
}