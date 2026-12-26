import type { StoredAuthTokens } from "@/lib/token-storage";
import type { AuthResponseDto } from "../types/auth.types";

export function toStoredAuthTokens(response: AuthResponseDto): StoredAuthTokens {
  return {
    accessToken: response.accessToken,
    refreshToken: response.refreshToken,
    expiresAt: Date.now() + response.expiresInSeconds * 1000,
    userId: response.userId,
  };
}
