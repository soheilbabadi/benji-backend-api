"use client";

import Box from "@mui/material/Box";
import Dialog from "@mui/material/Dialog";
import DialogContent from "@mui/material/DialogContent";
import IconButton from "@mui/material/IconButton";
import Typography from "@mui/material/Typography";
import CloseIcon from "@mui/icons-material/Close";
import { useAlbumPhotoUrl } from "../hooks/use-albums";
import type { AlbumPhotoDto } from "../types/album.types";

interface PhotoViewerDialogProps {
  petId: string;
  albumId: string;
  photo: AlbumPhotoDto | null;
  onClose: () => void;
}

/** Full-size viewer for one album photo, backed by its presigned URL. */
export default function PhotoViewerDialog({
  petId,
  albumId,
  photo,
  onClose,
}: PhotoViewerDialogProps) {
  const { data: url } = useAlbumPhotoUrl(petId, albumId, photo?.id ?? "");

  return (
    <Dialog open={!!photo} onClose={onClose} maxWidth="md" fullWidth>
      <DialogContent sx={{ p: 1, position: "relative" }}>
        <IconButton
          onClick={onClose}
          aria-label="بستن"
          sx={{ position: "absolute", top: 8, left: 8, zIndex: 1 }}
        >
          <CloseIcon />
        </IconButton>
        {url ? (
          <Box
            component="img"
            src={url}
            alt=""
            sx={{ width: "100%", maxHeight: "70vh", objectFit: "contain", display: "block" }}
          />
        ) : null}
        {photo ? (
          <Typography variant="caption" color="text.secondary" sx={{ display: "block", mt: 1, textAlign: "center" }}>
            {photo.width && photo.height ? `${photo.width}×${photo.height} — ` : ""}
            {Math.round(photo.size / 1024)} کیلوبایت
          </Typography>
        ) : null}
      </DialogContent>
    </Dialog>
  );
}