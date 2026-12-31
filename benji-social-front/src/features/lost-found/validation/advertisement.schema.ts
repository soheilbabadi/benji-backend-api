import { z } from "zod";

/**
 * Zod schema for editing an owned advertisement, mirroring the backend
 * `UpdateAdvertisementRequest`. The backend validates `description`,
 * `incidentAt`, `country` and `city` as required; the remaining fields are
 * optional and follow the same length/range rules as the request DTO.
 * Backend validation stays authoritative.
 */

const optionalText = (max: number, message: string) =>
  z.string().trim().max(max, message).optional().or(z.literal(""));

export const editAdvertisementSchema = z.object({
  animalName: optionalText(100, "نام حیوان باید حداکثر ۱۰۰ نویسه باشد."),
  sex: z.enum(["MALE", "FEMALE", "UNKNOWN"]).optional().or(z.literal("")),
  color: optionalText(100, "رنگ باید حداکثر ۱۰۰ نویسه باشد."),
  distinguishingCharacteristics: optionalText(
    1000,
    "ویژگی‌های متمایزکننده باید حداکثر ۱۰۰۰ نویسه باشد.",
  ),
  description: z
    .string()
    .trim()
    .min(1, "توضیحات آگهی را وارد کنید.")
    .max(2000, "توضیحات باید حداکثر ۲۰۰۰ نویسه باشد."),
  incidentAt: z
    .string()
    .min(1, "تاریخ و ساعت حادثه را وارد کنید.")
    .refine((value) => {
      const parsed = new Date(value);
      return !Number.isNaN(parsed.getTime()) && parsed.getTime() <= Date.now();
    }, "تاریخ حادثه نمی‌تواند در آینده باشد."),
  country: z
    .string()
    .trim()
    .min(1, "کشور را وارد کنید.")
    .max(64, "کشور باید حداکثر ۶۴ نویسه باشد."),
  city: z
    .string()
    .trim()
    .min(1, "شهر را وارد کنید.")
    .max(100, "شهر باید حداکثر ۱۰۰ نویسه باشد."),
  area: optionalText(150, "محله باید حداکثر ۱۵۰ نویسه باشد."),
  latitude: z
    .string()
    .trim()
    .refine(
      (value) => value === "" || (Number.isFinite(Number(value)) && Number(value) >= -90 && Number(value) <= 90),
      "عرض جغرافیایی باید عددی بین ۹۰- تا ۹۰ باشد.",
    )
    .optional()
    .or(z.literal("")),
  longitude: z
    .string()
    .trim()
    .refine(
      (value) =>
        value === "" || (Number.isFinite(Number(value)) && Number(value) >= -180 && Number(value) <= 180),
      "طول جغرافیایی باید عددی بین ۱۸۰- تا ۱۸۰ باشد.",
    )
    .optional()
    .or(z.literal("")),
  locationPrecision: z
    .enum(["COUNTRY", "CITY", "NEIGHBORHOOD", "STREET", "EXACT_POINT"])
    .optional()
    .or(z.literal("")),
  contactMethod: z.enum(["PHONE", "IN_APP"]).optional().or(z.literal("")),
  contactPhoneE164: z
    .string()
    .trim()
    .regex(/^\+?[0-9]{7,20}$/, "شماره تماس باید بین ۷ تا ۲۰ رقم باشد (مثال: +989121234567).")
    .optional()
    .or(z.literal("")),
  rewardAmountIrr: z
    .string()
    .trim()
    .refine(
      (value) => value === "" || (Number.isFinite(Number(value)) && Number(value) > 0),
      "مبلغ جایزه باید عددی بزرگ‌تر از صفر باشد.",
    )
    .optional()
    .or(z.literal("")),
});

export type EditAdvertisementFormValues = z.infer<typeof editAdvertisementSchema>;

/** Zod schema for the public Lost advertisements filter form. */
export const advertisementFiltersSchema = z.object({
  q: z.string().trim().max(200, "عبارت جستجو باید حداکثر ۲۰۰ نویسه باشد."),
  species: z.enum(["DOG", "CAT"]).optional().or(z.literal("")),
  sex: z.enum(["MALE", "FEMALE", "UNKNOWN"]).optional().or(z.literal("")),
  city: z.string().trim().max(100, "نام شهر باید حداکثر ۱۰۰ نویسه باشد."),
  area: z.string().trim().max(150, "نام محله باید حداکثر ۱۵۰ نویسه باشد."),
  from: z.string().regex(/^(\d{4}-\d{2}-\d{2})?$/, "تاریخ شروع معتبر نیست."),
  to: z.string().regex(/^(\d{4}-\d{2}-\d{2})?$/, "تاریخ پایان معتبر نیست."),
});


export type AdvertisementFilterFormValues = z.infer<typeof advertisementFiltersSchema>;


/** Body of `POST /api/v1/lost-found/ads/{publicId}/resolve` (note is optional, max 500). */
export const resolveAdvertisementSchema = z.object({
  note: z
    .string()
    .trim()
    .max(500, "یادداشت باید حداکثر ۵۰۰ نویسه باشد.")
    .optional()
    .or(z.literal("")),
});

export type ResolveAdvertisementFormValues = z.infer<typeof resolveAdvertisementSchema>;

