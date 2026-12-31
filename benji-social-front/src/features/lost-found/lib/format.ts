import type {
  AdvertisementStatus,
  AdvertisementType,
  AnimalSex,
  ContactMethod,
  LocationPrecision,
  Species,
} from "../types/advertisement.types";

/** Persian labels mirroring the backend enum display values. */
export const ADVERTISEMENT_TYPE_LABELS: Record<AdvertisementType, string> = {
  LOST: "گم شده",
  FOUND: "پیدا شده",
};

export const ADVERTISEMENT_STATUS_LABELS: Record<AdvertisementStatus, string> = {
  UNDER_REVIEW: "در حال بررسی",
  REJECTED: "رد شده",
  PAYMENT_PENDING: "در انتظار پرداخت",
  PUBLISHED: "منتشر شده",
  EXPIRED: "منقضی شده",
  DEACTIVATED: "غیرفعال شده",
};

export const SPECIES_LABELS: Record<Species, string> = {
  DOG: "سگ",
  CAT: "گربه",
};

export const SEX_LABELS: Record<AnimalSex, string> = {
  MALE: "نر",
  FEMALE: "ماده",
  UNKNOWN: "نامشخص",
};

export const CONTACT_METHOD_LABELS: Record<ContactMethod, string> = {
  PHONE: "تماس تلفنی",
  IN_APP: "تماس درون‌برنامه‌ای",
};

export const LOCATION_PRECISION_LABELS: Record<LocationPrecision, string> = {
  COUNTRY: "کشور",
  CITY: "شهر",
  NEIGHBORHOOD: "محله",
  STREET: "خیابان",
  EXACT_POINT: "موقعیت دقیق",
};

export const ADVERTISEMENT_STATUS_CHIP_COLORS: Record<
  AdvertisementStatus,
  "default" | "success" | "warning" | "error" | "info"
> = {
  UNDER_REVIEW: "info",
  REJECTED: "error",
  PAYMENT_PENDING: "warning",
  PUBLISHED: "success",
  EXPIRED: "default",
  DEACTIVATED: "default",
};

/** Converts Latin digits to Persian digits for display. */
export function toPersianDigits(value: string): string {
  return value.replace(/\d/g, (d) => "۰۱۲۳۴۵۶۷۸۹"[Number(d)]);
}

/** Converts Persian/Arabic digits to Latin digits for backend payloads. */
export function normalizeDigits(value: string): string {
  return value
    .replace(/[۰-۹]/g, (d) => String("۰۱۲۳۴۵۶۷۸۹".indexOf(d)))
    .replace(/[٠-٩]/g, (d) => String("٠١٢٣٤٥٦٧٨٩".indexOf(d)));
}

/** Formats an ISO instant as a Persian calendar date. */
export function formatDate(iso?: string | null): string {
  if (!iso) {
    return "—";
  }
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) {
    return "—";
  }
  return new Intl.DateTimeFormat("fa-IR", {
    year: "numeric",
    month: "long",
    day: "numeric",
  }).format(date);
}

/** Formats an ISO instant as a Persian calendar date with time. */
export function formatDateTime(iso?: string | null): string {
  if (!iso) {
    return "—";
  }
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) {
    return "—";
  }
  return new Intl.DateTimeFormat("fa-IR", {
    year: "numeric",
    month: "long",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  }).format(date);
}

/** Formats an integer Rial amount with Persian digits and grouping. */
export function formatRial(amount: number): string {
  return `${new Intl.NumberFormat("fa-IR").format(amount)} ریال`;
}

/** Joins non-empty location parts with the Persian comma. */
export function formatLocation(city: string, area?: string | null): string {
  return [city, area].filter((part): part is string => !!part && part.trim() !== "").join("، ");
}
