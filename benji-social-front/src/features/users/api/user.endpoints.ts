export const USER_ENDPOINTS = {
  me: "/api/users/profile/me",
  meAvatar: "/api/users/profile/me/avatar",
  profileByUsername: (username: string) =>
    `/api/users/profile/${encodeURIComponent(username)}`,
  avatarByUsername: (username: string) =>
    `/api/users/profile/${encodeURIComponent(username)}/avatar`,
} as const;
