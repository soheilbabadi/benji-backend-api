export interface UserProfileDto {
  userId: string;
  name?: string;
  username?: string;
  email?: string;
  city?: string;
  country?: string;
  bio?: string;
  phone?: string;
  website?: string;
  birthDate?: string;
  gender?: string;
  avatarUrl?: string;
  createdAt?: string;
  updatedAt?: string;
}

/**
 * Mirrors the backend `UpdateUserProfileRequest` for PATCH /api/users/profile/me.
 * Every field is optional: only supplied fields are applied. Sending a value
 * that is blank clears that field; omitting a field leaves it untouched.
 *
 * The backend does NOT accept the mobile number here (it is the account
 * identifier); `phone` is the optional secondary contact number.
 */
export interface UpdateUserProfileDto {
  name?: string;
  username?: string;
  email?: string;
  city?: string;
  country?: string;
  bio?: string;
  phone?: string;
  website?: string;
  birthDate?: string;
  gender?: string;
}

/**
 * Mirrors the backend `UserAvatarService.AvatarDto` returned by the avatar
 * endpoints. `objectKey` is the backend-generated storage key and `url` is a
 * short-lived presigned GET URL (null when no avatar is set).
 */
export interface UserAvatarDto {
  objectKey: string | null;
  url: string | null;
}
