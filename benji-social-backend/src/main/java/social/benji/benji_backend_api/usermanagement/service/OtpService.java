package social.benji.benji_backend_api.usermanagement.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.notification.application.EmailService;
import social.benji.benji_backend_api.usermanagement.config.OtpProperties;
import social.benji.benji_backend_api.usermanagement.domain.OtpChallenge;
import social.benji.benji_backend_api.usermanagement.domain.OtpChallengeStatus;
import social.benji.benji_backend_api.usermanagement.repository.OtpChallengeRepository;

/**
 * Owns the OTP challenge lifecycle: request, resend throttling, verification,
 * attempt accounting and replay prevention. This class never touches the User
 * entity.
 *
 * <p>The primary flow is <b>email</b>: {@link #requestEmailOtp} generates a code,
 * persists it against the normalized email (plus an optional signup phone), and
 * hands delivery to {@link EmailService} so the code actually reaches the user.
 * The code is never logged.
 *
 * <p>A legacy mobile path ({@link #requestOtp}) is retained for accounts that
 * have no email; no SMS provider is configured, so it cannot deliver a code.
 */
@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private static final int OTP_BOUND = 1_000_000;

    private final OtpChallengeRepository challengeRepository;
    private final OtpProperties properties;
    private final SecureRandom random;
    private final Clock clock;
    private final EmailService emailService;

    public OtpService(OtpChallengeRepository challengeRepository,
                      OtpProperties properties,
                      SecureRandom secureRandom,
                      Clock clock,
                      EmailService emailService) {
        this.challengeRepository = challengeRepository;
        this.properties = properties;
        this.random = secureRandom;
        this.clock = clock;
        this.emailService = emailService;
    }

    /** Normalizes an email to the canonical lowercase form used as the login key. */
    public static String normalizeEmail(String raw) {
        if (raw == null) {
            throw new BenjiCustomException.InvalidEmailException();
        }
        String value = raw.trim().toLowerCase(Locale.ROOT);
        // Pragmatic shape check; the DTO already applies @Email for the web edge.
        if (value.isEmpty() || value.length() > 254 || !value.contains("@")
                || value.startsWith("@") || value.endsWith("@")) {
            throw new BenjiCustomException.InvalidEmailException();
        }
        return value;
    }

    /**
     * Issue an email OTP and deliver it. {@code signupPhone} is optional and is
     * carried on the challenge so the account can be created with it on verify.
     *
     * @return the generated code (for the caller's own delivery/logging decisions;
     *         it must never be returned to the client or logged verbatim).
     */
    @Transactional
    public String requestEmailOtp(String normalizedEmail, String signupPhone) {
        Instant now = clock.instant();
        enforceThrottle(
                challengeRepository.findLatestCreatedAtByEmail(normalizedEmail).orElse(null),
                challengeRepository.countRequestsSinceEmail(
                        normalizedEmail, now.minus(Duration.ofHours(1))),
                now);
        challengeRepository.supersedeActiveByEmail(normalizedEmail);

        String code = generateCode();
        OtpChallenge challenge = OtpChallenge.builder()
                .email(normalizedEmail)
                .signupPhone(signupPhone)
                .code(code)
                .status(OtpChallengeStatus.CREATED)
                .maxAttempts(properties.maxAttempts())
                .expiresAt(now.plus(Duration.ofSeconds(properties.ttlSeconds())))
                .build();
        challengeRepository.save(challenge);

        // Delivery is synchronous here so a relay failure surfaces to the caller
        // instead of leaving the client waiting for a code that never arrives.
        emailService.sendOtpMail(normalizedEmail, code);
        log.info("OTP challenge issued for email={}", maskEmail(normalizedEmail));
        return code;
    }

    /** Verify an email OTP. On success the challenge is consumed (no replay). */
    @Transactional
    public OtpChallenge verifyEmailOtp(String normalizedEmail, String candidateCode) {
        OtpChallenge challenge = challengeRepository.findLatestActiveByEmail(normalizedEmail)
                .orElseThrow(BenjiCustomException.OtpInvalidException::new);
        verifyChallenge(challenge, candidateCode, maskEmail(normalizedEmail));
        return challenge;
    }

    /**
     * Legacy: request an OTP for a mobile number. No SMS provider is configured,
     * so the code is persisted but not delivered; kept for non-email accounts.
     */
    @Transactional
    public void requestOtp(String normalizedMobile) {
        Instant now = clock.instant();
        enforceThrottle(
                challengeRepository.findLatestCreatedAtByMobile(normalizedMobile).orElse(null),
                challengeRepository.countRequestsSinceMobile(
                        normalizedMobile, now.minus(Duration.ofHours(1))),
                now);
        challengeRepository.supersedeActiveByMobile(normalizedMobile);

        String code = generateCode();
        OtpChallenge challenge = OtpChallenge.builder()
                .mobileNumber(normalizedMobile)
                .code(code)
                .status(OtpChallengeStatus.CREATED)
                .maxAttempts(properties.maxAttempts())
                .expiresAt(now.plus(Duration.ofSeconds(properties.ttlSeconds())))
                .build();
        challengeRepository.save(challenge);

        log.warn("OTP challenge issued for mobile={} but NO SMS PROVIDER IS CONFIGURED; "
                + "the code was not delivered", maskMobile(normalizedMobile));
    }

    /** Legacy: verify a mobile OTP. */
    @Transactional
    public void verifyOtp(String normalizedMobile, String candidateCode) {
        OtpChallenge challenge = challengeRepository.findLatestActiveByMobile(normalizedMobile)
                .orElseThrow(BenjiCustomException.OtpInvalidException::new);
        verifyChallenge(challenge, candidateCode, maskMobile(normalizedMobile));
    }

    private void enforceThrottle(Instant lastRequestAt, long requestsLastHour, Instant now) {
        // Cooldown is measured from the most recent request of any state, so an
        // expired/blocked challenge cannot be used to bypass the resend throttle.
        if (lastRequestAt != null) {
            Instant nextAllowedAt = lastRequestAt.plus(Duration.ofSeconds(properties.resendCooldownSeconds()));
            if (now.isBefore(nextAllowedAt)) {
                long retryAfter = Math.max(1, Duration.between(now, nextAllowedAt).toSeconds());
                throw new BenjiCustomException.OtpRateLimitedException(retryAfter);
            }
        }
        if (requestsLastHour >= properties.maxRequestsPerHour()) {
            throw new BenjiCustomException.OtpRateLimitedException();
        }
    }

    /**
     * Shared attempts/expiry/matching logic. On success the challenge transitions
     * to VERIFIED, which consumes it and marks the subject as proven.
     */
    private void verifyChallenge(OtpChallenge challenge, String candidateCode, String maskedSubject) {
        Instant now = clock.instant();

        if (isExpired(challenge, now)) {
            challenge.setStatus(OtpChallengeStatus.EXPIRED);
            challengeRepository.save(challenge);
            throw new BenjiCustomException.OtpExpiredException();
        }
        if (!hasAttemptsLeft(challenge)) {
            challenge.setStatus(OtpChallengeStatus.BLOCKED);
            challengeRepository.save(challenge);
            throw new BenjiCustomException.OtpTooManyAttemptsException();
        }

        challenge.setAttempts(challenge.getAttempts() + 1);
        if (!matches(challenge.getCode(), candidateCode)) {
            if (!hasAttemptsLeft(challenge)) {
                challenge.setStatus(OtpChallengeStatus.BLOCKED);
                log.warn("OTP blocked after max attempts for subject={}", maskedSubject);
            } else {
                log.warn("OTP mismatch for subject={} attempt={}", maskedSubject, challenge.getAttempts());
            }
            challengeRepository.save(challenge);
            throw new BenjiCustomException.OtpInvalidException();
        }

        challenge.setStatus(OtpChallengeStatus.VERIFIED);
        challenge.setVerifiedAt(now);
        challengeRepository.save(challenge);
        log.info("OTP verified for subject={}", maskedSubject);
    }

    private static boolean isExpired(OtpChallenge challenge, Instant now) {
        return !now.isBefore(challenge.getExpiresAt());
    }

    private static boolean hasAttemptsLeft(OtpChallenge challenge) {
        return challenge.getAttempts() < challenge.getMaxAttempts();
    }

    /** Constant-time comparison to avoid timing side channels on code guessing. */
    private static boolean matches(String expectedCode, String candidateCode) {
        if (candidateCode == null) {
            return false;
        }
        return MessageDigest.isEqual(
                expectedCode.getBytes(StandardCharsets.UTF_8),
                candidateCode.getBytes(StandardCharsets.UTF_8));
    }

    private String generateCode() {
        int bound = switch (properties.length()) {
            case 4 -> 10_000;
            case 8 -> 100_000_000;
            default -> OTP_BOUND;
        };
        return String.format("%0" + properties.length() + "d", random.nextInt(bound));
    }

    private String maskMobile(String mobile) {
        return MobileNumberNormalizer.mask(mobile);
    }

    /** e.g. {@code sb.academi@gmail.com} -> {@code sb***@gmail.com}. */
    static String maskEmail(String email) {
        if (email == null) {
            return "***";
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return "***";
        }
        String local = email.substring(0, at);
        String visible = local.substring(0, Math.min(2, local.length()));
        return visible + "***" + email.substring(at);
    }
}
