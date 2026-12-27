import { z } from "zod";

/**
 * Mobile validation. The backend accepts E.164 numbers of any country
 * (default country code 98). We accept a leading `+`, 09 national format, or
 * plain digits, then normalize. Minimum 8, maximum 15 digits (E.164 rules,
 * matching the backend's `MobileNumberNormalizer`).
 */
export const mobileSchema = z
  .string()
  .trim()
  .min(1, "شماره موبایل را وارد کنید.")
  .transform((value) => value.replace(/[۰-۹]/g, (d) => String("۰۱۲۳۴۵۶۷۸۹".indexOf(d))))
  .transform((value) => value.replace(/[٠-٩]/g, (d) => String("٠١٢٣٤٥٦٧٨٩".indexOf(d))))
  .transform((value) => value.replace(/[\s\-().]/g, ""))
  .pipe(
    z
      .string()
      .regex(/^\+?\d{8,15}$/, "شماره موبایل معتبر نیست."),
  );

/**
 * Email validation for the signup/login flow. The backend treats email as the
 * primary identifier (lowercased, unique among live accounts), so we validate
 * the shape here; the backend's `@Email` check remains the source of truth.
 */
export const emailSchema = z
  .string()
  .trim()
  .toLowerCase()
  .min(1, "ایمیل را وارد کنید.")
  .max(254, "ایمیل باید حداکثر ۲۵۴ کاراکتر باشد.")
  .email("ایمیل معتبر نیست.");

/** The code is 4-8 digits per the backend contract (configured at 6). */
export const otpCodeSchema = z
  .string()
  .transform((value) => value.replace(/[۰-۹]/g, (d) => String("۰۱۲۳۴۵۶۷۸۹".indexOf(d))))
  .transform((value) => value.replace(/[٠-٩]/g, (d) => String("٠١٢٣٤٥٦٧٨٩".indexOf(d))))
  .transform((value) => value.replace(/\D/g, ""))
  .pipe(
    z.string().regex(/^\d{4,8}$/, "کد باید ۴ تا ۸ رقم باشد."),
  );

export const otpStepSchema = z.object({
  code: otpCodeSchema,
});

/**
 * An optional phone: empty (untouched field) is allowed; when present it must
 * be a valid mobile number. The backend treats phone as a secondary, optional
 * attribute attached to the account on first sign-in.
 */
export const optionalPhoneSchema = z
  .string()
  .trim()
  .pipe(
    z.union([
      z.literal(""),
      mobileSchema,
    ]),
  );

/**
 * Email-identifier step: the email (the signup/login handle) plus an optional
 * phone, attached to the account on first sign-in.
 */
export const emailStepSchema = z.object({
  email: emailSchema,
  phone: optionalPhoneSchema,
});

export type OtpStepValues = z.infer<typeof otpStepSchema>;
export type EmailStepValues = z.infer<typeof emailStepSchema>;