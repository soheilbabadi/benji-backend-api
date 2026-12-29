package social.benji.benji_backend_api.usermanagement.security;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import social.benji.benji_backend_api.usermanagement.config.JwtProperties;
import social.benji.benji_backend_api.usermanagement.domain.UserRole;

/**
 * Stateless access-token provider built on nimbus-jose-jwt (HS256).
 * Refresh tokens are opaque random strings handled by TokenService, not here.
 */
@Service
public class JwtTokenProvider {

    private static final String CLAIM_ROLES = "roles";
    private static final String CLAIM_MOBILE_VERIFIED = "mv";
    /** Prefix the issuer applies to every role claim value, e.g. {@code ROLE_ADMIN}. */
    private static final String ROLE_PREFIX = "ROLE_";

    private final SecretKey key;
    private final JWSAlgorithm algorithm;
    private final Duration accessTokenTtl;

    public JwtTokenProvider(JwtProperties properties, SecretKey jwtSigningKey) {
        this.key = jwtSigningKey;
        this.algorithm = JWSAlgorithm.parse(properties.algorithm());
        this.accessTokenTtl = properties.accessTokenTtl();
    }

    public Duration accessTokenTtl() {
        return accessTokenTtl;
    }

    public String createAccessToken(UUID userId, String email, String mobileNumber,
                                    List<String> roles, boolean mobileVerified) {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("mobile", mobileNumber)
                .claim(CLAIM_ROLES, roles)
                .claim(CLAIM_MOBILE_VERIFIED, mobileVerified)
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plus(accessTokenTtl)))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader.Builder(algorithm).build(), claims);
        try {
            jwt.sign(new MACSigner(key.getEncoded()));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("Unable to sign access token", e);
        }
    }

    /** Returns the verified subject (user id) or empty for any invalid/expired token. */
    public String verify(String token) {
        ValidatedToken validated = verifyClaims(token);
        return validated == null ? null : validated.subject();
    }

    /**
     * Verifies signature and expiry and returns the subject together with the
     * {@code roles} claim. Returns {@code null} for any invalid, expired or
     * malformed token, so callers never see a partially validated token.
     */
    public ValidatedToken verifyClaims(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!jwt.verify(new MACVerifier(key.getEncoded()))) {
                return null;
            }
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            Date exp = claims.getExpirationTime();
            if (exp == null || exp.toInstant().isBefore(Instant.now())) {
                return null;
            }
            String subject = claims.getSubject();
            if (subject == null || subject.isBlank()) {
                return null;
            }
            return new ValidatedToken(subject, readRoles(claims));
        } catch (java.text.ParseException | JOSEException e) {
            return null;
        }
    }

    /**
     * Reads the {@code roles} claim, keeping only values that resolve to a known
     * {@link UserRole}. The issuer writes {@code "ROLE_" + role.name()}, so the
     * accepted shape is that exact prefix followed by a declared enum constant.
     *
     * <p>Anything else — a bare name, wrong casing, an unknown constant, a
     * substring that merely contains "ADMIN" — is dropped. Rejecting rather than
     * normalizing is deliberate: a permissive parser would let a token assert
     * {@code "admin"} and have it prefixed into {@code ROLE_ADMIN}, escalating to
     * administrator. An unrecognized claim therefore yields no authorities, never
     * elevated ones.
     */
    private List<String> readRoles(JWTClaimsSet claims) {
        Object raw = claims.getClaim(CLAIM_ROLES);
        if (!(raw instanceof List<?> values) || values.isEmpty()) {
            return List.of();
        }
        List<String> roles = new ArrayList<>(values.size());
        for (Object value : values) {
            if (value instanceof String role) {
                String normalized = normalizeRole(role);
                if (normalized != null) {
                    roles.add(normalized);
                }
            }
        }
        return List.copyOf(roles);
    }

    /**
     * Returns the canonical {@code ROLE_<ENUM>} authority for a claim value, or
     * {@code null} when the value does not name a declared {@link UserRole}.
     * Matching is exact and case-sensitive on the enum name; no prefixing,
     * case-folding or substring matching is applied.
     */
    private String normalizeRole(String rawRole) {
        if (rawRole == null) {
            return null;
        }
        String role = rawRole.trim();
        if (!role.startsWith(ROLE_PREFIX) || role.length() == ROLE_PREFIX.length()) {
            return null;
        }
        String enumName = role.substring(ROLE_PREFIX.length());
        for (UserRole candidate : UserRole.values()) {
            if (candidate.name().equals(enumName)) {
                return role;
            }
        }
        return null;
    }

    /** Verified token payload: the subject plus the roles it asserts. */
    public record ValidatedToken(String subject, List<String> roles) {
    }
}
