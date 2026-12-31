"use client";

import Box from "@mui/material/Box";
import Skeleton from "@mui/material/Skeleton";
import PetsOutlinedIcon from "@mui/icons-material/PetsOutlined";
import { usePetPhotoUrl } from "../hooks/use-pets";

interface PetPhotoProps {
  petId: string;
  /** Shown when the pet has no photo (hasPhoto === false). */
  hasPhoto: boolean;
  /** Pixel size of the square frame. */
  size?: number;
}

/**
 * Renders a pet's profile photo from the short-lived presigned URL
 * (`GET /api/v1/pets/{id}/photo-url`). The streaming endpoint requires the
 * Authorization header, which a plain `<img>` cannot send, so the presigned
 * URL variant is used here.
 */
export default function PetPhoto({ petId, hasPhoto, size = 64 }: PetPhotoProps) {
  const { data: url, isLoading } = usePetPhotoUrl(petId, hasPhoto);

  if (!hasPhoto) {
    return (
      <Box
        sx={{
          width: size,
          height: size,
          borderRadius: "50%",
          bgcolor: "grey.200",
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
          color: "grey.600",
        }}
      >
        <PetsOutlinedIcon sx={{ fontSize: size / 2 }} />
      </Box>
    );
  }

  if (isLoading || !url) {
    return <Skeleton variant="circular" width={size} height={size} />;
  }

  return (
    <Box
      component="img"
      src={url}
      alt=""
      sx={{
        width: size,
        height: size,
        borderRadius: "50%",
        objectFit: "cover",
      }}
    />
  );
}