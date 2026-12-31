/**
 * Lost & Found DTOs mirroring the backend contract in
 * `social.benji.benji_backend_api.lostfound.web.dto.LostFoundDtos`.
 * Enums match the backend domain enums exactly.
 */

export type AdvertisementType = "LOST" | "FOUND";

export type AdvertisementStatus =
  | "UNDER_REVIEW"
  | "REJECTED"
  | "PAYMENT_PENDING"
  | "PUBLISHED"
  | "EXPIRED"
  | "DEACTIVATED";

export type Species = "DOG" | "CAT";

export type AnimalSex = "MALE" | "FEMALE" | "UNKNOWN";

export type ContactMethod = "PHONE" | "IN_APP";

export type LocationPrecision =
  | "COUNTRY"
  | "CITY"
  | "NEIGHBORHOOD"
  | "STREET"
  | "EXACT_POINT";

export type PaymentStatus =
  | "PENDING"
  | "SUCCESS"
  | "FAILED"
  | "CANCELLED"
  | "VERIFYING"
  | "UNKNOWN"
  | "REFUNDED";

/** Metadata only; binaries are served via the public image redirect endpoint. */
export interface AdvertisementImageDto {
  imageId: string;
  contentType: string;
  sizeBytes: number;
  sortOrder: number;
}

/** Public view: phone is always masked and owner/pet identifiers are omitted. */
export interface PublicAdvertisementDto {
  publicId: string;
  advertisementType: AdvertisementType;
  status: AdvertisementStatus;
  species: Species;
  breedId: string | null;
  animalName: string | null;
  sex: AnimalSex;
  color: string | null;
  distinguishingCharacteristics: string | null;
  description: string;
  /** ISO instant. */
  incidentAt: string;
  country: string;
  city: string;
  area: string | null;
  latitude: number | null;
  longitude: number | null;
  locationPrecision: LocationPrecision;
  contactMethod: ContactMethod;
  maskedContactPhone: string | null;
  rewardAmountIrr: number | null;
  publishedAt: string | null;
  expiresAt: string | null;
  resolvedAt: string | null;
  images: AdvertisementImageDto[];
}

/** Owner view returned by `/api/v1/lost-found/ads` and its detail endpoint. */
export interface ManagedAdvertisementDto {
  publicId: string;
  advertisementType: AdvertisementType;
  status: AdvertisementStatus;
  petId: string | null;
  species: Species;
  breedId: string | null;
  animalName: string | null;
  sex: AnimalSex;
  color: string | null;
  distinguishingCharacteristics: string | null;
  description: string;
  incidentAt: string;
  country: string;
  city: string;
  area: string | null;
  latitude: number | null;
  longitude: number | null;
  locationPrecision: LocationPrecision;
  contactMethod: ContactMethod;
  contactPhoneE164: string | null;
  rewardAmountIrr: number | null;
  includeInSearch: boolean;
  publishedAt: string | null;
  expiresAt: string | null;
  resolvedAt: string | null;
  closedAt: string | null;
  createdAt: string;
  updatedAt: string;
  version: number;
  images: AdvertisementImageDto[];
}

/**
 * Mirrors `UpdateAdvertisementRequest`. The backend validates description,
 * incidentAt, country and city as required; all other fields are optional.
 * Type, species, breed, pet link and status are immutable through PATCH.
 */
export interface UpdateAdvertisementDto {
  animalName?: string;
  sex?: AnimalSex | null;
  color?: string;
  distinguishingCharacteristics?: string;
  description: string;
  incidentAt: string;
  country: string;
  city: string;
  area?: string;
  latitude?: number | null;
  longitude?: number | null;
  locationPrecision?: LocationPrecision | null;
  contactMethod?: ContactMethod | null;
  contactPhoneE164?: string;
  rewardAmountIrr?: number | null;
}

export interface ResolveAdvertisementDto {
  note?: string;
}

export interface ContactRevealResponse {
  phone: string;
  note: string;
}

/** Mirrors the Payment module `PaymentResponse` returned by the lost-ad payment initiation. */
export interface PaymentResponse {
  transactionId: string;
  status: PaymentStatus;
  amount: number | null;
  currency: string | null;
  gatewayAuthority: string | null;
  gatewayUrl: string | null;
}

export interface PublicAdvertisementListParams {
  type?: AdvertisementType;
  species?: Species;
  city?: string;
  area?: string;
  breedId?: string;
  sex?: AnimalSex;
  from?: string;
  to?: string;
  q?: string;
  page?: number;
  size?: number;
  /** Spring Data sort expression, e.g. `publishedAt,desc`. */
  sort?: string;
}

export interface MyAdvertisementListParams {
  page?: number;
  size?: number;
  sort?: string;
}
