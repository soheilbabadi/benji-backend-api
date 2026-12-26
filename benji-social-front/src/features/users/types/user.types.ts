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
