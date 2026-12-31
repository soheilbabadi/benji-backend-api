"use client";

import { DatePicker, DateTimePicker } from "@mui/x-date-pickers";
import { AdapterDateFnsJalali } from "@mui/x-date-pickers/AdapterDateFnsJalali";
import { LocalizationProvider } from "@mui/x-date-pickers/LocalizationProvider";
import { faIR } from "date-fns-jalali/locale";

/** Parses an ISO string into a Date for the picker, or null. */
function parseIso(value: string): Date | null {
  if (!value) {
    return null;
  }
  // A bare date (`YYYY-MM-DD`) is parsed as local midnight, matching the
  // existing JalaliDatePicker convention; full ISO instants parse as-is.
  const normalized = /^\d{4}-\d{2}-\d{2}$/.test(value) ? `${value}T00:00:00` : value;
  const parsed = new Date(normalized);
  return Number.isNaN(parsed.getTime()) ? null : parsed;
}

interface AdvertisementDateFieldProps {
  label: string;
  /** ISO date (`YYYY-MM-DD`) or empty. */
  value: string;
  onChange: (isoDate: string) => void;
  error?: boolean;
  helperText?: string;
}

/**
 * Optional Jalali calendar date field used by advertisement filters.
 * Produces `YYYY-MM-DD`, matching the existing JalaliDatePicker convention.
 */
export function AdvertisementDateField({
  label,
  value,
  onChange,
  error,
  helperText,
}: AdvertisementDateFieldProps) {
  return (
    <LocalizationProvider dateAdapter={AdapterDateFnsJalali} adapterLocale={faIR}>
      <DatePicker
        label={label}
        value={parseIso(value)}
        onChange={(date) => {
          if (!date) {
            onChange("");
            return;
          }
          const pad = (n: number) => String(n).padStart(2, "0");
          onChange(
            `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`,
          );
        }}
        slotProps={{
          textField: { fullWidth: true, error, helperText },
        }}
      />
    </LocalizationProvider>
  );
}

interface AdvertisementDateTimeFieldProps {
  label: string;
  /** ISO instant or empty. */
  value: string;
  onChange: (isoInstant: string) => void;
  error?: boolean;
  helperText?: string;
}

/**
 * Jalali date-time field for the incident time of an advertisement. The value
 * exchanged with the form is an ISO instant (what the backend expects).
 */
export function AdvertisementDateTimeField({
  label,
  value,
  onChange,
  error,
  helperText,
}: AdvertisementDateTimeFieldProps) {
  return (
    <LocalizationProvider dateAdapter={AdapterDateFnsJalali} adapterLocale={faIR}>
      <DateTimePicker
        label={label}
        value={parseIso(value)}
        disableFuture
        onChange={(date) => onChange(date ? date.toISOString() : "")}
        slotProps={{
          textField: { fullWidth: true, error, helperText },
        }}
      />
    </LocalizationProvider>
  );
}

