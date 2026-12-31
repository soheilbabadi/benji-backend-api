"use client";

import Autocomplete from "@mui/material/Autocomplete";
import TextField from "@mui/material/TextField";
import Box from "@mui/material/Box";

/** A coat-color option: stored value plus a swatch for display. */
interface ColorOption {
  /** The text stored on the backend (Persian color name). */
  value: string;
  /** Swatch color used in the dropdown and the selected chip. */
  hex: string;
}

/** Common pet coat colors with their swatch colors. */
export const COAT_COLOR_OPTIONS: ColorOption[] = [
  { value: "مشکی", hex: "#1c1c1c" },
  { value: "سفید", hex: "#ffffff" },
  { value: "خاکی", hex: "#8b7355" },
  { value: "قهوه‌ای", hex: "#6b4423" },
  { value: "بلوطی", hex: "#8b4513" },
  { value: "طلایی", hex: "#d4a017" },
  { value: "کرم", hex: "#f5deb3" },
  { value: "نقره‌ای", hex: "#c0c0c0" },
  { value: "طوسی", hex: "#808080" },
  { value: "زرد", hex: "#f4d03f" },
  { value: "نارنجی", hex: "#e67e22" },
  { value: "قرمز", hex: "#c0392b" },
  { value: "قهوه‌ای روشن", hex: "#a0522d" },
  { value: "دو رنگ", hex: "linear-gradient(135deg, #1c1c1c 50%, #ffffff 50%)" },
  { value: "سه رنگ", hex: "linear-gradient(135deg, #1c1c1c 33%, #ffffff 33% 66%, #6b4423 66%)" },
];

/** Common pet eye colors with their swatch colors. */
export const EYE_COLOR_OPTIONS: ColorOption[] = [
  { value: "قهوه‌ای", hex: "#6b4423" },
  { value: "عسلی", hex: "#b8860b" },
  { value: "آبی", hex: "#2e6da4" },
  { value: "سبز", hex: "#2e8b57" },
  { value: "مشکی", hex: "#1c1c1c" },
  { value: "طلایی", hex: "#d4a017" },
  { value: "خاکستری", hex: "#808080" },
  { value: "عسلی روشن", hex: "#d2b48c" },
];

interface ColorPickerFieldProps {
  label: string;
  value: string;
  onChange: (value: string) => void;
  /** Options to offer; defaults to the coat-color catalog. */
  options?: ColorOption[];
  error?: boolean;
  helperText?: string;
}

/**
 * Color field as a searchable dropdown (MUI Autocomplete): each option is
 * rendered with its color swatch next to the name, and the selected value
 * shows the swatch too. Free text stays possible (`freeSolo`) because the
 * backend stores colors as plain text.
 */
export default function ColorPickerField({
  label,
  value,
  onChange,
  options = COAT_COLOR_OPTIONS,
  error,
  helperText,
}: ColorPickerFieldProps) {
  /** Swatch for a stored value: the matching option, or neutral gray for
   * free-text values that are not in the catalog. */
  const swatchFor = (text: string): string =>
    options.find((option) => option.value === text)?.hex ?? "#9e9e9e";

  return (
    <Autocomplete
      freeSolo
      options={options}
      getOptionLabel={(option) =>
        typeof option === "string" ? option : option.value
      }
      value={options.find((option) => option.value === value) ?? null}
      onChange={(_, newValue) =>
        onChange(typeof newValue === "string" ? newValue : newValue ? newValue.value : "")
      }
      onInputChange={(_, newValue) => onChange(newValue)}
      isOptionEqualToValue={(option, val) =>
        option.value === (typeof val === "string" ? val : val.value)
      }
      renderOption={(props, option) => {
        const { key, ...optionProps } = props;
        return (
          <Box
            key={key}
            component="li"
            sx={{ display: "flex", alignItems: "center", gap: 1.5 }}
            {...optionProps}
          >
            <Box
              component="span"
              aria-hidden
              sx={{
                width: 18,
                height: 18,
                borderRadius: "50%",
                border: "1px solid",
                borderColor: "divider",
                background: option.hex,
                flexShrink: 0,
              }}
            />
            {option.value}
          </Box>
        );
      }}
      renderValue={(option) =>
        option ? (
          <Box sx={{ display: "flex", alignItems: "center", gap: 1 }}>
            <Box
              component="span"
              aria-hidden
              sx={{
                width: 16,
                height: 16,
                borderRadius: "50%",
                border: "1px solid",
                borderColor: "divider",
                background:
                  typeof option === "string" ? swatchFor(option) : option.hex,
                flexShrink: 0,
              }}
            />
            {typeof option === "string" ? option : option.value}
          </Box>
        ) : null
      }
      renderInput={(params) => (
        <TextField
          {...params}
          label={label}
          fullWidth
          error={error}
          helperText={helperText}
        />
      )}
      slotProps={{ popper: { sx: { maxHeight: 280 } } }}
    />
  );
}