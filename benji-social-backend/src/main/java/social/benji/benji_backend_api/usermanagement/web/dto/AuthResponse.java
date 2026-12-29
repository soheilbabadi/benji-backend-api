package social.benji.benji_backend_api.usermanagement.web.dto;

import java.util.UUID;

/**
 * Authentication result returned by the OTP login/verify and refresh endpoints:
 * the issued token pair, its lifetime, and the authenticated user id.
 */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        long expiresInSeconds,
        UUID userId) {
}