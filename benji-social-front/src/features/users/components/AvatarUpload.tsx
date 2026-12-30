"use client";

import { useEffect, useRef, useState } from "react";
import Alert from "@mui/material/Alert";
import Avatar from "@mui/material/Avatar";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import CircularProgress from "@mui/material/CircularProgress";
import Typography from "@mui/material/Typography";
import CloudUploadOutlinedIcon from "@mui/icons-material/CloudUploadOutlined";
import {
  AVATAR_ACCEPT_ATTRIBUTE,
  AVATAR_MAX_BYTES,
  validateAvatarFile,
} from "../validation/avatar.schema";

interface AvatarUploadProps {
  /** Current persisted avatar URL (presigned), when the user already has one. */
  currentAvatarUrl?: string;
  /** Fallback text used for the avatar's alt attribute and letter avatar. */
  displayName: string;
  isUploading?: boolean;
  /** Error message from the last upload attempt, if any. */
  uploadError?: string | null;
  /** Uploads the file; resolves to true when the server accepted it. */
  onUpload: (file: File) => Promise<boolean>;
  /** Called when a new valid file is picked, so the caller can clear stale errors. */
  onFileSelected?: () => void;
}

function formatSize(bytes: number): string {
  if (bytes < 1024) return `${bytes} بایت`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(0)} کیلوبایت`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} مگابایت`;
}

/**
 * Profile picture picker: shows the current picture, previews the selected file
 * before upload, validates type/size locally (mirroring the backend limits) and
 * hands a validated file to the caller.
 */
export default function AvatarUpload({
  currentAvatarUrl,
  displayName,
  isUploading = false,
  uploadError = null,
  onUpload,
  onFileSelected,
}: AvatarUploadProps) {
  const inputRef = useRef<HTMLInputElement | null>(null);
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [validationError, setValidationError] = useState<string | null>(null);
  const previewUrlRef = useRef<string | null>(null);

  // The blob URL backing the preview must be revoked when it is replaced and
  // when the component unmounts, otherwise the picked image stays in memory.
  const replacePreview = (file: File | null) => {
    if (previewUrlRef.current) {
      URL.revokeObjectURL(previewUrlRef.current);
      previewUrlRef.current = null;
    }
    if (!file) {
      setPreviewUrl(null);
      return;
    }
    const objectUrl = URL.createObjectURL(file);
    previewUrlRef.current = objectUrl;
    setPreviewUrl(objectUrl);
  };

  useEffect(
    () => () => {
      if (previewUrlRef.current) {
        URL.revokeObjectURL(previewUrlRef.current);
      }
    },
    [],
  );

  // Once an upload succeeds, drop the local selection so the preview falls back
  // to the freshly persisted avatar URL.
  const handleUpload = async () => {
    if (!selectedFile) {
      return;
    }
    const succeeded = await onUpload(selectedFile);
    if (succeeded) {
      replacePreview(null);
      setSelectedFile(null);
      setValidationError(null);
    }
  };

  const handlePick = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0] ?? null;
    // Reset the input so picking the same file again still fires onChange.
    event.target.value = "";

    if (!file) {
      return;
    }

    const error = validateAvatarFile(file);
    if (error) {
      setValidationError(error);
      replacePreview(null);
      setSelectedFile(null);
      return;
    }

    setValidationError(null);
    replacePreview(file);
    setSelectedFile(file);
    onFileSelected?.();
  };

  const handleClear = () => {
    replacePreview(null);
    setSelectedFile(null);
    setValidationError(null);
  };

  const shownSrc = previewUrl ?? currentAvatarUrl;
  const errorMessage = validationError ?? uploadError;

  return (
    <Box sx={{ display: "flex", flexDirection: "column", gap: 2 }}>
      <Box sx={{ display: "flex", alignItems: "center", gap: 2.5 }}>
        <Box sx={{ position: "relative", display: "inline-flex" }}>
          <Avatar
            src={shownSrc}
            alt={displayName}
            sx={{ width: 96, height: 96, fontSize: 32 }}
          >
            {displayName.slice(0, 1)}
          </Avatar>
          {isUploading ? (
            <CircularProgress
              size={96}
              sx={{ position: "absolute", inset: 0 }}
              aria-label="در حال بارگذاری تصویر"
            />
          ) : null}
        </Box>

        <Box sx={{ display: "flex", flexDirection: "column", gap: 1 }}>
          <input
            ref={inputRef}
            type="file"
            accept={AVATAR_ACCEPT_ATTRIBUTE}
            onChange={handlePick}
            hidden
          />
          <Button
            variant="outlined"
            startIcon={<CloudUploadOutlinedIcon />}
            onClick={() => inputRef.current?.click()}
            disabled={isUploading}
          >
            انتخاب تصویر
          </Button>
          <Typography variant="caption" color="text.secondary">
            JPEG، PNG یا WebP — حداکثر {formatSize(AVATAR_MAX_BYTES)}
          </Typography>
        </Box>
      </Box>

      {selectedFile ? (
        <Box
          sx={{
            display: "flex",
            alignItems: "center",
            gap: 1.5,
            flexWrap: "wrap",
            p: 1.5,
            borderRadius: 1,
            border: "1px solid",
            borderColor: "divider",
          }}
        >
          <Typography variant="body2" sx={{ flexGrow: 1 }} noWrap>
            {selectedFile.name} — {formatSize(selectedFile.size)}
          </Typography>
          <Button
            variant="contained"
            size="small"
            onClick={handleUpload}
            loading={isUploading}
            disabled={isUploading}
          >
            بارگذاری تصویر
          </Button>
          <Button
            variant="text"
            size="small"
            onClick={handleClear}
            disabled={isUploading}
          >
            لغو
          </Button>
        </Box>
      ) : null}

      {errorMessage ? <Alert severity="error">{errorMessage}</Alert> : null}
    </Box>
  );
}
