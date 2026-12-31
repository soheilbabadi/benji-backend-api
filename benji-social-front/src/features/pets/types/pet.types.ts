/**
 * Pet DTOs mirroring the backend Swagger contract (`PetResponse`,
 * `PetSummary`, `CreatePetRequest`, `UpdatePetRequest` and the five section
 * PATCH DTOs). Enums match the backend value objects exactly.
 */

export type PetSpecies = "DOG" | "CAT";

export type PetSex = "MALE" | "FEMALE" | "UNKNOWN";

export type PetStatus =
  | "ACTIVE"
  | "LOST"
  | "FOUND"
  | "REHOMED"
  | "ARCHIVED"
  | "DECEASED";

export type BodySize = "SMALL" | "MEDIUM" | "LARGE" | "UNKNOWN";

export type CoatLength = "SHORT" | "MEDIUM" | "LONG" | "UNKNOWN";

export type ActivityLevel = "LOW" | "MEDIUM" | "HIGH" | "UNKNOWN";

export type FoodType = "DRY" | "WET" | "HOMEMADE" | "MIXED";

export type AcquisitionMethod = "ADOPTION" | "PURCHASE" | "RESCUE" | "OTHER";

/** Lightweight list shape returned by `GET /api/v1/pets`. */
export interface PetSummaryDto {
  id: string;
  name: string;
  species: PetSpecies;
  breedName: string | null;
  status: PetStatus;
  city: string | null;
  hasPhoto: boolean;
}

/** Full owner view returned by `GET /api/v1/pets/{id}` and mutations. */
export interface PetDto {
  id: string;
  name: string;
  species: PetSpecies;
  breedId: string | null;
  breedName: string | null;
  sex: PetSex | null;
  dateOfBirth: string | null;
  birthDateEstimated: boolean | null;
  /** Computed age as an ISO-8601 duration, e.g. "P2Y3M". */
  age: string | null;
  color: string | null;
  currentWeightKg: number | null;
  microchipNumber: string | null;
  neutered: boolean | null;
  coatColor: string | null;
  city: string | null;
  bio: string | null;
  status: PetStatus;
  hasPhoto: boolean;
  heightCm: number | null;
  bodySize: BodySize | null;
  eyeColor: string | null;
  coatLength: CoatLength | null;
  physicalDescription: string | null;
  identificationTag: string | null;
  registrationNumber: string | null;
  cityLicenseNumber: string | null;
  activityLevel: ActivityLevel | null;
  temperament: string[];
  socialBehavior: string | null;
  goodWithChildren: boolean | null;
  goodWithOtherPets: boolean | null;
  behavioralNotes: string | null;
  dietType: string | null;
  foodType: FoodType | null;
  foodBrand: string | null;
  dailyMealCount: number | null;
  dailyFoodAmountGrams: number | null;
  dietaryRestrictions: string | null;
  acquisitionDate: string | null;
  acquisitionMethod: AcquisitionMethod | null;
  originDescription: string | null;
  createdAt: string;
  updatedAt: string;
}

/** `POST /api/v1/pets` — only name and species are required. */
export interface CreatePetDto {
  name: string;
  species: PetSpecies;
  breedId?: string | null;
  sex?: PetSex | null;
  dateOfBirth?: string | null;
  birthDateEstimated?: boolean | null;
  color?: string | null;
  weightKg?: number | null;
  microchipNumber?: string | null;
  neutered?: boolean | null;
  coatColor?: string | null;
  city?: string | null;
  bio?: string | null;
  heightCm?: number | null;
  bodySize?: BodySize | null;
  eyeColor?: string | null;
  coatLength?: CoatLength | null;
  physicalDescription?: string | null;
  identificationTag?: string | null;
  registrationNumber?: string | null;
  cityLicenseNumber?: string | null;
  activityLevel?: ActivityLevel | null;
  temperament?: string[] | null;
  socialBehavior?: string | null;
  goodWithChildren?: boolean | null;
  goodWithOtherPets?: boolean | null;
  behavioralNotes?: string | null;
  dietType?: string | null;
  foodType?: FoodType | null;
  foodBrand?: string | null;
  dailyMealCount?: number | null;
  dailyFoodAmountGrams?: number | null;
  dietaryRestrictions?: string | null;
  acquisitionDate?: string | null;
  acquisitionMethod?: AcquisitionMethod | null;
  originDescription?: string | null;
}

/** `PATCH /api/v1/pets/{id}` — legacy whole-profile update; null = unchanged. */
export interface UpdatePetDto {
  name?: string | null;
  breedId?: string | null;
  sex?: PetSex | null;
  dateOfBirth?: string | null;
  birthDateEstimated?: boolean | null;
  color?: string | null;
  weightKg?: number | null;
  microchipNumber?: string | null;
  neutered?: boolean | null;
  coatColor?: string | null;
  city?: string | null;
  bio?: string | null;
  heightCm?: number | null;
  bodySize?: BodySize | null;
  eyeColor?: string | null;
  coatLength?: CoatLength | null;
  physicalDescription?: string | null;
  identificationTag?: string | null;
  registrationNumber?: string | null;
  cityLicenseNumber?: string | null;
  activityLevel?: ActivityLevel | null;
  temperament?: string[] | null;
  socialBehavior?: string | null;
  goodWithChildren?: boolean | null;
  goodWithOtherPets?: boolean | null;
  behavioralNotes?: string | null;
  dietType?: string | null;
  foodType?: FoodType | null;
  foodBrand?: string | null;
  dailyMealCount?: number | null;
  dailyFoodAmountGrams?: number | null;
  dietaryRestrictions?: string | null;
  acquisitionDate?: string | null;
  acquisitionMethod?: AcquisitionMethod | null;
  originDescription?: string | null;
}

/** `PATCH /api/v1/pets/{id}/basic-info`. */
export interface UpdateBasicInfoDto {
  name?: string | null;
  breedId?: string | null;
  sex?: PetSex | null;
  dateOfBirth?: string | null;
  birthDateEstimated?: boolean | null;
  coatColor?: string | null;
  neutered?: boolean | null;
  color?: string | null;
  city?: string | null;
  bio?: string | null;
}

/** `PATCH /api/v1/pets/{id}/physical`. */
export interface UpdatePhysicalDto {
  currentWeightKg?: number | null;
  heightCm?: number | null;
  bodySize?: BodySize | null;
  eyeColor?: string | null;
  coatLength?: CoatLength | null;
  physicalDescription?: string | null;
}

/** `PATCH /api/v1/pets/{id}/identification`. */
export interface UpdateIdentificationDto {
  microchipNumber?: string | null;
  identificationTag?: string | null;
  registrationNumber?: string | null;
  cityLicenseNumber?: string | null;
}

/** `PATCH /api/v1/pets/{id}/behavior`. */
export interface UpdateBehaviorDto {
  activityLevel?: ActivityLevel | null;
  temperament?: string[] | null;
  socialBehavior?: string | null;
  goodWithChildren?: boolean | null;
  goodWithOtherPets?: boolean | null;
  behavioralNotes?: string | null;
}

/** `PATCH /api/v1/pets/{id}/nutrition`. */
export interface UpdateNutritionDto {
  dietType?: string | null;
  foodType?: FoodType | null;
  foodBrand?: string | null;
  dailyMealCount?: number | null;
  dailyFoodAmountGrams?: number | null;
  dietaryRestrictions?: string | null;
}

/** `GET /api/v1/pets/{id}/photo-url` response. */
export interface PetPhotoUrlDto {
  url: string;
}

/** `GET /api/v1/pets/breeds` response item. Descriptive attributes are null
 * for MIXED/UNKNOWN sentinels and breeds absent from the source data. */
export interface BreedDto {
  id: string;
  name: string;
  mixed: boolean;
  unknown: boolean;
  category: string | null;
  description: string | null;
  minWeight: number | null;
  maxWeight: number | null;
  minExpectancy: number | null;
  maxExpectancy: number | null;
  popularity: number | null;
  temperament: string | null;
}