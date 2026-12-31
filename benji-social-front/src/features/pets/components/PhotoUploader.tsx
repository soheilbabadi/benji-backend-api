"use client";

import { useRef, useState } from "react";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Typography from "@mui/material/Typography";
import CircularProgress from "@mui/material/CircularProgress";
import CloudUploadOutlinedIcon from "@mui/icons-material/CloudUploadOutlined";
import {
  ALBUM_PHOTO_ACCEPT_ATTRIBUTE,
  ALBUM_PHOTO_MAX_FILES,
  validateAlbumPhotoFiles,
} from "../validation/album.schema";

interface PhotoUploaderProps {
  /** Called with the validated files; the parent performs the upload. */
  onUpload: (files: File[]) => void;
  isUploading?: boolean;
  /** Error message from the last attempt, if any. */
  uploadError?: string | null;
}

/**
 * Multi-file photo picker for album uploads. Validates type/size/count
 * locally (mirroring the backend limits) and hands the batch to the caller.
 */
export default function PhotoUploader({
  onUpload,
  isUploading = false,
  uploadError = null,
}: PhotoUploaderProps) {
  const inputRef = useRef<HTMLInputElement | null>(null);
  const [validationError, setValidationError] = useState<string | null>(null);

  const handlePick = (event: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(event.target.files ?? []);
    // Reset the input so picking the same files again still fires onChange.
    event.target.value = "";

    if (files.length === 0) {
      return;
    }

    const error = validateAlbumPhotoFiles(files);
    if (error) {
      setValidationError(error);
      return;
    }

    setValidationError(null);
    onUpload(files);
  };

  const errorMessage = validationError ?? uploadError;

  return (
    <Box sx={{ display: "flex", flexDirection: "column", gap: 1 }}>
      <input
        ref={inputRef}
        type="file"
        accept={ALBUM_PHOTO_ACCEPT_ATTRIBUTE}
        onChange={handlePick}
        hidden
        multiple
      />
      <Button
        variant="outlined"
        startIcon={isUploading ? <CircularProgress size={18} /> : <CloudUploadOutlinedIcon />}
        onClick={() => inputRef.current?.click()}
        disabled={isUploading}
      >
        {isUploading ? "در حال بارگذاری…" : "افزودن تصویر"}
      </Button>
      <Typography variant="caption" color="text.secondary">
        JPEG، PNG یا WebP — حداکثر ۱۰ مگابایت برای هر تصویر، {ALBUM_PHOTO_MAX_FILES} تصویر در هر ارسال
      </Typography>
      {errorMessage ? (
        <Typography variant="caption" color="error">
          {errorMessage}
        </Typography>
      ) : null}
    </Box>
  );
}