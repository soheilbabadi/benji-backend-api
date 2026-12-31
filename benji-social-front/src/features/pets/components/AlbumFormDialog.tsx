"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogTitle from "@mui/material/DialogTitle";
import TextField from "@mui/material/TextField";
import Typography from "@mui/material/Typography";
import {
  albumFormSchema,
  emptyAlbumFormValues,
  type AlbumFormValues,
} from "../validation/album.schema";
import { usePets } from "../hooks/use-pets";
import type { AlbumDto } from "../types/album.types";

interface AlbumFormDialogProps {
  open: boolean;
  /** The pet the album belongs to; shown as a selectable list in the dialog. */
  petId: string;
  /** When set, the dialog edits this album; otherwise it creates a new one. */
  album?: AlbumDto | null;
  isSubmitting?: boolean;
  submitError?: string | null;
  onSubmit: (values: AlbumFormValues) => void;
  onClose: () => void;
}

/**
 * Create/edit album dialog. Mirrors the backend contract: name is required
 * (1–100 chars), description is optional (max 500). The pet's albums are
 * listed so the owner can see what already exists before adding another.
 */
export default function AlbumFormDialog({
  open,
  petId,
  album,
  isSubmitting = false,
  submitError = null,
  onSubmit,
  onClose,
}: AlbumFormDialogProps) {
  const { data: pets } = usePets();
  const pet = (pets ?? []).find((item) => item.id === petId);

  const {
    control,
    handleSubmit,
    formState: { isSubmitSuccessful },
  } = useForm<AlbumFormValues>({
    resolver: zodResolver(albumFormSchema),
    defaultValues: album
      ? { name: album.petName ?? "", description: album.description ?? "" }
      : emptyAlbumFormValues,
    values: album
      ? { name: album.petName ?? "", description: album.description ?? "" }
      : emptyAlbumFormValues,
  });

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="xs">
      <DialogTitle>{album ? "ویرایش آلبوم" : "افزودن آلبوم"}</DialogTitle>
      <DialogContent sx={{ pt: "8px !important" }}>
        {pet ? (
          <Box sx={{ mb: 2 }}>
            <Typography variant="caption" color="text.secondary" sx={{ mb: 0.5, display: "block" }}>
              حیوان:
            </Typography>
            <Typography variant="body2" sx={{ fontWeight: 600 }}>
              {pet.name}
            </Typography>
          </Box>
        ) : null}
        {submitError ? (
          <Box sx={{ mb: 2 }}>
            <TextField fullWidth disabled error helperText={submitError} />
          </Box>
        ) : null}
        <Box
          component="form"
          id="album-form"
          onSubmit={handleSubmit(onSubmit)}
          noValidate
          sx={{ display: "flex", flexDirection: "column", gap: 2, pt: 1 }}
        >
          <Controller
            name="name"
            control={control}
            render={({ field, fieldState }) => (
              <TextField
                {...field}
                label="نام آلبوم"
                fullWidth
                required
                error={!!fieldState.error}
                helperText={fieldState.error?.message}
              />
            )}
          />
          <Controller
            name="description"
            control={control}
            render={({ field, fieldState }) => (
              <TextField
                {...field}
                label="توضیح (اختیاری)"
                fullWidth
                multiline
                minRows={2}
                error={!!fieldState.error}
                helperText={fieldState.error?.message}
              />
            )}
          />
        </Box>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} color="inherit">
          انصراف
        </Button>
        <Button
          type="submit"
          form="album-form"
          variant="contained"
          loading={isSubmitting || isSubmitSuccessful}
        >
          {album ? "ذخیره" : "افزودن"}
        </Button>
      </DialogActions>
    </Dialog>
  );
}