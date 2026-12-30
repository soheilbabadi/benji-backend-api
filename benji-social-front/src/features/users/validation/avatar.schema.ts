import { z } from "zod";

/**
 * Avatar upload contract, mirroring the backend enforcement in
 * `DefaultUserAvatarService`: JPEG, PNG or WebP only, non-empty, at most 5 MB.
 * The backend additionally sniffs magic bytes and requires them to match the
 * declared content type, so the browser `File.type` is only a first-line check.
 */
export const AVATAR_MAX_BYTES = 5 * 1024 * 1024;

export const AVATAR_ACCEPTED_MIME_TYPES = [
  "image/jpeg",
  "image/png",
  "image/webp",
] as const;

/** Value for the file input's `accept` attribute. */
export const AVATAR_ACCEPT_ATTRIBUTE = AVATAR_ACCEPTED_MIME_TYPES.join(",");

export const avatarFileSchema = z
  .instanceof(File, { message: "لطفاً یک فایل تصویر انتخاب کنید." })
  .refine((file) => file.size > 0, {
    message: "فایل انتخاب‌شده خالی است.",
  })
  .refine((file) => file.size <= AVATAR_MAX_BYTES, {
    message: "حجم تصویر نباید بیشتر از ۵ مگابایت باشد.",
  })
  .refine(
    (file) =>
      (AVATAR_ACCEPTED_MIME_TYPES as readonly string[]).includes(file.type),
    {
      message: "فقط تصویر با فرمت JPEG، PNG یا WebP مجاز است.",
    },
  );

export type AvatarFile = z.infer<typeof avatarFileSchema>;

/** Validate a picked file, returning the first Persian error message or null. */
export function validateAvatarFile(file: File): string | null {
  const result = avatarFileSchema.safeParse(file);
  if (result.success) {
    return null;
  }
  return result.error.issues[0]?.message ?? "فایل تصویر معتبر نیست.";
}
