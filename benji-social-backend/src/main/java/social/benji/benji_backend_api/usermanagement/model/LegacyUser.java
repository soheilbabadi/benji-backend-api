package social.benji.benji_backend_api.usermanagement.model;

import lombok.*;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Legacy email/OTP identity model (Spring Security {@link UserDetails}).
 * The canonical Benji identity root is
 * {@code social.benji.benji_backend_api.usermanagement.domain.User}.
 *
 * <p>Kept as a plain class for compatibility with principal type checks; it is
 * intentionally NOT a JPA entity so the canonical {@code domain.User} is the
 * only mapping of the {@code users} table.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LegacyUser implements UserDetails {

    private String id;

    private String email;

    private String mobileNumber;

    private String firstName;

    private String lastName;

    // Stores the file ID from object storage (e.g., S3, MinIO)
    private String profilePictureFileId;

    private LocalDateTime otpGeneratedAt;

    private String otp;

    private boolean otpVerified;

    private boolean enabled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    @Builder.Default
    private Set<Address> addresses = new HashSet<>();


    // Spring Security UserDetails implementation
    @Override
    public java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> getAuthorities() {
        return roles;
    }

    @Override
    public String getPassword() {
        return null; // OTP-based auth, no password
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
