package social.benji.benji_backend_api.usermanagement.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import social.benji.benji_backend_api.usermanagement.service.AuthenticationService;
import social.benji.benji_backend_api.usermanagement.web.dto.AuthResponse;
import social.benji.benji_backend_api.usermanagement.web.dto.EmailOtpVerifyRequest;

/**
 * The frontend-facing one-call sign-in facade: verifies a presented email OTP
 * code and issues tokens in a single round trip, delegating to the same
 * {@link AuthenticationService} as {@code POST /api/auth/otp/email/verify}.
 *
 * <p>Lives under {@code /api/auth/**}, which SecurityConfig permits
 * anonymously. Kept as its own controller so the OTP lifecycle endpoints stay
 * grouped under {@code /api/auth/otp} in {@link OtpAuthController}.
 */
@Tag(name = "Authentication", description = "One-call sign-in facade used by the frontend login flow.")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Verify an email OTP code; on first use an account is created (role USER)
     * and JWT tokens are returned.
     */
    @Operation(summary = "Sign in with an email one-time passcode",
            description = "Verifies the emailed code and issues access/refresh tokens. "
                    + "Creates the account on first use.")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody EmailOtpVerifyRequest request) {
        AuthenticationService.AuthTokens tokens =
                authenticationService.verifyAndAuthenticateByEmail(request.email(), request.code());
        return ResponseEntity.ok(new AuthResponse(
                tokens.accessToken(), tokens.refreshToken(), tokens.expiresInSeconds(), tokens.userId()));
    }
}