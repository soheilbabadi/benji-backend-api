import apiClient from "@/lib/axios";
import type {
  UpdateUserProfileDto,
  UserAvatarDto,
  UserProfileDto,
} from "../types/user.types";
import { USER_ENDPOINTS } from "./user.endpoints";

export const userService = {
  getMe: async (): Promise<UserProfileDto> => {
    const response = await apiClient.get<UserProfileDto>(USER_ENDPOINTS.me);
    return response.data;
  },

  updateMe: async (data: UpdateUserProfileDto): Promise<UserProfileDto> => {
    const response = await apiClient.patch<UserProfileDto>(
      USER_ENDPOINTS.me,
      data,
    );
    return response.data;
  },

  /** Current avatar state (key + fresh presigned URL) of the signed-in user. */
  getMyAvatar: async (): Promise<UserAvatarDto> => {
    const response = await apiClient.get<UserAvatarDto>(USER_ENDPOINTS.meAvatar);
    return response.data;
  },

  /**
   * Uploads or replaces the signed-in user's avatar.
   *
   * The backend expects `multipart/form-data` with a single `file` field. The
   * shared Axios instance defaults to `application/json`, and Axios would
   * JSON-stringify a FormData body if that default survived, so the multipart
   * content type is set explicitly here; the browser then supplies the boundary.
   */
  uploadMyAvatar: async (file: File): Promise<UserAvatarDto> => {
    const formData = new FormData();
    formData.append("file", file);

    const response = await apiClient.post<UserAvatarDto>(
      USER_ENDPOINTS.meAvatar,
      formData,
      { headers: { "Content-Type": "multipart/form-data" } },
    );
    return response.data;
  },
};
