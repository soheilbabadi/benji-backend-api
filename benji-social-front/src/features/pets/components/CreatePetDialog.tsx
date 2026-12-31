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
import { createPetSchema, emptyCreatePetValues, type CreatePetFormValues } from "../validation/pet.schema";
import { useCreatePet } from "../hooks/use-pet-mutations";
import { useBreeds } from "../hooks/use-pets";
import { getPetApiErrorMessage } from "../lib/pet-errors";
import {
  ACQUISITION_METHOD_LABELS,
  ACTIVITY_LEVEL_LABELS,
  BODY_SIZE_LABELS,
  COAT_LENGTH_LABELS,
  FOOD_TYPE_LABELS,
  SEX_LABELS,
  SPECIES_LABELS,
} from "../lib/pet-format";
import type { PetSpecies } from "../types/pet.types";
import ColorPickerField from "./ColorPickerField";
import JalaliDatePicker from "./JalaliDatePicker";

interface CreatePetDialogProps {
  open: boolean;
  onClose: () => void;
}

/**
 * Create-pet dialog. Only name and species are required (matching the
 * backend); every other field is optional and can be completed later from
 * the pet detail page.
 */
export default function CreatePetDialog({ open, onClose }: CreatePetDialogProps) {
  const createPet = useCreatePet();
  const {
    control,
    handleSubmit,
    watch,
    reset,
    formState: { isSubmitting },
  } = useForm<CreatePetFormValues>({
    resolver: zodResolver(createPetSchema),
    defaultValues: emptyCreatePetValues,
  });

  const species = watch("species");
  const breedsQuery = useBreeds(species);

  const onSubmit = handleSubmit((values) => {
    createPet.mutate(
      {
        ...values,
        breedId: values.breedId || null,
        dateOfBirth: values.dateOfBirth || null,
        microchipNumber: values.microchipNumber || null,
        sex: values.sex || null,
      },
      {
        onSuccess: () => {
          reset(emptyCreatePetValues);
          onClose();
        },
      },
    );
  });

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm">
      <DialogTitle>افزودن حیوان خانگی</DialogTitle>
      <DialogContent sx={{ pt: "8px !important" }}>
        {createPet.error ? (
          <Box sx={{ mb: 2 }}>
            <TextField
              fullWidth
              disabled
              error
              helperText={getPetApiErrorMessage(createPet.error)}
            />
          </Box>
        ) : null}
        <Box
          component="form"
          id="create-pet-form"
          onSubmit={onSubmit}
          noValidate
          sx={{ display: "flex", flexDirection: "column", gap: 2, pt: 1 }}
        >
          <Grid container spacing={2}>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="name"
                control={control}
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
                name="species"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    select
                    label="نوع حیوان"
                    fullWidth
                    required
                    error={!!fieldState.error}
                    helperText={fieldState.error?.message}
                  >
                    {(Object.keys(SPECIES_LABELS) as PetSpecies[]).map((value) => (
                      <MenuItem key={value} value={value}>
                        {SPECIES_LABELS[value]}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="breedId"
                control={control}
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
                control={control}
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
                    {(Object.keys(SEX_LABELS) as (keyof typeof SEX_LABELS)[]).map((value) => (
                      <MenuItem key={value} value={value}>
                        {SEX_LABELS[value]}
                      </MenuItem>
                    ))}
                  </TextField>
                )}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="dateOfBirth"
                control={control}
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
                control={control}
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
                control={control}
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
                control={control}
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
            <Grid size={{ xs: 12 }}>
              <Controller
                name="bio"
                control={control}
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
            <Grid size={{ xs: 12, sm: 6 }}>
              <Controller
                name="weightKg"
                control={control}
                render={({ field, fieldState }) => (
                  <TextField
                    {...field}
                    label="وزن (کیلوگرم)"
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
                name="neutered"
                control={control}
                render={({ field }) => (
                  <FormControlLabel
                    control={<Switch checked={!!field.value} onChange={(e) => field.onChange(e.target.checked)} />}
                    label="عقیم‌شده"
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
          form="create-pet-form"
          variant="contained"
          loading={isSubmitting}
        >
          افزودن
        </Button>
      </DialogActions>
    </Dialog>
  );
}