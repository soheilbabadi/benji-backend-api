"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import Alert from "@mui/material/Alert";
import Button from "@mui/material/Button";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogContentText from "@mui/material/DialogContentText";
import DialogTitle from "@mui/material/DialogTitle";
import TextField from "@mui/material/TextField";
import { useToast } from "@/lib/toast-provider";
import type { ManagedAdvertisementDto } from "../types/advertisement.types";
import {
  resolveAdvertisementSchema,
  type ResolveAdvertisementFormValues,
} from "../validation/advertisement.schema";
import { getAdvertisementErrorMessage } from "../lib/advertisement-errors";
import { useResolveMyAdvertisement } from "../hooks/use-my-advertisements";

interface ResolveAdvertisementDialogProps {
  advertisement: ManagedAdvertisementDto;
  open: boolean;
  onClose: () => void;
  onResolved: () => void;
}

/**
 * Resolves a PUBLISHED advertisement: the backend permanently removes the
 * advertisement and its advertisement-specific data (`POST /resolve`).
 */
export default function ResolveAdvertisementDialog({
  advertisement,
  open,
  onClose,
  onResolved,
}: ResolveAdvertisementDialogProps) {
  const { showToast } = useToast();
  const resolve = useResolveMyAdvertisement();
  const { control, handleSubmit, reset } = useForm<ResolveAdvertisementFormValues>({
    resolver: zodResolver(resolveAdvertisementSchema),
    defaultValues: { note: "" },
  });

  const onSubmit = (values: ResolveAdvertisementFormValues) => {
    resolve.mutate(
      { publicId: advertisement.publicId, dto: { note: values.note?.trim() || undefined } },
      {
        onSuccess: () => {
          showToast("آگهی بسته شد و از فهرست آگهی‌ها حذف گردید.", "success");
          reset({ note: "" });
          onResolved();
        },
        onError: (error) => showToast(getAdvertisementErrorMessage(error), "error"),
      },
    );
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm" aria-labelledby="resolve-ad-title">
      <DialogTitle id="resolve-ad-title">
        {advertisement.advertisementType === "LOST"
          ? "آگهی پیدا شد؟ بستن آگهی"
          : "آگهی تحویل داده شد؟ بستن آگهی"}
      </DialogTitle>
      <DialogContent>
        <DialogContentText sx={{ mb: 2 }}>
          با بستن آگهی، آگهی و اطلاعات مرتبط با آن به‌طور کامل و برگشت‌ناپذیر حذف می‌شود.
        </DialogContentText>
        {resolve.error ? (
          <Alert severity="error" sx={{ mb: 2 }}>
            {getAdvertisementErrorMessage(resolve.error)}
          </Alert>
        ) : null}
        <Controller
          name="note"
          control={control}
          render={({ field, fieldState }) => (
            <TextField
              {...field}
              label="یادداشت (اختیاری)"
              fullWidth
              multiline
              minRows={2}
              error={!!fieldState.error}
              helperText={fieldState.error?.message}
            />
          )}
        />
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} color="inherit">
          انصراف
        </Button>
        <Button
          variant="contained"
          color="success"
          loading={resolve.isPending}
          onClick={handleSubmit(onSubmit)}
        >
          بستن و حذف آگهی
        </Button>
      </DialogActions>
    </Dialog>
  );
}
