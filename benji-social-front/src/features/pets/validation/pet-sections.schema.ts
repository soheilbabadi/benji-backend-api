import { z } from "zod";

/**
 * Zod schemas for the editable pet profile sections, mirroring the backend
 * PATCH DTOs (`UpdateBasicInfoRequest`, `UpdatePhysicalRequest`,
 * `UpdateBehaviorRequest`, `UpdateIdentificationRequest`,
 * `UpdateNutritionRequest`). Empty strings are allowed: the backend treats a
 * blank string as "clear this optional field".
 */

export const basicInfoSchema = z.object({
  name: z
    .string()
    .trim()
    .min(1, "نام حیوان را وارد کنید.")
    .max(100, "نام باید حداکثر ۱۰۰ نویسه باشد."),
  breedId: z.string().uuid("نژاد انتخاب‌شده معتبر نیست.").optional().or(z.literal("")),
  sex: z.enum(["MALE", "FEMALE", "UNKNOWN"]).optional().or(z.literal("")),
  dateOfBirth: z
    .string()
    .regex(/^\d{4}-\d{2}-\d{2}$/, "تاریخ تولد باید فرمت YYYY-MM-DD باشد.")
    .optional()
    .or(z.literal("")),
  birthDateEstimated: z.boolean().optional(),
  coatColor: z.string().trim().max(50).optional().or(z.literal("")),
  neutered: z.boolean().optional(),
  color: z.string().trim().max(50).optional().or(z.literal("")),
  city: z.string().trim().max(100).optional().or(z.literal("")),
  bio: z.string().trim().max(500).optional().or(z.literal("")),
});

export type BasicInfoFormValues = z.infer<typeof basicInfoSchema>;

/**
 * Numeric form field. The browser's number input holds strings (and "" when
 * emptied), so the field accepts `string | number`; the form values keep that
 * shape and the submit handler normalizes to a number (or omits the field
 * when blank) before sending to the backend. A bare `z.number()` would reject
 * the string with "Invalid input: expected number, received string".
 */
/** Parses a numeric form value: "" stays "", a numeric string becomes a
 * number, NaN stays NaN so the range refine can reject it. */
const parseNumeric = (value: string | number): number | "" => {
  if (typeof value === "string") {
    const trimmed = value.trim();
    if (trimmed === "") {
      return "";
    }
    const parsed = Number(trimmed);
    return Number.isNaN(parsed) ? Number.NaN : parsed;
  }
  return value;
};

const numericField = (message: string) =>
  z
    .union([z.number(), z.string()])
    .refine((v) => {
      const parsed = parseNumeric(v);
      return parsed === "" || !Number.isNaN(parsed);
    }, { message });

export const physicalSchema = z.object({
  currentWeightKg: numericField("وزن باید یک عدد باشد.")
    .refine((v) => {
      const parsed = parseNumeric(v);
      return parsed === "" || (typeof parsed === "number" && parsed >= 0 && parsed <= 200);
    }, {
      message: "وزن باید بین ۰ و ۲۰۰ کیلوگرم باشد.",
    }),
  heightCm: numericField("قد باید یک عدد باشد.")
    .refine((v) => {
      const parsed = parseNumeric(v);
      return parsed === "" || (typeof parsed === "number" && parsed >= 1 && parsed <= 300);
    }, {
      message: "قد باید بین ۱ و ۳۰۰ سانتی‌متر باشد.",
    }),
  bodySize: z.enum(["SMALL", "MEDIUM", "LARGE", "UNKNOWN"]).optional().or(z.literal("")),
  eyeColor: z.string().trim().max(50).optional().or(z.literal("")),
  coatLength: z.enum(["SHORT", "MEDIUM", "LONG", "UNKNOWN"]).optional().or(z.literal("")),
  physicalDescription: z.string().trim().max(1000).optional().or(z.literal("")),
});

export type PhysicalFormValues = z.infer<typeof physicalSchema>;

export const behaviorSchema = z.object({
  activityLevel: z.enum(["LOW", "MEDIUM", "HIGH", "UNKNOWN"]).optional().or(z.literal("")),
  temperament: z
    .array(z.string().trim().min(1).max(50))
    .max(20, "حداکثر ۲۰ ویژگی رفتاری مجاز است.")
    .optional(),
  socialBehavior: z.string().trim().max(500).optional().or(z.literal("")),
  goodWithChildren: z.boolean().optional(),
  goodWithOtherPets: z.boolean().optional(),
  behavioralNotes: z.string().trim().max(1000).optional().or(z.literal("")),
});

export type BehaviorFormValues = z.infer<typeof behaviorSchema>;

export const identificationSchema = z.object({
  microchipNumber: z
    .string()
    .trim()
    .regex(/^[A-Za-z0-9]{10,15}$/, "شناسنامه میکروچپ باید ۱۰ تا ۱۵ نویسه انگلیسی/عددی باشد.")
    .optional()
    .or(z.literal("")),
  identificationTag: z.string().trim().max(100).optional().or(z.literal("")),
  registrationNumber: z.string().trim().max(100).optional().or(z.literal("")),
  cityLicenseNumber: z.string().trim().max(100).optional().or(z.literal("")),
});

export type IdentificationFormValues = z.infer<typeof identificationSchema>;

export const nutritionSchema = z.object({
  dietType: z.string().trim().max(100).optional().or(z.literal("")),
  foodType: z.enum(["DRY", "WET", "HOMEMADE", "MIXED"]).optional().or(z.literal("")),
  foodBrand: z.string().trim().max(100).optional().or(z.literal("")),
  dailyMealCount: numericField("تعداد وعده باید یک عدد باشد.")
    .refine((v) => {
      const parsed = parseNumeric(v);
      return (
        parsed === "" ||
        (typeof parsed === "number" && Number.isInteger(parsed) && parsed >= 1 && parsed <= 12)
      );
    }, {
      message: "تعداد وعده باید بین ۱ و ۱۲ باشد.",
    }),
  dailyFoodAmountGrams: numericField("مقدار غذا باید یک عدد باشد.")
    .refine((v) => {
      const parsed = parseNumeric(v);
      return (
        parsed === "" ||
        (typeof parsed === "number" &&
          Number.isInteger(parsed) &&
          parsed >= 1 &&
          parsed <= 100000)
      );
    }, {
      message: "مقدار غذا باید بین ۱ و ۱۰۰۰۰۰ گرم باشد.",
    }),
  dietaryRestrictions: z.string().trim().max(500).optional().or(z.literal("")),
});

export type NutritionFormValues = z.infer<typeof nutritionSchema>;