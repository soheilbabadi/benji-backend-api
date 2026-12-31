"use client";

import Box from "@mui/material/Box";
import Card from "@mui/material/Card";
import CardActionArea from "@mui/material/CardActionArea";
import CardContent from "@mui/material/CardContent";
import IconButton from "@mui/material/IconButton";
import Typography from "@mui/material/Typography";
import EditOutlinedIcon from "@mui/icons-material/EditOutlined";
import DeleteOutlinedIcon from "@mui/icons-material/DeleteOutlined";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import type { AlbumDto } from "../types/album.types";

interface AlbumCardProps {
  petId: string;
  album: AlbumDto;
  onEdit: (album: AlbumDto) => void;
  onDelete: (album: AlbumDto) => void;
}

/** Album tile for the pet's album list; links to the album's photo grid. */
export default function AlbumCard({ petId, album, onEdit, onDelete }: AlbumCardProps) {
  return (
    <Card elevation={0} sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2, position: "relative" }}>
      <CardActionArea
        component={AppLink}
        href={`${ROUTES.pets}/${petId}/albums/${album.id}`}
      >
        <CardContent sx={{ p: 2.5 }}>
          <Typography variant="subtitle1" sx={{ fontWeight: 700 }} noWrap>
            {album.petName ? album.petName : "آلبوم"}
          </Typography>
          {album.description ? (
            <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5 }} noWrap>
              {album.description}
            </Typography>
          ) : null}
        </CardContent>
      </CardActionArea>
      <Box sx={{ position: "absolute", top: 4, left: 4, display: "flex" }}>
        <IconButton
          aria-label="ویرایش آلبوم"
          size="small"
          onClick={() => onEdit(album)}
        >
          <EditOutlinedIcon fontSize="small" />
        </IconButton>
        <IconButton
          aria-label="حذف آلبوم"
          size="small"
          color="error"
          onClick={() => onDelete(album)}
        >
          <DeleteOutlinedIcon fontSize="small" />
        </IconButton>
      </Box>
    </Card>
  );
}