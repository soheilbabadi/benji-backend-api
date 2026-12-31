"use client";

import { useState } from "react";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import EditIcon from "@mui/icons-material/Edit";
import Chip from "@mui/material/Chip";
import CircularProgress from "@mui/material/CircularProgress";
import Divider from "@mui/material/Divider";
import Grid from "@mui/material/Grid";
import IconButton from "@mui/material/IconButton";
import Paper from "@mui/material/Paper";
import Typography from "@mui/material/Typography";
import Alert from "@mui/material/Alert";
import PhotoCameraOutlinedIcon from "@mui/icons-material/PhotoCameraOutlined";
import DeleteOutlinedIcon from "@mui/icons-material/DeleteOutlined";
import { usePet } from "../hooks/use-pets";
import {
  useArchivePet,
  useDeletePetPhoto,
  useMarkDeceased,
  useMarkFound,
  useMarkLost,
  useMarkRecovered,
  useMarkRehomed,
  useRestorePet,
  useUploadPetPhoto,
} from "../hooks/use-pet-mutations";
import { useToast } from "@/lib/toast-provider";
import { getPetApiErrorMessage } from "../lib/pet-errors";
import EditSectionDialog from "./EditSectionDialog";
import {
  ACQUISITION_METHOD_LABELS,
  ACTIVITY_LEVEL_LABELS,
  BODY_SIZE_LABELS,
  COAT_LENGTH_LABELS,
  FOOD_TYPE_LABELS,
  SEX_LABELS,
  SPECIES_LABELS,
  STATUS_LABELS,
  formatAge,
  formatDateString,
  formatWeightKg,
} from "../lib/pet-format";
import type { PetDto } from "../types/pet.types";
import PetPhoto from "./PetPhoto";

interface PetProfileViewProps {
  petId: string;
}

/** Renders a "label: value" row, hiding the value when unset. */
function Field({ label, value }: { label: string; value: string }) {
  if (!value || value === "—") {
    return null;
  }
  return (
    <Grid size={{ xs: 12, sm: 6 }}>
      <Typography variant="caption" color="text.secondary" sx={{ display: "block" }}>
        {label}
      </Typography>
      <Typography variant="body2">{value}</Typography>
    </Grid>
  );
}

type EditableSection =
  | "basic-info"
  | "physical"
  | "behavior"
  | "identification"
  | "nutrition";

/** Full pet profile: photo, sections, and lifecycle actions. */
export default function PetProfileView({ petId }: PetProfileViewProps) {
  const { showToast } = useToast();
  const [editingSection, setEditingSection] = useState<EditableSection | null>(null);
  const { data: pet, isLoading, error } = usePet(petId);
  const uploadPhoto = useUploadPetPhoto(petId);
  const deletePhoto = useDeletePetPhoto(petId);
  const archive = useArchivePet();
  const restore = useRestorePet();
  const markDeceased = useMarkDeceased();
  const markLost = useMarkLost();
  const markFound = useMarkFound();
  const markRecovered = useMarkRecovered();
  const markRehomed = useMarkRehomed();

  if (isLoading) {
    return (
      <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
        <CircularProgress aria-label="در حال بارگذاری پروفایل حیوان" />
      </Box>
    );
  }

  if (error || !pet) {
    return <Alert severity="error">{getPetApiErrorMessage(error)}</Alert>;
  }

  const onPickPhoto = async (file: File | undefined) => {
    if (!file) {
      return;
    }
    uploadPhoto.mutate(file, {
      onSuccess: () => showToast("عکس حیوان به‌روزرسانی شد.", "success"),
      onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
    });
  };

  return (
    <Box>
      <Box sx={{ display: "flex", alignItems: "center", gap: 2, mb: 3, flexWrap: "wrap" }}>
        <PetPhoto petId={pet.id} hasPhoto={pet.hasPhoto} size={96} />
        <Box sx={{ flex: 1, minWidth: 200 }}>
          <Typography variant="h5" sx={{ fontWeight: 700 }}>
            {pet.name}
          </Typography>
          <Typography variant="body2" color="text.secondary">
            {SPECIES_LABELS[pet.species]}
            {pet.breedName ? ` — ${pet.breedName}` : ""}
          </Typography>
          <Chip
            label={STATUS_LABELS[pet.status]}
            size="small"
            color={pet.status === "ACTIVE" ? "success" : "default"}
            variant="outlined"
            sx={{ mt: 1 }}
          />
        </Box>
        <Box sx={{ display: "flex", gap: 1 }}>
          <input
            id="pet-photo-input"
            type="file"
            accept="image/jpeg,image/png,image/webp"
            hidden
            onChange={(e) => {
              void onPickPhoto(e.target.files?.[0]);
              e.target.value = "";
            }}
          />
          <Button
            variant="outlined"
            startIcon={<PhotoCameraOutlinedIcon />}
            component="label"
            htmlFor="pet-photo-input"
            loading={uploadPhoto.isPending}
          >
            {pet.hasPhoto ? "تغییر عکس" : "افزودن عکس"}
          </Button>
          {pet.hasPhoto ? (
            <IconButton
              aria-label="حذف عکس حیوان"
              color="error"
              disabled={deletePhoto.isPending}
              onClick={() =>
                deletePhoto.mutate(undefined, {
                  onSuccess: () => showToast("عکس حیوان حذف شد.", "success"),
                  onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
                })
              }
            >
              <DeleteOutlinedIcon />
            </IconButton>
          ) : null}
        </Box>
      </Box>

      <Grid container spacing={2}>
        <Grid size={{ xs: 12, md: 6 }}>
          <Paper elevation={0} sx={{ p: 3, border: "1px solid", borderColor: "divider", borderRadius: 2, height: "100%" }}>
            <Box sx={{ display: "flex", alignItems: "center", justifyContent: "space-between", mb: 2 }}>
              <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>
                اطلاعات پایه
              </Typography>
              <IconButton
                aria-label="ویرایش اطلاعات پایه"
                size="small"
                onClick={() => setEditingSection("basic-info")}
              >
                <EditIcon fontSize="small" />
              </IconButton>
            </Box>
            <Grid container spacing={1.5}>
              <Field label="جنسیت" value={pet.sex ? SEX_LABELS[pet.sex] : "—"} />
              <Field label="تاریخ تولد" value={formatDateString(pet.dateOfBirth)} />
              <Field label="سن" value={formatAge(pet.age)} />
              <Field label="رنگ" value={pet.color ?? "—"} />
              <Field label="رنگ مو" value={pet.coatColor ?? "—"} />
              <Field label="شهر" value={pet.city ?? "—"} />
              <Field label="عقیم‌شده" value={pet.neutered == null ? "—" : pet.neutered ? "بله" : "خیر"} />
              <Field label="تاریخ دریافت" value={formatDateString(pet.acquisitionDate)} />
              <Field
                label="روش دریافت"
                value={pet.acquisitionMethod ? ACQUISITION_METHOD_LABELS[pet.acquisitionMethod] : "—"}
              />
              <Field label="درباره حیوان" value={pet.bio ?? "—"} />
            </Grid>
          </Paper>
        </Grid>

        <Grid size={{ xs: 12, md: 6 }}>
          <Paper elevation={0} sx={{ p: 3, border: "1px solid", borderColor: "divider", borderRadius: 2, height: "100%" }}>
            <Box sx={{ display: "flex", alignItems: "center", justifyContent: "space-between", mb: 2 }}>
              <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>
                ویژگی‌های جسمی
              </Typography>
              <IconButton
                aria-label="ویرایش ویژگی‌های جسمی"
                size="small"
                onClick={() => setEditingSection("physical")}
              >
                <EditIcon fontSize="small" />
              </IconButton>
            </Box>
            <Grid container spacing={1.5}>
              <Field label="وزن فعلی" value={formatWeightKg(pet.currentWeightKg)} />
              <Field label="قد (سانتی‌متر)" value={pet.heightCm == null ? "—" : `${pet.heightCm}`} />
              <Field label="اندازه بدن" value={pet.bodySize ? BODY_SIZE_LABELS[pet.bodySize] : "—"} />
              <Field label="طول مو" value={pet.coatLength ? COAT_LENGTH_LABELS[pet.coatLength] : "—"} />
              <Field label="رنگ چشم" value={pet.eyeColor ?? "—"} />
              <Field label="توضیح جسمی" value={pet.physicalDescription ?? "—"} />
            </Grid>
          </Paper>
        </Grid>

        <Grid size={{ xs: 12, md: 6 }}>
          <Paper elevation={0} sx={{ p: 3, border: "1px solid", borderColor: "divider", borderRadius: 2, height: "100%" }}>
            <Box sx={{ display: "flex", alignItems: "center", justifyContent: "space-between", mb: 2 }}>
              <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>
                شناسنامه
              </Typography>
              <IconButton
                aria-label="ویرایش شناسنامه"
                size="small"
                onClick={() => setEditingSection("identification")}
              >
                <EditIcon fontSize="small" />
              </IconButton>
            </Box>
            <Grid container spacing={1.5}>
              <Field label="شناسنامه میکروچپ" value={pet.microchipNumber ?? "—"} />
              <Field label="برچسب شناسایی" value={pet.identificationTag ?? "—"} />
              <Field label="شماره ثبت" value={pet.registrationNumber ?? "—"} />
              <Field label="مجوز شهری" value={pet.cityLicenseNumber ?? "—"} />
            </Grid>
          </Paper>
        </Grid>

        <Grid size={{ xs: 12, md: 6 }}>
          <Paper elevation={0} sx={{ p: 3, border: "1px solid", borderColor: "divider", borderRadius: 2, height: "100%" }}>
            <Box sx={{ display: "flex", alignItems: "center", justifyContent: "space-between", mb: 2 }}>
              <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>
                رفتار و سبک زندگی
              </Typography>
              <IconButton
                aria-label="ویرایش رفتار و سبک زندگی"
                size="small"
                onClick={() => setEditingSection("behavior")}
              >
                <EditIcon fontSize="small" />
              </IconButton>
            </Box>
            <Grid container spacing={1.5}>
              <Field
                label="سطح فعالیت"
                value={pet.activityLevel ? ACTIVITY_LEVEL_LABELS[pet.activityLevel] : "—"}
              />
              <Field label="رفتار اجتماعی" value={pet.socialBehavior ?? "—"} />
              <Field
                label="سازگاری با کودکان"
                value={pet.goodWithChildren == null ? "—" : pet.goodWithChildren ? "بله" : "خیر"}
              />
              <Field
                label="سازگاری با حیوانات دیگر"
                value={pet.goodWithOtherPets == null ? "—" : pet.goodWithOtherPets ? "بله" : "خیر"}
              />
              <Field label="یادداشت رفتاری" value={pet.behavioralNotes ?? "—"} />
            </Grid>
            {pet.temperament.length > 0 ? (
              <Box sx={{ mt: 1.5, display: "flex", gap: 1, flexWrap: "wrap" }}>
                {pet.temperament.map((tag) => (
                  <Chip key={tag} label={tag} size="small" variant="outlined" />
                ))}
              </Box>
            ) : null}
          </Paper>
        </Grid>

        <Grid size={{ xs: 12 }}>
          <Paper elevation={0} sx={{ p: 3, border: "1px solid", borderColor: "divider", borderRadius: 2 }}>
            <Box sx={{ display: "flex", alignItems: "center", justifyContent: "space-between", mb: 2 }}>
              <Typography variant="subtitle1" sx={{ fontWeight: 700 }}>
                تغذیه
              </Typography>
              <IconButton
                aria-label="ویرایش تغذیه"
                size="small"
                onClick={() => setEditingSection("nutrition")}
              >
                <EditIcon fontSize="small" />
              </IconButton>
            </Box>
            <Grid container spacing={1.5}>
              <Field label="نوع رژیم" value={pet.dietType ?? "—"} />
              <Field label="نوع غذا" value={pet.foodType ? FOOD_TYPE_LABELS[pet.foodType] : "—"} />
              <Field label="برند غذا" value={pet.foodBrand ?? "—"} />
              <Field
                label="تعداد وعده در روز"
                value={pet.dailyMealCount == null ? "—" : `${pet.dailyMealCount}`}
              />
              <Field
                label="مقدار غذا در روز (گرم)"
                value={pet.dailyFoodAmountGrams == null ? "—" : `${pet.dailyFoodAmountGrams}`}
              />
              <Field label="محدودیت‌های غذایی" value={pet.dietaryRestrictions ?? "—"} />
            </Grid>
          </Paper>
        </Grid>
      </Grid>

      {editingSection ? (
        <EditSectionDialog
          section={editingSection}
          pet={pet}
          open={editingSection !== null}
          onClose={() => setEditingSection(null)}
        />
      ) : null}

      <Divider sx={{ my: 3 }} />

      <Box sx={{ display: "flex", gap: 1, flexWrap: "wrap" }}>
        {pet.status === "ACTIVE" ? (
          <Button
            variant="outlined"
            color="warning"
            loading={markLost.isPending}
            onClick={() =>
              markLost.mutate(pet.id, {
                onSuccess: () => showToast("وضعیت حیوان به «گم شده» تغییر کرد.", "success"),
                onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
              })
            }
          >
            گزارش گم‌شدن
          </Button>
        ) : null}
        {pet.status === "LOST" ? (
          <Button
            variant="outlined"
            color="success"
            loading={markRecovered.isPending}
            onClick={() =>
              markRecovered.mutate(pet.id, {
                onSuccess: () => showToast("حیوان پیدا شد و به وضعیت فعال بازگشت.", "success"),
                onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
              })
            }
          >
            پیدا شد
          </Button>
        ) : null}
        {pet.status === "FOUND" ? (
          <Button
            variant="outlined"
            color="success"
            loading={markRecovered.isPending}
            onClick={() =>
              markRecovered.mutate(pet.id, {
                onSuccess: () => showToast("حیوان به وضعیت فعال بازگشت.", "success"),
                onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
              })
            }
          >
            بازگشت به وضعیت فعال
          </Button>
        ) : null}
        {pet.status === "ARCHIVED" ? (
          <Button
            variant="outlined"
            loading={restore.isPending}
            onClick={() =>
              restore.mutate(pet.id, {
                onSuccess: () => showToast("حیوان از بایگانی بازیابی شد.", "success"),
                onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
              })
            }
          >
            بازیابی از بایگانی
          </Button>
        ) : null}
        {pet.status === "ACTIVE" || pet.status === "ARCHIVED" ? (
          <Button
            variant="outlined"
            color="inherit"
            loading={archive.isPending}
            onClick={() =>
              archive.mutate(pet.id, {
                onSuccess: () => showToast("حیوان بایگانی شد.", "success"),
                onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
              })
            }
          >
            بایگانی
          </Button>
        ) : null}
        {pet.status === "ACTIVE" ? (
          <Button
            variant="outlined"
            color="error"
            loading={markDeceased.isPending}
            onClick={() =>
              markDeceased.mutate(pet.id, {
                onSuccess: () => showToast("وضعیت حیوان به «فوت شده» تغییر کرد.", "success"),
                onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
              })
            }
          >
            فوت شده
          </Button>
        ) : null}
        {pet.status === "ACTIVE" ? (
          <Button
            variant="outlined"
            color="inherit"
            loading={markRehomed.isPending}
            onClick={() =>
              markRehomed.mutate(pet.id, {
                onSuccess: () => showToast("حیوان واگذار شد.", "success"),
                onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
              })
            }
          >
            واگذاری
          </Button>
        ) : null}
      </Box>
    </Box>
  );
}