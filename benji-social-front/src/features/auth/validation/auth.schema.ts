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

/** The code is 4-8 digits per the backend contract (configured at 6). */
export const otpCodeSchema = z
  .string()
  .transform((value) => value.replace(/[۰-۹]/g, (d) => String("۰۱۲۳۴۵۶۷۸۹".indexOf(d))))
  .transform((value) => value.replace(/[٠-٩]/g, (d) => String("٠١٢٣٤٥٦٧٨٩".indexOf(d))))
  .transform((value) => value.replace(/\D/g, ""))
  .pipe(
    z.string().regex(/^\d{4,8}$/, "کد باید ۴ تا ۸ رقم باشد."),
  );

export const mobileStepSchema = z.object({
  mobile: mobileSchema,
});

export const otpStepSchema = z.object({
  code: otpCodeSchema,
});

export type MobileStepValues = z.infer<typeof mobileStepSchema>;
export type OtpStepValues = z.infer<typeof otpStepSchema>;