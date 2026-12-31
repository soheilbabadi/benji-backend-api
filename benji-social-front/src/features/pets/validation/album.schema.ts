import { z } from "zod";

/**
 * Album create/edit form schema, mirroring the backend `CreateAlbumRequest`
 * and `UpdateAlbumRequest`: name is required (1–100 chars), description is
 * optional (max 500).
 */
export const albumFormSchema = z.object({
  name: z
    .string()
    .trim()
    .min(1, "نام آلبوم را وارد کنید.")
    .max(100, "نام آلبوم باید حداکثر ۱۰۰ نویسه باشد."),
  description: z
    .string()
    .trim()
    .max(500, "توضیح آلبوم باید حداکثر ۵۰۰ نویسه باشد.")
    .optional()
    .or(z.literal("")),
});

export type AlbumFormValues = z.infer<typeof albumFormSchema>;

/** Empty form values for the create-album dialog. */
export const emptyAlbumFormValues: AlbumFormValues = {
  name: "",
  description: "",
};

/**
 * Album photo upload contract, mirroring the backend `ImageValidator`:
 * JPEG, PNG or WebP only, at most 10 MB per file, at most 20 files per
 * request. The backend additionally sniffs magic bytes, so the browser
 * `File.type` is only a first-line check.
 */
export const ALBUM_PHOTO_MAX_BYTES = 10 * 1024 * 1024;
export const ALBUM_PHOTO_MAX_FILES = 20;

export const ALBUM_PHOTO_ACCEPTED_MIME_TYPES = [
  "image/jpeg",
  "image/png",
  "image/webp",
] as const;

/** Value for the file input's `accept` attribute. */
export const ALBUM_PHOTO_ACCEPT_ATTRIBUTE =
  ALBUM_PHOTO_ACCEPTED_MIME_TYPES.join(",");

/** Validates a picked file, returning the first Persian error message or null. */
export function validateAlbumPhotoFile(file: File): string | null {
  if (file.size === 0) {
    return "فایل انتخاب‌شده خالی است.";
  }
  if (file.size > ALBUM_PHOTO_MAX_BYTES) {
    return "حجم تصویر نباید بیشتر از ۱۰ مگابایت باشد.";
  }
  if (
    !(ALBUM_PHOTO_ACCEPTED_MIME_TYPES as readonly string[]).includes(file.type)
  ) {
    return "فقط تصویر با فرمت JPEG، PNG یا WebP مجاز است.";
  }
  return null;
}

/** Validates a picked batch, returning the first error message or null. */
export function validateAlbumPhotoFiles(files: File[]): string | null {
  if (files.length === 0) {
    return "لطفاً دست‌کم یک تصویر انتخاب کنید.";
  }
  if (files.length > ALBUM_PHOTO_MAX_FILES) {
    return `حداکثر ${ALBUM_PHOTO_MAX_FILES} تصویر در هر ارسال مجاز است.`;
  }
  for (const file of files) {
    const error = validateAlbumPhotoFile(file);
    if (error) {
      return error;
    }
  }
  return null;
}