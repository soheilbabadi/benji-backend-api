"use client";

import Box from "@mui/material/Box";
import Card from "@mui/material/Card";
import CardActionArea from "@mui/material/CardActionArea";
import IconButton from "@mui/material/IconButton";
import Skeleton from "@mui/material/Skeleton";
import Typography from "@mui/material/Typography";
import DeleteOutlinedIcon from "@mui/icons-material/DeleteOutlined";
import StarsOutlinedIcon from "@mui/icons-material/StarsOutlined";
import DriveFileMoveOutlinedIcon from "@mui/icons-material/DriveFileMoveOutlined";
import { useAlbumPhotoUrl } from "../hooks/use-albums";
import type { AlbumPhotoDto } from "../types/album.types";

interface AlbumPhotoCardProps {
  petId: string;
  albumId: string;
  photo: AlbumPhotoDto;
  /** True when this photo is the album's current cover. */
  isCover: boolean;
  onDelete: (photoId: string) => void;
  onSetCover: (photoId: string) => void;
  onMove: (photoId: string) => void;
  onOpen: (photo: AlbumPhotoDto) => void;
}

/** One photo tile: presigned image, cover badge, move/delete/set-cover actions. */
export default function AlbumPhotoCard({
  petId,
  albumId,
  photo,
  isCover,
  onDelete,
  onSetCover,
  onMove,
  onOpen,
}: AlbumPhotoCardProps) {
  const { data: url, isLoading } = useAlbumPhotoUrl(petId, albumId, photo.id);

  return (
    <Card elevation={0} sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2, position: "relative" }}>
      <CardActionArea onClick={() => onOpen(photo)} sx={{ display: "block" }}>
        {isLoading || !url ? (
          <Skeleton variant="rectangular" sx={{ width: "100%", height: 160 }} />
        ) : (
          <Box
            component="img"
            src={url}
            alt=""
            loading="lazy"
            sx={{ width: "100%", height: 160, objectFit: "cover", display: "block" }}
          />
        )}
      </CardActionArea>
      {isCover ? (
        <Box
          sx={{
            position: "absolute",
            top: 8,
            right: 8,
            bgcolor: "primary.main",
            color: "primary.contrastText",
            borderRadius: 1,
            px: 1,
            py: 0.25,
            display: "flex",
            alignItems: "center",
            gap: 0.5,
          }}
        >
          <StarsOutlinedIcon sx={{ fontSize: 14 }} />
          <Typography variant="caption">جلد</Typography>
        </Box>
      ) : null}
      <Box sx={{ position: "absolute", top: 4, left: 4, display: "flex" }}>
        <IconButton
          aria-label="انتقال به آلبوم دیگر"
          size="small"
          onClick={() => onMove(photo.id)}
          sx={{ bgcolor: "background.paper", "&:hover": { bgcolor: "grey.100" } }}
        >
          <DriveFileMoveOutlinedIcon fontSize="small" />
        </IconButton>
        <IconButton
          aria-label="تنظیم به‌عنوان جلد آلبوم"
          size="small"
          onClick={() => onSetCover(photo.id)}
          sx={{ bgcolor: "background.paper", "&:hover": { bgcolor: "grey.100" } }}
        >
          <StarsOutlinedIcon fontSize="small" />
        </IconButton>
        <IconButton
          aria-label="حذف تصویر"
          size="small"
          color="error"
          onClick={() => onDelete(photo.id)}
          sx={{ bgcolor: "background.paper", "&:hover": { bgcolor: "grey.100" } }}
        >
          <DeleteOutlinedIcon fontSize="small" />
        </IconButton>
      </Box>
    </Card>
  );
}