import type {
  ManagedAdvertisementDto,
  PublicAdvertisementDto,
} from "../types/advertisement.types";
import {
  ADVERTISEMENT_STATUS_LABELS,
  ADVERTISEMENT_TYPE_LABELS,
  CONTACT_METHOD_LABELS,
  LOCATION_PRECISION_LABELS,
  SEX_LABELS,
  SPECIES_LABELS,
  formatDateTime,
  formatRial,
  toPersianDigits,
} from "./format";

/** A label/value pair rendered by the detail field grids. */
export interface AdvertisementInfoItem {
  label: string;
  value: string | null;
}

function coordinatesLabel(latitude: number | null, longitude: number | null): string | null {
  if (latitude == null || longitude == null) {
    return null;
  }
  return `${toPersianDigits(String(latitude))}، ${toPersianDigits(String(longitude))}`;
}

/** Detail fields common to the public and managed advertisement DTOs. */
function commonItems(ad: PublicAdvertisementDto | ManagedAdvertisementDto): AdvertisementInfoItem[] {
  return [
    { label: "نوع آگهی", value: ADVERTISEMENT_TYPE_LABELS[ad.advertisementType] },
    { label: "نوع حیوان", value: SPECIES_LABELS[ad.species] },
    { label: "جنسیت", value: SEX_LABELS[ad.sex] },
    { label: "رنگ", value: ad.color },
    { label: "نشانه‌های متمایزکننده", value: ad.distinguishingCharacteristics },
    { label: "کشور", value: ad.country },
    { label: "شهر", value: ad.city },
    { label: "محله", value: ad.area },
    { label: "دقت موقعیت", value: LOCATION_PRECISION_LABELS[ad.locationPrecision] },
    { label: "مختصات", value: coordinatesLabel(ad.latitude, ad.longitude) },
    {
      label:
        ad.advertisementType === "LOST" ? "تاریخ و ساعت گم‌شدن" : "تاریخ و ساعت پیدا شدن",
      value: formatDateTime(ad.incidentAt),
    },
    { label: "روش تماس", value: CONTACT_METHOD_LABELS[ad.contactMethod] },
    {
      label: "جایزه",
      value: ad.rewardAmountIrr != null ? formatRial(ad.rewardAmountIrr) : null,
    },
    { label: "تاریخ انتشار", value: ad.publishedAt ? formatDateTime(ad.publishedAt) : null },
    { label: "تاریخ انقضا", value: ad.expiresAt ? formatDateTime(ad.expiresAt) : null },
  ];
}

/** Field list for the public advertisement detail page. */
export function buildPublicAdvertisementInfo(ad: PublicAdvertisementDto): AdvertisementInfoItem[] {
  return commonItems(ad);
}

/** Field list for the owner management detail page (includes lifecycle/contact data). */
export function buildManagedAdvertisementInfo(ad: ManagedAdvertisementDto): AdvertisementInfoItem[] {
  return [
    ...commonItems(ad),
    { label: "وضعیت", value: ADVERTISEMENT_STATUS_LABELS[ad.status] },
    { label: "شماره تماس ثبت‌شده", value: ad.contactPhoneE164 },
    { label: "نمایش در جستجو", value: ad.includeInSearch ? "بله" : "خیر" },
    { label: "تاریخ ایجاد", value: formatDateTime(ad.createdAt) },
    { label: "آخرین به‌روزرسانی", value: formatDateTime(ad.updatedAt) },
    { label: "تاریخ بسته‌شدن", value: ad.closedAt ? formatDateTime(ad.closedAt) : null },
    { label: "تاریخ حل‌شدن", value: ad.resolvedAt ? formatDateTime(ad.resolvedAt) : null },
  ];
}
