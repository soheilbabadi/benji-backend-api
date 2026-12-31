"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import MenuItem from "@mui/material/MenuItem";
import TextField from "@mui/material/TextField";
import InputAdornment from "@mui/material/InputAdornment";
import SearchIcon from "@mui/icons-material/Search";
import FilterAltOffOutlinedIcon from "@mui/icons-material/FilterAltOffOutlined";
import {
  advertisementFiltersSchema,
  type AdvertisementFilterFormValues,
} from "../validation/advertisement.schema";
import { SEX_LABELS, SPECIES_LABELS } from "../lib/format";
import {
  EMPTY_ADVERTISEMENT_FILTERS,
  type AdvertisementFilterValues,
} from "../lib/advertisement-query";
import { AdvertisementDateField } from "./AdvertisementDateFields";

export { EMPTY_ADVERTISEMENT_FILTERS };
export type { AdvertisementFilterValues };

interface AdvertisementFiltersProps {
  /** Applied filter values used as the form's initial state. */
  defaultValues: AdvertisementFilterValues;
  onSubmit: (values: AdvertisementFilterValues) => void;
  onReset: () => void;
  disabled?: boolean;
}

/**
 * Filters that are all backed by the public search endpoint's query
 * parameters (`q`, `species`, `sex`, `city`, `from`, `to`). No client-side
 * filtering is performed here; values are only submitted on explicit action.
 */
export default function AdvertisementFilters({
  defaultValues,
  onSubmit,
  onReset,
  disabled = false,
}: AdvertisementFiltersProps) {
  const { control, handleSubmit, reset } = useForm<AdvertisementFilterFormValues>({
    resolver: zodResolver(advertisementFiltersSchema),
    defaultValues,
  });

  const submit = (values: AdvertisementFilterFormValues) => {
    onSubmit({
      q: values.q ?? "",
      species: values.species ?? "",
      sex: values.sex ?? "",
      city: values.city ?? "",
      area: values.area ?? "",
      from: values.from ?? "",
      to: values.to ?? "",
    });
  };

  const clear = () => {
    reset(EMPTY_ADVERTISEMENT_FILTERS);
    onReset();
  };

  return (
    <Box
      component="form"
      role="search"
      onSubmit={handleSubmit(submit)}
      noValidate
      sx={{
        display: "grid",
        gap: 1.5,
        gridTemplateColumns: {
          xs: "1fr",
          sm: "1fr 1fr",
          md: "2fr repeat(4, 1fr)",
          lg: "2fr repeat(6, 1fr)",
        },
        p: 2,
        mb: 3,
        border: "1px solid",
        borderColor: "divider",
        borderRadius: 2,
      }}
    >
      <Controller
        name="q"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            label="جستجو در توضیحات و نام حیوان"
            size="small"
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
            slotProps={{
              input: {
                startAdornment: (
                  <InputAdornment position="start">
                    <SearchIcon fontSize="small" aria-hidden="true" />
                  </InputAdornment>
                ),
              },
            }}
          />
        )}
      />
      <Controller
        name="species"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            select
            label="نوع حیوان"
            size="small"
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
            slotProps={{ select: { displayEmpty: true }, inputLabel: { shrink: true } }}
          >
            <MenuItem value="">همه</MenuItem>
            {Object.entries(SPECIES_LABELS).map(([value, label]) => (
              <MenuItem key={value} value={value}>
                {label}
              </MenuItem>
            ))}
          </TextField>
        )}
      />
      <Controller
        name="sex"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            select
            label="جنسیت"
            size="small"
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
            slotProps={{ select: { displayEmpty: true }, inputLabel: { shrink: true } }}
          >
            <MenuItem value="">همه</MenuItem>
            {Object.entries(SEX_LABELS).map(([value, label]) => (
              <MenuItem key={value} value={value}>
                {label}
              </MenuItem>
            ))}
          </TextField>
        )}
      />
      <Controller
        name="city"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            label="شهر"
            size="small"
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
          />
        )}
      />
      <Controller
        name="area"
        control={control}
        render={({ field, fieldState }) => (
          <TextField
            {...field}
            label="محله"
            size="small"
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
          />
        )}
      />
      <Controller
        name="from"
        control={control}
        render={({ field, fieldState }) => (
          <AdvertisementDateField
            label="از تاریخ"
            value={field.value ?? ""}
            onChange={field.onChange}
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
          />
        )}
      />
      <Controller
        name="to"
        control={control}
        render={({ field, fieldState }) => (
          <AdvertisementDateField
            label="تا تاریخ"
            value={field.value ?? ""}
            onChange={field.onChange}
            error={!!fieldState.error}
            helperText={fieldState.error?.message}
          />
        )}
      />

      <Box sx={{ display: "flex", gap: 1, gridColumn: "1 / -1", justifyContent: "flex-end" }}>
        <Button
          type="button"
          color="inherit"
          startIcon={<FilterAltOffOutlinedIcon />}
          onClick={clear}
          disabled={disabled}
        >
          پاک کردن فیلترها
        </Button>
        <Button type="submit" variant="contained" disabled={disabled}>
          اعمال فیلترها
        </Button>
      </Box>
    </Box>
  );
}
