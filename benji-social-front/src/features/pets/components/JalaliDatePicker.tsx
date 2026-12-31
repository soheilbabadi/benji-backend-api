"use client";

import { DatePicker } from "@mui/x-date-pickers";
import { AdapterDateFnsJalali } from "@mui/x-date-pickers/AdapterDateFnsJalali";
import { LocalizationProvider } from "@mui/x-date-pickers/LocalizationProvider";
import { faIR } from "date-fns-jalali/locale";
import TextField from "@mui/material/TextField";

interface JalaliDatePickerProps {
  label: string;
  /** Current value in the backend's ISO format (YYYY-MM-DD), or empty. */
  value: string;
  onChange: (isoDate: string) => void;
  error?: boolean;
  helperText?: string;
}

/** Parses an ISO date string into a Date for the picker, or null. */
function parseIso(value: string): Date | null {
  if (!value) {
    return null;
  }
  const parsed = new Date(`${value}T00:00:00`);
  return Number.isNaN(parsed.getTime()) ? null : parsed;
}

/** Formats a Date back to the backend's ISO format (YYYY-MM-DD). */
function toIso(date: Date | null): string {
  if (!date) {
    return "";
  }
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

/**
 * Persian (Jalali) calendar date picker. The backend stores dates as ISO
 * strings; the picker displays and selects them in the Persian calendar via
 * the date-fns-jalali adapter, with the fa-IR locale for Persian month names.
 */
export default function JalaliDatePicker({
  label,
  value,
  onChange,
  error,
  helperText,
}: JalaliDatePickerProps) {
  return (
    <LocalizationProvider dateAdapter={AdapterDateFnsJalali} adapterLocale={faIR}>
      <DatePicker
        label={label}
        value={parseIso(value)}
        onChange={(date) => onChange(toIso(date))}
        slotProps={{
          textField: {
            fullWidth: true,
            error,
            helperText,
          },
        }}
      />
    </LocalizationProvider>
  );
}