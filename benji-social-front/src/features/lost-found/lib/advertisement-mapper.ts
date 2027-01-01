import type { ManagedAdvertisementDto, UpdateAdvertisementDto } from "../types/advertisement.types";
import type { EditAdvertisementFormValues } from "../validation/advertisement.schema";

/** Parses a numeric form string; blank or invalid values become null. */
function toNumberOrNull(value: string | undefined): number | null {
  const trimmed = value?.trim() ?? "";
  if (trimmed === "") {
    return null;
  }
  const parsed = Number(trimmed);
  return Number.isNaN(parsed) ? null : parsed;
}

/**
 * Builds the PATCH payload from the edit form. String fields are always sent
 * (an empty string clears an optional field on the backend); enum and numeric
 * fields are omitted when unset because the backend ignores nulls (they cannot
 * be cleared through this endpoint).
 */
export function toUpdateAdvertisementDto(
  values: EditAdvertisementFormValues,
): UpdateAdvertisementDto {
  const dto: UpdateAdvertisementDto = {
    animalName: values.animalName ?? "",
    color: values.color ?? "",
    distinguishingCharacteristics: values.distinguishingCharacteristics ?? "",
    description: values.description,
    incidentAt: new Date(values.incidentAt).toISOString(),
    country: values.country,
    city: values.city,
    area: values.area ?? "",
  };

  // The backend @Pattern constraint rejects a blank string (null is ignored),
  // so an empty phone must be omitted instead of sent as "".
  const phone = values.contactPhoneE164?.trim() ?? "";
  if (phone) {
    dto.contactPhoneE164 = phone;
  }

  if (values.sex) {
    dto.sex = values.sex;
  }
  if (values.locationPrecision) {
    dto.locationPrecision = values.locationPrecision;
  }
  if (values.contactMethod) {
    dto.contactMethod = values.contactMethod;
  }

  const latitude = toNumberOrNull(values.latitude);
  if (latitude != null) {
    dto.latitude = latitude;
  }
  const longitude = toNumberOrNull(values.longitude);
  if (longitude != null) {
    dto.longitude = longitude;
  }
  const reward = toNumberOrNull(values.rewardAmountIrr);
  if (reward != null) {
    dto.rewardAmountIrr = reward;
  }

  return dto;
}

/** Initial form values from the managed advertisement response. */
export function toEditAdvertisementFormValues(ad: ManagedAdvertisementDto) {
  return {
    animalName: ad.animalName ?? "",
    sex: ad.sex ?? "",
    color: ad.color ?? "",
    distinguishingCharacteristics: ad.distinguishingCharacteristics ?? "",
    description: ad.description,
    incidentAt: new Date(ad.incidentAt).toISOString(),
    country: ad.country,
    city: ad.city,
    area: ad.area ?? "",
    latitude: ad.latitude == null ? "" : String(ad.latitude),
    longitude: ad.longitude == null ? "" : String(ad.longitude),
    locationPrecision: ad.locationPrecision ?? "",
    contactMethod: ad.contactMethod ?? "",
    contactPhoneE164: ad.contactPhoneE164 ?? "",
    rewardAmountIrr: ad.rewardAmountIrr == null ? "" : String(ad.rewardAmountIrr),
  };
}
