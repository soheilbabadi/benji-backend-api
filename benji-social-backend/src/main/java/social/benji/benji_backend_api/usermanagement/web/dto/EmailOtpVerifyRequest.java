package social.benji.benji_backend_api.usermanagement.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Payload for verifying an email OTP code and completing sign-in / registration.
 */
public record EmailOtpVerifyRequest(

        @NotBlank(message = "Email must not be blank.")
        @Email(message = "Email must be a valid address.")
        String email,

        @NotBlank(message = "Code must not be blank.")
        @Pattern(regexp = "^\\d{4,8}$", message = "Code must be 4-8 digits.")
        String code) {
}