package social.benji.benji_backend_api.usermanagement.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

/**
 * One OTP challenge per request. Lives outside the User aggregate so
 * authentication protocol state never pollutes identity data.
 */
@Entity
@Audited
@Table(name = "otp_challenges")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpChallenge {

    private static final int DEFAULT_MAX_ATTEMPTS = 5;

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /** Login identifier for an email OTP challenge; {@code null} for legacy SMS challenges. */
    @Column(name = "email", length = 254)
    private String email;

    /**
     * Optional phone number supplied at signup, carried until the account is
     * created on verification. Not an identifier and not unique.
     */
    @Column(name = "signup_phone", length = 20)
    private String signupPhone;

    /** Legacy SMS challenges only; {@code null} for email challenges. */
    @Column(name = "mobile_number", length = 20)
    private String mobileNumber;

    /**
     * NOTE: stored in plain text per explicit product decision for the MVP.
     * Must never appear in logs or API responses.
     */
    @Column(name = "code", nullable = false, length = 10)
    @NotAudited
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private OtpChallengeStatus status = OtpChallengeStatus.CREATED;

    @Column(name = "attempts", nullable = false)
    @Builder.Default
    private int attempts = 0;

    @Column(name = "max_attempts", nullable = false)
    @Builder.Default
    private int maxAttempts = DEFAULT_MAX_ATTEMPTS;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        createdAt = Instant.now();
    }
}
