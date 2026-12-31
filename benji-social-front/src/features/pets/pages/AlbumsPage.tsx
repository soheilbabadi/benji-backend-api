"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Grid from "@mui/material/Grid";
import Typography from "@mui/material/Typography";
import Alert from "@mui/material/Alert";
import Skeleton from "@mui/material/Skeleton";
import AddPhotoAlternateOutlinedIcon from "@mui/icons-material/AddPhotoAlternateOutlined";
import ArrowForwardIcon from "@mui/icons-material/ArrowForward";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogTitle from "@mui/material/DialogTitle";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import { useToast } from "@/lib/toast-provider";
import { useAlbums } from "../hooks/use-albums";
import {
  useCreateAlbum,
  useDeleteAlbum,
  useUpdateAlbum,
} from "../hooks/use-album-mutations";
import { getPetApiErrorMessage } from "../lib/pet-errors";
import type { AlbumFormValues } from "../validation/album.schema";
import type { AlbumDto } from "../types/album.types";
import AlbumCard from "../components/AlbumCard";
import AlbumFormDialog from "../components/AlbumFormDialog";

interface AlbumsPageProps {
  petId: string;
}

/** "My Albums" page: the pet's albums with create/edit/delete actions. */
export default function AlbumsPage({ petId }: AlbumsPageProps) {
  const { showToast } = useToast();
  const { data: albums, isLoading, error } = useAlbums(petId);
  const createAlbum = useCreateAlbum(petId);
  const [formOpen, setFormOpen] = useState(false);
  const [editingAlbum, setEditingAlbum] = useState<AlbumDto | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<AlbumDto | null>(null);
  const updateAlbum = useUpdateAlbum(petId, editingAlbum?.id ?? "");
  const deleteAlbum = useDeleteAlbum(petId);

  const openCreate = () => {
    setEditingAlbum(null);
    setFormOpen(true);
  };

  const openEdit = (album: AlbumDto) => {
    setEditingAlbum(album);
    setFormOpen(true);
  };

  const handleSubmit = (values: AlbumFormValues) => {
    const payload = {
      name: values.name,
      description: values.description || null,
    };
    if (editingAlbum) {
      updateAlbum.mutate(payload, {
        onSuccess: () => {
          showToast("آلبوم به‌روزرسانی شد.", "success");
          setFormOpen(false);
        },
        onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
      });
    } else {
      createAlbum.mutate(payload, {
        onSuccess: () => {
          showToast("آلبوم ساخته شد.", "success");
          setFormOpen(false);
        },
        onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
      });
    }
  };

  const confirmDelete = () => {
    if (!deleteTarget) {
      return;
    }
    deleteAlbum.mutate(deleteTarget.id, {
      onSuccess: () => {
        showToast("آلبوم و تصاویر آن حذف شدند.", "success");
        setDeleteTarget(null);
      },
      onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
    });
  };

  return (
    <Box>
      <Box sx={{ display: "flex", alignItems: "center", justifyContent: "space-between", mb: 3, flexWrap: "wrap", gap: 2 }}>
        <Box>
          <Box sx={{ mb: 1 }}>
            <Box
              component={AppLink}
              href={ROUTES.pets}
              sx={{ display: "inline-flex", alignItems: "center", gap: 0.5, fontSize: "0.875rem", color: "text.secondary" }}
            >
              <ArrowForwardIcon fontSize="small" />
              حیوانات من
            </Box>
          </Box>
          <Typography variant="h5" component="h1" sx={{ fontWeight: 700 }}>
            آلبوم‌های من
          </Typography>
        </Box>
        <Button
          variant="contained"
          startIcon={<AddPhotoAlternateOutlinedIcon />}
          onClick={openCreate}
        >
          آلبوم جدید
        </Button>
      </Box>

      {isLoading ? (
        <Grid container spacing={2}>
          {[0, 1, 2].map((i) => (
            <Grid key={i} size={{ xs: 12, sm: 6, md: 4 }}>
              <Skeleton variant="rounded" height={110} />
            </Grid>
          ))}
        </Grid>
      ) : error ? (
        <Alert severity="error">{getPetApiErrorMessage(error)}</Alert>
      ) : (albums ?? []).length === 0 ? (
        <Box sx={{ textAlign: "center", py: 8 }}>
          <Typography variant="h6" sx={{ mb: 1 }}>
            هنوز آلبومی نساخته‌اید
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
            با ساختن آلبوم، عکس‌های حیوان خانگی‌تان را دسته‌بندی کنید.
          </Typography>
          <Button variant="contained" onClick={openCreate}>
            ساخت اولین آلبوم
          </Button>
        </Box>
      ) : (
        <Grid container spacing={2}>
          {(albums ?? []).map((album) => (
            <Grid key={album.id} size={{ xs: 12, sm: 6, md: 4 }}>
              <AlbumCard
                petId={petId}
                album={album}
                onEdit={openEdit}
                onDelete={setDeleteTarget}
              />
            </Grid>
          ))}
        </Grid>
      )}

      <AlbumFormDialog
        open={formOpen}
        petId={petId}
        album={editingAlbum}
        isSubmitting={createAlbum.isPending || updateAlbum.isPending}
        submitError={
          createAlbum.error
            ? getPetApiErrorMessage(createAlbum.error)
            : updateAlbum.error
              ? getPetApiErrorMessage(updateAlbum.error)
              : null
        }
        onSubmit={handleSubmit}
        onClose={() => setFormOpen(false)}
      />

      <Dialog
        open={!!deleteTarget}
        onClose={() => setDeleteTarget(null)}
        maxWidth="xs"
        fullWidth
      >
        <DialogTitle>حذف آلبوم</DialogTitle>
        <DialogContent>
          <Typography>
            آلبوم «{deleteTarget?.petName}» و همه تصاویر آن حذف شوند؟ این عملیات
            قابل بازگشت نیست.
          </Typography>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteTarget(null)} color="inherit">
            انصراف
          </Button>
          <Button
            onClick={confirmDelete}
            color="error"
            variant="contained"
            loading={deleteAlbum.isPending}
          >
            حذف
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}