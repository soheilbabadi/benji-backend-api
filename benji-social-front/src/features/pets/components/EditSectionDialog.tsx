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
import MenuItem from "@mui/material/MenuItem";
import Autocomplete from "@mui/material/Autocomplete";
import FormControlLabel from "@mui/material/FormControlLabel";
import Switch from "@mui/material/Switch";
import Grid from "@mui/material/Grid";
import Chip from "@mui/material/Chip";
import {
  basicInfoSchema,
  behaviorSchema,
  identificationSchema,
  nutritionSchema,
  physicalSchema,
  type BasicInfoFormValues,
  type BehaviorFormValues,
  type IdentificationFormValues,
  type NutritionFormValues,
  type PhysicalFormValues,
} from "../validation/pet-sections.schema";
import {
  useUpdateBasicInfo,
  useUpdateBehavior,
  useUpdateIdentification,
  useUpdateNutrition,
  useUpdatePhysical,
} from "../hooks/use-pet-mutations";
import { useBreeds } from "../hooks/use-pets";
import { useToast } from "@/lib/toast-provider";
import { getPetApiErrorMessage } from "../lib/pet-errors";
import {
  ACTIVITY_LEVEL_LABELS,
  BODY_SIZE_LABELS,
  COAT_LENGTH_LABELS,
  FOOD_TYPE_LABELS,
  SEX_LABELS,
} from "../lib/pet-format";
import type { PetDto, PetSpecies } from "../types/pet.types";
import ColorPickerField, { EYE_COLOR_OPTIONS } from "./ColorPickerField";
import JalaliDatePicker from "./JalaliDatePicker";

type Section =
  | "basic-info"
  | "physical"
  | "behavior"
  | "identification"
  | "nutrition";

interface EditSectionDialogProps {
  section: Section;
  pet: PetDto;
  open: boolean;
  onClose: () => void;
}

const SECTION_TITLES: Record<Section, string> = {
  "basic-info": "ویرایش اطلاعات پایه",
  physical: "ویرایش ویژگی‌های جسمی",
  behavior: "ویرایش رفتار و سبک زندگی",
  identification: "ویرایش شناسنامه",
  nutrition: "ویرایش تغذیه",
};

/**
 * Edit dialog for one pet profile section. Mirrors the backend PATCH
 * semantics: fields left untouched keep their current value; a cleared
 * optional text field sends "" to clear it.
 */
export default function EditSectionDialog({ section, pet, open, onClose }: EditSectionDialogProps) {
  const { showToast } = useToast();
  const updateBasicInfo = useUpdateBasicInfo(pet.id);
  const updatePhysical = useUpdatePhysical(pet.id);
  const updateBehavior = useUpdateBehavior(pet.id);
  const updateIdentification = useUpdateIdentification(pet.id);
  const updateNutrition = useUpdateNutrition(pet.id);

  const basicInfoForm = useForm<BasicInfoFormValues>({
    resolver: zodResolver(basicInfoSchema),
    values: {
      name: pet.name,
      breedId: pet.breedId ?? "",
      sex: pet.sex ?? "",
      dateOfBirth: pet.dateOfBirth ?? "",
      birthDateEstimated: pet.birthDateEstimated ?? false,
      coatColor: pet.coatColor ?? "",
      neutered: pet.neutered ?? false,
      color: pet.color ?? "",
      city: pet.city ?? "",
      bio: pet.bio ?? "",
    },
  });

  const physicalForm = useForm<PhysicalFormValues>({
    resolver: zodResolver(physicalSchema),
    values: {
      currentWeightKg: pet.currentWeightKg ?? "",
      heightCm: pet.heightCm ?? "",
      bodySize: pet.bodySize ?? "",
      eyeColor: pet.eyeColor ?? "",
      coatLength: pet.coatLength ?? "",
      physicalDescription: pet.physicalDescription ?? "",
    },
  });

  const behaviorForm = useForm<BehaviorFormValues>({
    resolver: zodResolver(behaviorSchema),
    values: {
      activityLevel: pet.activityLevel ?? "",
      temperament: pet.temperament,
      socialBehavior: pet.socialBehavior ?? "",
      goodWithChildren: pet.goodWithChildren ?? false,
      goodWithOtherPets: pet.goodWithOtherPets ?? false,
      behavioralNotes: pet.behavioralNotes ?? "",
    },
  });

  const identificationForm = useForm<IdentificationFormValues>({
    resolver: zodResolver(identificationSchema),
    values: {
      microchipNumber: pet.microchipNumber ?? "",
      identificationTag: pet.identificationTag ?? "",
      registrationNumber: pet.registrationNumber ?? "",
      cityLicenseNumber: pet.cityLicenseNumber ?? "",
    },
  });

  const nutritionForm = useForm<NutritionFormValues>({
    resolver: zodResolver(nutritionSchema),
    values: {
      dietType: pet.dietType ?? "",
      foodType: pet.foodType ?? "",
      foodBrand: pet.foodBrand ?? "",
      dailyMealCount: pet.dailyMealCount ?? "",
      dailyFoodAmountGrams: pet.dailyFoodAmountGrams ?? "",
      dietaryRestrictions: pet.dietaryRestrictions ?? "",
    },
  });

  const mutation =
    section === "basic-info"
      ? updateBasicInfo
      : section === "physical"
        ? updatePhysical
        : section === "behavior"
          ? updateBehavior
          : section === "identification"
            ? updateIdentification
            : updateNutrition;

  const breedsQuery = useBreeds(pet.species as PetSpecies);

  /**
   * Normalizes a numeric form value for the backend: "" or a non-numeric
   * string becomes null (field cleared/ignored), a numeric string becomes a
   * number, and a number passes through.
   */
  const toNumberOrNull = (value: string | number | null | undefined): number | null => {
    if (value == null) {
      return null;
    }
    if (typeof value === "number") {
      return value;
    }
    const trimmed = value.trim();
    if (trimmed === "") {
      return null;
    }
    const parsed = Number(trimmed);
    return Number.isNaN(parsed) ? null : parsed;
  };

  const onSubmit = (
    values:
      | BasicInfoFormValues
      | PhysicalFormValues
      | BehaviorFormValues
      | IdentificationFormValues
      | NutritionFormValues,
  ) => {
    // Each section's payload is built from its own form values; the union
    // above is only for the shared submit handler signature.
    let payload: unknown = values;
    if (section === "basic-info") {
      const v = values as BasicInfoFormValues;
      payload = { ...v, breedId: v.breedId || null, dateOfBirth: v.dateOfBirth || null };
    } else if (section === "physical") {
      const v = values as PhysicalFormValues;
      payload = {
        ...v,
        currentWeightKg: toNumberOrNull(v.currentWeightKg),
        heightCm: toNumberOrNull(v.heightCm),
      };
    } else if (section === "behavior") {
      const v = values as BehaviorFormValues;
      payload = { ...v, temperament: v.temperament?.length ? v.temperament : null };
    } else if (section === "nutrition") {
      const v = values as NutritionFormValues;
      payload = {
        ...v,
        dailyMealCount: toNumberOrNull(v.dailyMealCount),
        dailyFoodAmountGrams: toNumberOrNull(v.dailyFoodAmountGrams),
      };
    }

    mutation.mutate(payload as never, {
      onSuccess: () => {
        showToast("اطلاعات با موفقیت به‌روزرسانی شد.", "success");
        onClose();
      },
      onError: (err) => showToast(getPetApiErrorMessage(err), "error"),
    });
  };

  const form =
    section === "basic-info"
      ? basicInfoForm
      : section === "physical"
        ? physicalForm
        : section === "behavior"
          ? behaviorForm
          : section === "identification"
            ? identificationForm
            : nutritionForm;

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm">
      <DialogTitle>{SECTION_TITLES[section]}</DialogTitle>
      <DialogContent sx={{ pt: "8px !important" }}>
        {mutation.error ? (
          <Box sx={{ mb: 2 }}>
            <TextField fullWidth disabled error helperText={getPetApiErrorMessage(mutation.error)} />
          </Box>
        ) : null}
        <Box
          component="form"
          id={`edit-${section}-form`}
          onSubmit={form.handleSubmit(onSubmit)}
          noValidate
          sx={{ display: "flex", flexDirection: "column", gap: 2, pt: 1 }}
        >
          {section === "basic-info" ? (
            <Grid container spacing={2}>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="name"
                  control={basicInfoForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="نام"
                      fullWidth
                      required
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="breedId"
                  control={basicInfoForm.control}
                  render={({ field, fieldState }) => (
                    <Autocomplete
                      options={breedsQuery.data ?? []}
                      getOptionLabel={(breed) => breed.name}
                      isOptionEqualToValue={(option, val) => option.id === val.id}
                      value={
                        (breedsQuery.data ?? []).find((b) => b.id === field.value) ??
                        null
                      }
                      onChange={(_, breed) => field.onChange(breed ? breed.id : "")}
                      renderInput={(params) => (
                        <TextField
                          {...params}
                          label="نژاد"
                          fullWidth
                          error={!!fieldState.error}
                          helperText={fieldState.error?.message}
                        />
                      )}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="sex"
                  control={basicInfoForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      select
                      label="جنسیت"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    >
                      <MenuItem value="">نامشخص</MenuItem>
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
                  name="dateOfBirth"
                  control={basicInfoForm.control}
                  render={({ field, fieldState }) => (
                    <JalaliDatePicker
                      label="تاریخ تولد"
                      value={field.value ?? ""}
                      onChange={field.onChange}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="color"
                  control={basicInfoForm.control}
                  render={({ field, fieldState }) => (
                    <ColorPickerField
                      label="رنگ"
                      value={field.value ?? ""}
                      onChange={field.onChange}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="coatColor"
                  control={basicInfoForm.control}
                  render={({ field, fieldState }) => (
                    <ColorPickerField
                      label="رنگ مو"
                      value={field.value ?? ""}
                      onChange={field.onChange}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="city"
                  control={basicInfoForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="شهر"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="neutered"
                  control={basicInfoForm.control}
                  render={({ field }) => (
                    <FormControlLabel
                      control={
                        <Switch
                          checked={!!field.value}
                          onChange={(e) => field.onChange(e.target.checked)}
                        />
                      }
                      label="عقیم‌شده"
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="birthDateEstimated"
                  control={basicInfoForm.control}
                  render={({ field }) => (
                    <FormControlLabel
                      control={
                        <Switch
                          checked={!!field.value}
                          onChange={(e) => field.onChange(e.target.checked)}
                        />
                      }
                      label="تاریخ تولد تخمینی"
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12 }}>
                <Controller
                  name="bio"
                  control={basicInfoForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="درباره حیوان"
                      fullWidth
                      multiline
                      minRows={2}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
            </Grid>
          ) : null}

          {section === "physical" ? (
            <Grid container spacing={2}>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="currentWeightKg"
                  control={physicalForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="وزن فعلی (کیلوگرم)"
                      type="number"
                      fullWidth
                      slotProps={{ htmlInput: { step: "0.1", min: 0, max: 200 } }}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="heightCm"
                  control={physicalForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="قد (سانتی‌متر)"
                      type="number"
                      fullWidth
                      slotProps={{ htmlInput: { step: 1, min: 1, max: 300 } }}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="bodySize"
                  control={physicalForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      select
                      label="اندازه بدن"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    >
                      <MenuItem value="">نامشخص</MenuItem>
                      {Object.entries(BODY_SIZE_LABELS).map(([value, label]) => (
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
                  name="coatLength"
                  control={physicalForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      select
                      label="طول مو"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    >
                      <MenuItem value="">نامشخص</MenuItem>
                      {Object.entries(COAT_LENGTH_LABELS).map(([value, label]) => (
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
                  name="eyeColor"
                  control={physicalForm.control}
                  render={({ field, fieldState }) => (
                    <ColorPickerField
                      label="رنگ چشم"
                      value={field.value ?? ""}
                      onChange={field.onChange}
                      options={EYE_COLOR_OPTIONS}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12 }}>
                <Controller
                  name="physicalDescription"
                  control={physicalForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="توضیح جسمی"
                      fullWidth
                      multiline
                      minRows={2}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
            </Grid>
          ) : null}

          {section === "behavior" ? (
            <Grid container spacing={2}>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="activityLevel"
                  control={behaviorForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      select
                      label="سطح فعالیت"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    >
                      <MenuItem value="">نامشخص</MenuItem>
                      {Object.entries(ACTIVITY_LEVEL_LABELS).map(([value, label]) => (
                        <MenuItem key={value} value={value}>
                          {label}
                        </MenuItem>
                      ))}
                    </TextField>
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12 }}>
                <Controller
                  name="temperament"
                  control={behaviorForm.control}
                  render={({ field, fieldState }) => {
                    const tags = field.value ?? [];
                    return (
                      <Box>
                        <TextField
                          {...field}
                          label="ویژگی‌های رفتاری (با کاما جدا کنید)"
                          fullWidth
                          value={tags.join("، ")}
                          onChange={(e) =>
                            field.onChange(
                              e.target.value
                                .split(/[،,]/)
                                .map((t) => t.trim())
                                .filter(Boolean),
                            )
                          }
                          error={!!fieldState.error}
                          helperText={fieldState.error?.message}
                        />
                        {tags.length > 0 ? (
                          <Box sx={{ mt: 1, display: "flex", gap: 1, flexWrap: "wrap" }}>
                            {tags.map((tag) => (
                              <Chip
                                key={tag}
                                label={tag}
                                size="small"
                                onDelete={() =>
                                  field.onChange(tags.filter((t) => t !== tag))
                                }
                              />
                            ))}
                          </Box>
                        ) : null}
                      </Box>
                    );
                  }}
                />
              </Grid>
              <Grid size={{ xs: 12 }}>
                <Controller
                  name="socialBehavior"
                  control={behaviorForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="رفتار اجتماعی"
                      fullWidth
                      multiline
                      minRows={2}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="goodWithChildren"
                  control={behaviorForm.control}
                  render={({ field }) => (
                    <FormControlLabel
                      control={
                        <Switch
                          checked={!!field.value}
                          onChange={(e) => field.onChange(e.target.checked)}
                        />
                      }
                      label="سازگار با کودکان"
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="goodWithOtherPets"
                  control={behaviorForm.control}
                  render={({ field }) => (
                    <FormControlLabel
                      control={
                        <Switch
                          checked={!!field.value}
                          onChange={(e) => field.onChange(e.target.checked)}
                        />
                      }
                      label="سازگار با حیوانات دیگر"
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12 }}>
                <Controller
                  name="behavioralNotes"
                  control={behaviorForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="یادداشت رفتاری"
                      fullWidth
                      multiline
                      minRows={2}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
            </Grid>
          ) : null}

          {section === "identification" ? (
            <Grid container spacing={2}>
              <Grid size={{ xs: 12 }}>
                <Controller
                  name="microchipNumber"
                  control={identificationForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="شناسنامه میکروچپ"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12 }}>
                <Controller
                  name="identificationTag"
                  control={identificationForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="برچسب شناسایی"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="registrationNumber"
                  control={identificationForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="شماره ثبت"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="cityLicenseNumber"
                  control={identificationForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="مجوز شهری"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
            </Grid>
          ) : null}

          {section === "nutrition" ? (
            <Grid container spacing={2}>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="dietType"
                  control={nutritionForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="نوع رژیم"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="foodType"
                  control={nutritionForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      select
                      label="نوع غذا"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    >
                      <MenuItem value="">نامشخص</MenuItem>
                      {Object.entries(FOOD_TYPE_LABELS).map(([value, label]) => (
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
                  name="foodBrand"
                  control={nutritionForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="برند غذا"
                      fullWidth
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="dailyMealCount"
                  control={nutritionForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="تعداد وعده در روز"
                      type="number"
                      fullWidth
                      slotProps={{ htmlInput: { min: 1, max: 12 } }}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12, sm: 6 }}>
                <Controller
                  name="dailyFoodAmountGrams"
                  control={nutritionForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="مقدار غذا در روز (گرم)"
                      type="number"
                      fullWidth
                      slotProps={{ htmlInput: { min: 1, max: 100000 } }}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
              <Grid size={{ xs: 12 }}>
                <Controller
                  name="dietaryRestrictions"
                  control={nutritionForm.control}
                  render={({ field, fieldState }) => (
                    <TextField
                      {...field}
                      label="محدودیت‌های غذایی"
                      fullWidth
                      multiline
                      minRows={2}
                      error={!!fieldState.error}
                      helperText={fieldState.error?.message}
                    />
                  )}
                />
              </Grid>
            </Grid>
          ) : null}
        </Box>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} color="inherit">
          انصراف
        </Button>
        <Button
          type="submit"
          form={`edit-${section}-form`}
          variant="contained"
          loading={mutation.isPending}
        >
          ذخیره
        </Button>
      </DialogActions>
    </Dialog>
  );
}