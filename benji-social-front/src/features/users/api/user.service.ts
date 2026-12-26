import apiClient from "@/lib/axios";
import type { UpdateUserProfileDto, UserProfileDto } from "../types/user.types";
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
};
