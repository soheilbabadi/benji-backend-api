/**
 * Converts Persian/Arabic digits to Latin, so user input is normalized before
 * hitting the API. The backend normalizes phone numbers further to canonical
 * E.164, so this is purely a UX convenience (the backend stays the source of
 * truth).
 */
export function normalizeDigits(raw: string): string {
  return raw
    .replace(/[۰-۹]/g, (d) => String("۰۱۲۳۴۵۶۷۸۹".indexOf(d)))
    .replace(/[٠-٩]/g, (d) => String("٠١٢٣٤٥٦٧٨٩".indexOf(d)))
    .replace(/\D/g, "");
}
