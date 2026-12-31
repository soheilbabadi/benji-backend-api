import { z } from "zod";

/**
 * Create-pet form schema. Mirrors the backend `CreatePetRequest`: only name
 * and species are required; every other field is optional and matches the
 * backend's size/range constraints where they are user-visible.
 */
export const createPetSchema = z.object({
  name: z
    .string()
    .trim()
    .min(1, "نام حیوان را وارد کنید.")
    .max(100, "نام باید حداکثر ۱۰۰ نویسه باشد."),
  species: z.enum(["DOG", "CAT"], {
    error: "نوع حیوان را انتخاب کنید.",
  }),
  breedId: z.string().uuid("نژاد انتخاب‌شده معتبر نیست.").optional().or(z.literal("")),
  sex: z.enum(["MALE", "FEMALE", "UNKNOWN"]).optional().or(z.literal("")),
  dateOfBirth: z
    .string()
    .regex(/^\d{4}-\d{2}-\d{2}$/, "تاریز تولد باید فرمت YYYY-MM-DD باشد.")
    .optional()
    .or(z.literal("")),
  birthDateEstimated: z.boolean().optional(),
  color: z.string().trim().max(50).optional().or(z.literal("")),
  weightKg: z
    .number()
    .min(0, "وزن نمی‌تواند منفی باشد.")
    .max(200, "وزن باید کمتر از ۲۰۰ کیلوگرم باشد.")
    .optional()
    .nullable(),
  microchipNumber: z
    .string()
    .trim()
    .regex(/^[A-Za-z0-9]{10,15}$/, "شناسنامه میکروچپ باید ۱۰ تا ۱۵ نویسه انگلیسی/عددی باشد.")
    .optional()
    .or(z.literal("")),
  neutered: z.boolean().optional(),
  coatColor: z.string().trim().max(50).optional().or(z.literal("")),
  city: z.string().trim().max(100).optional().or(z.literal("")),
  bio: z.string().trim().max(500).optional().or(z.literal("")),
  heightCm: z
    .number()
    .min(0.1)
    .max(300)
    .optional()
    .nullable(),
  bodySize: z.enum(["SMALL", "MEDIUM", "LARGE", "UNKNOWN"]).optional(),
  eyeColor: z.string().trim().max(50).optional().or(z.literal("")),
  coatLength: z.enum(["SHORT", "MEDIUM", "LONG", "UNKNOWN"]).optional(),
  physicalDescription: z.string().trim().max(1000).optional().or(z.literal("")),
  identificationTag: z.string().trim().max(100).optional().or(z.literal("")),
  registrationNumber: z.string().trim().max(100).optional().or(z.literal("")),
  cityLicenseNumber: z.string().trim().max(100).optional().or(z.literal("")),
  activityLevel: z.enum(["LOW", "MEDIUM", "HIGH", "UNKNOWN"]).optional(),
  temperament: z
    .array(z.string().trim().min(1).max(50))
    .max(20, "حداکثر ۲۰ ویژگی رفتاری مجاز است.")
    .optional(),
  socialBehavior: z.string().trim().max(500).optional().or(z.literal("")),
  goodWithChildren: z.boolean().optional(),
  goodWithOtherPets: z.boolean().optional(),
  behavioralNotes: z.string().trim().max(1000).optional().or(z.literal("")),
  dietType: z.string().trim().max(100).optional().or(z.literal("")),
  foodType: z.enum(["DRY", "WET", "HOMEMADE", "MIXED"]).optional(),
  foodBrand: z.string().trim().max(100).optional().or(z.literal("")),
  dailyMealCount: z
    .number()
    .int()
    .min(1, "تعداد وعده باید حداقل ۱ باشد.")
    .max(12, "تعداد وعده باید حداکثر ۱۲ باشد.")
    .optional()
    .nullable(),
  dailyFoodAmountGrams: z
    .number()
    .int()
    .min(1)
    .max(100000)
    .optional()
    .nullable(),
  dietaryRestrictions: z.string().trim().max(500).optional().or(z.literal("")),
  acquisitionDate: z
    .string()
    .regex(/^\d{4}-\d{2}-\d{2}$/, "تاریخ دریافت باید فرمت YYYY-MM-DD باشد.")
    .optional()
    .or(z.literal("")),
  acquisitionMethod: z
    .enum(["ADOPTION", "PURCHASE", "RESCUE", "OTHER"])
    .optional(),
  originDescription: z.string().trim().max(500).optional().or(z.literal("")),
});

export type CreatePetFormValues = z.infer<typeof createPetSchema>;

/** Empty form values for the create-pet dialog. Selects default to "" so
 * MUI does not warn about an out-of-range value before the user picks one. */
export const emptyCreatePetValues: CreatePetFormValues = {
  name: "",
  species: "DOG",
  breedId: "",
  sex: "",
  dateOfBirth: "",
};