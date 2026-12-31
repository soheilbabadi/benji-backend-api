"use client";

import { useEffect } from "react";
import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogTitle from "@mui/material/DialogTitle";
import Grid from "@mui/material/Grid";
import MenuItem from "@mui/material/MenuItem";
import TextField from "@mui/material/TextField";
import { useToast } from "@/lib/toast-provider";
import type { ManagedAdvertisementDto } from "../types/advertisement.types";
import {
  editAdvertisementSchema,
  type EditAdvertisementFormValues,
} from "../validation/advertisement.schema";
import {
  toEditAdvertisementFormValues,
  toUpdateAdvertisementDto,
} from "../lib/advertisement-mapper";
import { getAdvertisementErrorMessage } from "../lib/advertisement-errors";
import {
  CONTACT_METHOD_LABELS,
  LOCATION_PRECISION_LABELS,
  SEX_LABELS,
  normalizeDigits,
} from "../lib/format";
import { useUpdateMyAdvertisement } from "../hooks/use-my-advertisements";
import { AdvertisementDateTimeField } from "./AdvertisementDateFields";

interface EditAdvertisementDialogProps {
  advertisement: ManagedAdvertisementDto;
  open: boolean;
  onClose: () => void;
}

/**
 * Owner edit dialog, offered only while the advertisement is REJECTED (the
 * backend rejects PATCH in every other status). Type, pet link, species,
 * breed and status are immutable through PATCH and are not editable here.
 */
export default function EditAdvertisementDialog({
  advertisement,
  open,
  onClose,
}: EditAdvertisementDialogProps) {
  const { showToast } = useToast();
  const update = useUpdateMyAdvertisement(advertisement.publicId);

  const { control, handleSubmit, reset } = useForm<EditAdvertisementFormValues>({
    resolver: zodResolver(editAdvertisementSchema),
    defaultValues: toEditAdvertisementFormValues(advertisement),
  });

  useEffect(() => {
    if (open) {
      reset(toEditAdvertisementFormValues(advertisement));
    }
  }, [open, advertisement, reset]);

  const onSubmit = (values: EditAdvertisementFormValues) => {
    update.mutate(toUpdateAdvertisementDto(values), {
      onSuccess: () => {
        showToast("اطلاعات آگهی به‌روزرسانی شد.", "success");
        onClose();
      },
      onError: (error) => showToast(getAdvertisementErrorMessage(error), "error"),
    });
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="md" aria-labelledby="edit-ad-title">
      <DialogTitle id="edit-ad-title">ویرایش آگهی</DialogTitle>
      <DialogContent sx={{ pt: "8px !important" }}>
        {update.error ? (
          <Alert severity="error" sx={{ mb: 2 }}>
            {getAdvertisementErrorMessage(update.error)}
          </Alert>
        ) : null}

        <Box
          component="form"
          id="edit-advertisement-form"
          onSubmit={handleSubmit(onSubmit)}
          noValidate
          sx={{ pt: 1 }}
        >
          <Grid container spacing={2}>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="animalName"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="نام حیوان"
                    fullWidth
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="sex"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    select
                    label="جنسیت"
                    fullWidth
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                    slotProps={{ select: { displayEmpty: true }, inputLabel: { shrink: true } }}
                  >
                    {Object.entries(SEX_LABELS).map(([value, label]) => (
                      <MenuItem key={value} value={value}>
                        {label}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="color"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="رنگ"
                    fullWidth
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="incidentAt"
                control={control}
                render={({ field, fieldState }) => (
                  <AdvertisementDateTimeField
                    label={
                      advertisement.advertisementType === "LOST"
                        ? "تاریخ و ساعت گم‌شدن"
                        : "تاریخ و ساعت پیدا شدن"
                    }
                    value={field.value}
                    onChange={field.onChange}
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12 }}>
              <Controller
                name="description"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="توضیحات"
                    fullWidth
                    multiline
                    minRows={3}
                    required
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12 }}>
              <Controller
                name="distinguishingCharacteristics"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="ویژگی‌های متمایزکننده"
                    fullWidth
                    multiline
                    minRows={2}
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 4 }}>
              <Controller
                name="country"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="کشور"
                    fullWidth
                    required
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 4 }}>
              <Controller
                name="city"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="شهر"
                    fullWidth
                    required
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 4 }}>
              <Controller
                name="area"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="محله"
                    fullWidth
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 4 }}>
              <Controller
                name="locationPrecision"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    select
                    label="دقت موقعیت"
                    fullWidth
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                    slotProps={{ select: { displayEmpty: true }, inputLabel: { shrink: true } }}
                  >
                    {Object.entries(LOCATION_PRECISION_LABELS).map(([value, label]) => (
                      <MenuItem key={value} value={value}>
                        {label}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 4 }}>
              <Controller
                name="latitude"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="عرض جغرافیایی"
                    fullWidth
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                    onChange={(e) => field.onChange(normalizeDigits(e.target.value))}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 4 }}>
              <Controller
                name="longitude"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="طول جغرافیایی"
                    fullWidth
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                    onChange={(e) => field.onChange(normalizeDigits(e.target.value))}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="contactMethod"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    select
                    label="روش تماس"
                    fullWidth
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                    slotProps={{ select: { displayEmpty: true }, inputLabel: { shrink: true } }}
                  >
                    {Object.entries(CONTACT_METHOD_LABELS).map(([value, label]) => (
                      <MenuItem key={value} value={value}>
                        {label}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="contactPhoneE164"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="شماره تماس"
                    fullWidth
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message ?? "مثال: +989121234567"}
                    onChange={(e) => field.onChange(normalizeDigits(e.target.value))}
                  />
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="rewardAmountIrr"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="مبلغ جایزه (ریال)"
                    fullWidth
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                    onChange={(e) => field.onChange(normalizeDigits(e.target.value))}
                  />
                )}
              />
            </Grid>


          </Grid>
        </Box>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} color="inherit">
          انصراف
        </Button>
        <Button
          type="submit"
          form="edit-advertisement-form"
          variant="contained"
          loading={update.isPending}
        >
          ذخیره تغییرات
        </Button>
      </DialogActions>
    </Dialog>
  );
}
