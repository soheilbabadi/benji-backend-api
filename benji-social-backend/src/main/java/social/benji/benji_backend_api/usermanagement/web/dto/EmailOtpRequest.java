package social.benji.benji_backend_api.usermanagement.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Payload for requesting (or resending) an email OTP. The address is
 * normalized/validated by the service layer, so this DTO only guards against
 * blank or malformed input. The phone is optional and attached to the account on
 * first sign-in.
 */
public record EmailOtpRequest(

        @NotBlank(message = "Email must not be blank.")
        @Email(message = "Email must be a valid address.")
        String email,

        String phone) {
}