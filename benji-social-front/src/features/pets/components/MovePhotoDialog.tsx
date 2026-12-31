"use client";

import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogTitle from "@mui/material/DialogTitle";
import TextField from "@mui/material/TextField";
import MenuItem from "@mui/material/MenuItem";
import { useAlbums } from "../hooks/use-albums";
import type { AlbumDto } from "../types/album.types";

interface MovePhotoDialogProps {
  petId: string;
  /** The album the photo currently lives in; excluded from the options. */
  currentAlbumId: string;
  photoId: string | null;
  isMoving?: boolean;
  onMove: (targetAlbumId: string) => void;
  onClose: () => void;
}

/** Chooses a destination album when moving a photo between albums. */
export default function MovePhotoDialog({
  petId,
  currentAlbumId,
  photoId,
  isMoving = false,
  onMove,
  onClose,
}: MovePhotoDialogProps) {
  const { data: albums } = useAlbums(petId);
  const targets = (albums ?? []).filter((album) => album.id !== currentAlbumId);

  return (
    <Dialog open={!!photoId} onClose={onClose} fullWidth maxWidth="xs">
      <DialogTitle>انتقال تصویر به آلبوم دیگر</DialogTitle>
      <DialogContent sx={{ pt: "8px !important" }}>
        {targets.length === 0 ? (
          <Box sx={{ py: 2 }}>
            <TextField
              fullWidth
              disabled
              helperText="آلبوم دیگری برای این حیوان وجود ندارد."
            />
          </Box>
        ) : (
          <TextField
            select
            fullWidth
            label="آلبوم مقصد"
            defaultValue={targets[0]?.id ?? ""}
            onChange={(event) => onMove(event.target.value)}
            disabled={isMoving}
          >
            {targets.map((album: AlbumDto) => (
              <MenuItem key={album.id} value={album.id}>
                {album.petName || "آلبوم"}
              </MenuItem>
            ))}
          </TextField>
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} color="inherit">
          انصراف
        </Button>
      </DialogActions>
    </Dialog>
  );
}