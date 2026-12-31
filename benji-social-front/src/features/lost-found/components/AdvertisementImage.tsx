"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import Skeleton from "@mui/material/Skeleton";
import ImageNotSupportedOutlinedIcon from "@mui/icons-material/ImageNotSupportedOutlined";
import { buildAdvertisementImageUrl } from "../lib/advertisement-images";

interface AdvertisementImageFrameProps {
  publicId: string;
  imageId: string;
  alt: string;
  eager: boolean;
}

/** Inner frame keyed by image id so its loading/broken state resets per image. */
function AdvertisementImageFrame({ publicId, imageId, alt, eager }: AdvertisementImageFrameProps) {
  const [loaded, setLoaded] = useState(false);
  const [broken, setBroken] = useState(false);

  if (broken) {
    return (
      <Box
        role="img"
        aria-label="تصویر در دسترس نیست"
        sx={{
          width: "100%",
          height: "100%",
          bgcolor: "grey.100",
          color: "grey.500",
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
        }}
      >
        <ImageNotSupportedOutlinedIcon fontSize="large" aria-hidden="true" />
      </Box>
    );
  }

  return (
    <>
      {!loaded ? (
        <Skeleton
          variant="rectangular"
          animation="wave"
          sx={{ position: "absolute", inset: 0, width: "100%", height: "100%" }}
        />
      ) : null}
      <Box
        component="img"
        src={buildAdvertisementImageUrl(publicId, imageId)}
        alt={alt}
        loading={eager ? "eager" : "lazy"}
        onLoad={() => setLoaded(true)}
        onError={() => setBroken(true)}
        sx={{
          display: "block",
          width: "100%",
          height: "100%",
          objectFit: "cover",
          opacity: loaded ? 1 : 0,
          transition: "opacity 0.2s ease",
        }}
      />
    </>
  );
}

interface AdvertisementImageProps {
  publicId: string;
  /** Null when the advertisement has no image. */
  imageId: string | null;
  alt: string;
  /** Height of the frame; defaults to filling the parent. */
  height?: number | string | { xs?: number | string; sm?: number | string; md?: number | string };
  /** Load immediately instead of lazy (used for a detail page's main image). */
  eager?: boolean;
}

/**
 * Renders one advertisement image from the backend's public image endpoint
 * (`GET /api/public/lost-found/ads/{publicId}/images/{imageId}`), which answers
 * a 302 to a short-lived presigned storage URL. Because the URL is temporary
 * and redirected, a plain `<img>` is used instead of `next/image` optimization.
 * Missing, loading and broken images render graceful placeholders.
 */
export default function AdvertisementImage({
  publicId,
  imageId,
  alt,
  height,
  eager = false,
}: AdvertisementImageProps) {
  if (!imageId) {
    return (
      <Box
        role="img"
        aria-label="بدون تصویر"
        sx={{
          width: "100%",
          height: height ?? "100%",
          minHeight: 160,
          bgcolor: "grey.100",
          color: "grey.500",
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
        }}
      >
        <ImageNotSupportedOutlinedIcon fontSize="large" aria-hidden="true" />
      </Box>
    );
  }

  return (
    <Box
      sx={{
        position: "relative",
        width: "100%",
        height: height ?? "100%",
        overflow: "hidden",
        bgcolor: "grey.100",
      }}
    >
      <AdvertisementImageFrame
        key={`${publicId}:${imageId}`}
        publicId={publicId}
        imageId={imageId}
        alt={alt}
        eager={eager}
      />
    </Box>
  );
}
