/**
 * Converts Persian/Arabic digits to Latin and strips any space/dash/parens,
 * so user input is normalized before validation and before hitting the API.
 * The backend normalizes further to canonical E.164, so this is purely a UX
 * convenience (the backend stays the source of truth).
 */
export function normalizeMobile(raw: string): string {
  return raw
    .replace(/[۰-۹]/g, (d) => String("۰۱۲۳۴۵۶۷۸۹".indexOf(d)))
    .replace(/[٠-٩]/g, (d) => String("٠١٢٣٤٥٦٧٨٩".indexOf(d)))
    .replace(/[\s\-().]/g, "")
    .trim();
}

/** Persian digit normalization for the OTP code input. */
export function normalizeDigits(raw: string): string {
  return raw
    .replace(/[۰-۹]/g, (d) => String("۰۱۲۳۴۵۶۷۸۹".indexOf(d)))
    .replace(/[٠-٩]/g, (d) => String("٠١٢٣٤٥٦٧٨٩".indexOf(d)))
    .replace(/\D/g, "");
}