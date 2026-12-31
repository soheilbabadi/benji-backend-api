import type {
  ActivityLevel,
  AcquisitionMethod,
  BodySize,
  CoatLength,
  FoodType,
  PetSex,
  PetSpecies,
  PetStatus,
} from "../types/pet.types";

/** Persian labels for the backend enums, used across pet UI. */
export const SPECIES_LABELS: Record<PetSpecies, string> = {
  DOG: "سگ",
  CAT: "گربه",
};

export const SEX_LABELS: Record<PetSex, string> = {
  MALE: "نر",
  FEMALE: "ماده",
  UNKNOWN: "نامشخص",
};

export const STATUS_LABELS: Record<PetStatus, string> = {
  ACTIVE: "فعال",
  LOST: "گم شده",
  FOUND: "پیدا شده",
  REHOMED: "واگذار شده",
  ARCHIVED: "بایگانی شده",
  DECEASED: "فوت شده",
};

export const BODY_SIZE_LABELS: Record<BodySize, string> = {
  SMALL: "کوچک",
  MEDIUM: "متوسط",
  LARGE: "بزرگ",
  UNKNOWN: "نامشخص",
};

export const COAT_LENGTH_LABELS: Record<CoatLength, string> = {
  SHORT: "کوتاه",
  MEDIUM: "متوسط",
  LONG: "بلند",
  UNKNOWN: "نامشخص",
};

export const ACTIVITY_LEVEL_LABELS: Record<ActivityLevel, string> = {
  LOW: "کم",
  MEDIUM: "متوسط",
  HIGH: "زیاد",
  UNKNOWN: "نامشخص",
};

export const FOOD_TYPE_LABELS: Record<FoodType, string> = {
  DRY: "خشک",
  WET: "تر",
  HOMEMADE: "خانگی",
  MIXED: "ترکیبی",
};

export const ACQUISITION_METHOD_LABELS: Record<AcquisitionMethod, string> = {
  ADOPTION: "سرپرستی",
  PURCHASE: "خرید",
  RESCUE: "نجات",
  OTHER: "سایر",
};

/**
 * Renders an ISO-8601 duration (the backend's computed `age`, e.g. "P2Y3M10D")
 * as a Persian relative-age string.
 */
export function formatAge(isoDuration: string | null): string {
  if (!isoDuration) {
    return "—";
  }
  const years = /(\d+)Y/.exec(isoDuration)?.[1];
  const months = /(\d+)M/.exec(isoDuration)?.[1];
  const days = /(\d+)D/.exec(isoDuration)?.[1];
  if (years) {
    return months ? `${toPersianDigits(years)} سال و ${toPersianDigits(months)} ماه` : `${toPersianDigits(years)} سال`;
  }
  if (months) {
    return days
      ? `${toPersianDigits(months)} ماه و ${toPersianDigits(days)} روز`
      : `${toPersianDigits(months)} ماه`;
  }
  if (days) {
    return `${toPersianDigits(days)} روز`;
  }
  return "—";
}

/** Converts Latin digits to Persian digits for display. */
export function toPersianDigits(value: string): string {
  return value.replace(/\d/g, (d) => "۰۱۲۳۴۵۶۷۸۹"[Number(d)]);
}

/** Formats a weight in kilograms with Persian digits. */
export function formatWeightKg(weight: number | null): string {
  if (weight == null) {
    return "—";
  }
  return `${toPersianDigits(String(weight))} کیلوگرم`;
}

/** Formats an ISO date (YYYY-MM-DD) as a Persian calendar date. */
export function formatDateString(date: string | null): string {
  if (!date) {
    return "—";
  }
  const parsed = new Date(date);
  if (Number.isNaN(parsed.getTime())) {
    return "—";
  }
  return new Intl.DateTimeFormat("fa-IR", {
    year: "numeric",
    month: "long",
    day: "numeric",
  }).format(parsed);
}