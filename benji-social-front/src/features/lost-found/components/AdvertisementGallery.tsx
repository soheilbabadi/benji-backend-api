"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import ButtonBase from "@mui/material/ButtonBase";
import Typography from "@mui/material/Typography";
import type { AdvertisementImageDto } from "../types/advertisement.types";
import AdvertisementImage from "./AdvertisementImage";

interface AdvertisementGalleryProps {
  publicId: string;
  images: AdvertisementImageDto[];
  alt: string;
}

/**
 * Detail-page gallery for an advertisement's images. The first (lowest
 * sort order) image is selected by default; thumbnails switch the main view.
 * Missing images render a single placeholder frame.
 */
export default function AdvertisementGallery({ publicId, images, alt }: AdvertisementGalleryProps) {
  const sorted = [...images].sort((a, b) => a.sortOrder - b.sortOrder);
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const selectedImage =
    sorted.find((image) => image.imageId === selectedId) ?? sorted[0] ?? null;

  if (sorted.length === 0) {
    return (
      <Box sx={{ borderRadius: 2, overflow: "hidden" }}>
        <AdvertisementImage
          publicId={publicId}
          imageId={null}
          alt={alt}
          height={{ xs: 220, md: 360 }}
        />
      </Box>
    );
  }

  return (
    <Box>
      <Box sx={{ borderRadius: 2, overflow: "hidden", border: "1px solid", borderColor: "divider" }}>
        <AdvertisementImage
          publicId={publicId}
          imageId={selectedImage?.imageId ?? null}
          alt={alt}
          height={{ xs: 220, sm: 320, md: 420 }}
          eager
        />
      </Box>

      {sorted.length > 1 ? (
        <Box sx={{ display: "flex", gap: 1, mt: 1.5, flexWrap: "wrap", alignItems: "center" }}>
          {sorted.map((image, index) => {
            const selected = image.imageId === selectedImage?.imageId;
            return (
              <ButtonBase
                key={image.imageId}
                type="button"
                aria-label={`تصویر ${index + 1}`}
                aria-pressed={selected}
                onClick={() => setSelectedId(image.imageId)}
                sx={{
                  width: 88,
                  height: 68,
                  borderRadius: 1.5,
                  overflow: "hidden",
                  border: "2px solid",
                  borderColor: selected ? "primary.main" : "divider",
                  p: 0,
                }}
              >
                <AdvertisementImage
                  publicId={publicId}
                  imageId={image.imageId}
                  alt={`تصویر ${index + 1} ${alt}`}
                />
              </ButtonBase>
            );
          })}
          <Typography variant="caption" color="text.secondary">
            {sorted.length} تصویر
          </Typography>
        </Box>
      ) : null}
    </Box>
  );
}
