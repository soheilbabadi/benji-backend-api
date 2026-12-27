package social.benji.benji_backend_api.usermanagement.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import social.benji.benji_backend_api.usermanagement.domain.exception.UserManagementErrors;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;
import social.benji.benji_backend_api.usermanagement.service.AuthenticationService;
import social.benji.benji_backend_api.usermanagement.web.dto.AuthResponse;
import social.benji.benji_backend_api.usermanagement.web.dto.EmailOtpRequest;
import social.benji.benji_backend_api.usermanagement.web.dto.EmailOtpVerifyRequest;
import social.benji.benji_backend_api.usermanagement.web.dto.OtpRequest;
import social.benji.benji_backend_api.usermanagement.web.dto.OtpVerifyRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Public entry point of the sign-up/sign-in cycle. Lives under {@code /api/auth/**}
 * which SecurityConfig already permits anonymously, so no token is needed here.
 *
 * <p>Flow: {@code POST otp} generates and stores a one-time code; no SMS
 * provider is currently configured, so delivery is not automated.
 * {@code POST otp/verify} consumes the code, creates the account on first use
 * (role USER + default picsum avatar) and returns JWT tokens.
 * The frontend-facing one-call sign-in facade is {@code POST /api/auth/login}
 * ({@code AuthController}): it verifies a presented code and issues tokens in a
 * single round trip, delegating to the same {@code AuthenticationService}.
 */
@Tag(name = "OTP Authentication", description = "Requests one-time passcodes by mobile number, verifies codes to issue tokens, refreshes sessions, and revokes one or all refresh sessions.")
@RestController
@RequestMapping("/api/auth/otp")
public class OtpAuthController {

    private final AuthenticationService authenticationService;

    public OtpAuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Primary signup/login: request (or resend) an email OTP. {@code phone} is
     * optional at signup and attached to the account on verification.
     */
    @Operation(summary = "Request a one-time passcode by email (signup / login)",
            description = "Sends a one-time code to the given email. If the email has no "
                    + "account yet, verifying the code creates one. Phone is optional.")
    @PostMapping("/email")
    public ResponseEntity<Void> requestEmailOtp(@Valid @RequestBody EmailOtpRequest request) {
        authenticationService.requestEmailOtp(request.email(), request.phone());
        return ResponseEntity.accepted().build(); // 202
    }

    /** Verify an email OTP; on first use an account is created and tokens returned. */
    @Operation(summary = "Verify an email one-time passcode and issue authentication tokens")
    @PostMapping("/email/verify")
    public ResponseEntity<AuthResponse> verifyEmail(@Valid @RequestBody EmailOtpVerifyRequest request) {
        AuthenticationService.AuthTokens tokens =
                authenticationService.verifyAndAuthenticateByEmail(request.email(), request.code());
        return ResponseEntity.ok(new AuthResponse(
                tokens.accessToken(), tokens.refreshToken(), tokens.expiresInSeconds(), tokens.userId()));
    }

    /** Legacy SMS OTP request for mobile-only accounts. */
    @Operation(summary = "Request a one-time passcode for a mobile number (legacy)")

    @PostMapping
    public ResponseEntity<Void> requestOtp(@Valid @RequestBody OtpRequest request) {
        authenticationService.requestOtp(request.mobile());
        return ResponseEntity.accepted().build(); // 202 — delivery is async from the client's view
    }

    /** Verify the OTP; on success returns tokens (and seeds a new account if needed). */
    @Operation(summary = "Verify a one-time passcode and issue authentication tokens")

    @PostMapping("/verify")
    public ResponseEntity<AuthResponse> verify(@Valid @RequestBody OtpVerifyRequest request) {
        AuthenticationService.AuthTokens tokens =
                authenticationService.verifyAndAuthenticate(request.mobile(), request.code());
        return ResponseEntity.status(HttpStatus.OK).body(new AuthResponse(
                tokens.accessToken(), tokens.refreshToken(), tokens.expiresInSeconds(), tokens.userId()));
    }

    /** Refresh an access token using a valid refresh token. */
    @Operation(summary = "Refresh authentication tokens using a refresh token")

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest request) {
        AuthenticationService.AuthTokens tokens = authenticationService.refresh(request.refreshToken());
        return ResponseEntity.ok(new AuthResponse(
                tokens.accessToken(), tokens.refreshToken(), tokens.expiresInSeconds(), tokens.userId()));
    }

    /**
     * Logout (single session): revokes the presented refresh token so it can no
     * longer be exchanged for new access tokens. Idempotent — always 204, even
     * if the token is unknown or already revoked (no state leakage). The caller
     * should also discard the access token client-side; it expires naturally.
     */
    @Operation(summary = "Revoke the supplied refresh-token session")

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody LogoutRequest request) {
        authenticationService.logout(request == null ? null : request.refreshToken());
        return ResponseEntity.noContent().build(); // 204
    }

    /**
     * Global logout ("sign out of all devices"): requires a valid Bearer access
     * token and revokes every live refresh session of the authenticated user.
     * User identity is taken from the SecurityContext, never from the body.
     */
    @Operation(summary = "Revoke all refresh-token sessions for the authenticated user")

    @PostMapping("/logout/all")
    public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            throw UserManagementErrors.authenticationFailed();
        }
        authenticationService.logoutAll(principal.id());
        return ResponseEntity.noContent().build(); // 204
    }

    public record RefreshRequest(String refreshToken) {
    }

    public record LogoutRequest(String refreshToken) {
    }
}
