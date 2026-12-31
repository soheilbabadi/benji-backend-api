"use client";

import Alert from "@mui/material/Alert";
import Button from "@mui/material/Button";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogContentText from "@mui/material/DialogContentText";
import DialogTitle from "@mui/material/DialogTitle";
import { useToast } from "@/lib/toast-provider";
import type { ManagedAdvertisementDto } from "../types/advertisement.types";
import { getAdvertisementErrorMessage } from "../lib/advertisement-errors";
import { useDeleteMyAdvertisement } from "../hooks/use-my-advertisements";

interface DeleteAdvertisementDialogProps {
  advertisement: ManagedAdvertisementDto;
  open: boolean;
  onClose: () => void;
  onDeleted: () => void;
}

/**
 * Owner close/cancel confirmation (`DELETE /api/v1/lost-found/ads/{publicId}`).
 * The backend permanently deletes the advertisement and its related data.
 */
export default function DeleteAdvertisementDialog({
  advertisement,
  open,
  onClose,
  onDeleted,
}: DeleteAdvertisementDialogProps) {
  const { showToast } = useToast();
  const remove = useDeleteMyAdvertisement();

  const handleDelete = () => {
    remove.mutate(advertisement.publicId, {
      onSuccess: () => {
        showToast("آگهی حذف شد.", "success");
        onDeleted();
      },
      onError: (error) => showToast(getAdvertisementErrorMessage(error), "error"),
    });
  };

  return (
    <Dialog open={open} onClose={onClose} aria-labelledby="delete-ad-title">
      <DialogTitle id="delete-ad-title">حذف آگهی</DialogTitle>
      <DialogContent>
        <DialogContentText>
          آیا از حذف این آگهی مطمئن هستید؟ این عمل قابل بازگشت نیست و آگهی به‌طور کامل حذف می‌شود.
        </DialogContentText>
        {remove.error ? (
          <Alert severity="error" sx={{ mt: 2 }}>
            {getAdvertisementErrorMessage(remove.error)}
          </Alert>
        ) : null}
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} color="inherit">
          انصراف
        </Button>
        <Button color="error" variant="contained" loading={remove.isPending} onClick={handleDelete}>
          حذف آگهی
        </Button>
      </DialogActions>
    </Dialog>
  );
}
