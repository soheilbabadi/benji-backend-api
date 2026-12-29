package social.benji.benji_backend_api.usermanagement.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import social.benji.benji_backend_api.usermanagement.domain.User;
import social.benji.benji_backend_api.usermanagement.repository.UserRepository;
import social.benji.benji_backend_api.usermanagement.service.MobileNumberNormalizer;
import social.benji.benji_backend_api.usermanagement.service.UserService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Validates the bearer access token and builds the principal from it. Authorities
 * come from the token's {@code roles} claim; the database row is still loaded for
 * every request so account status (BLOCKED/DELETED) is re-checked and takes
 * effect without waiting for the short-lived JWT to expire.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UserRepository userRepository) {
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, java.io.IOException {
        extractToken(request).ifPresent(token -> {
            JwtTokenProvider.ValidatedToken validated = tokenProvider.verifyClaims(token);
            if (validated != null) {
                resolvePrincipal(validated).ifPresent(principal -> SecurityContextHolder.getContext()
                        .setAuthentication(new UsernamePasswordAuthenticationToken(
                                principal, null, principal.authorities())));
            }
        });
        filterChain.doFilter(request, response);
    }

    /**
     * Loads the account for status validation, then attaches the authorities
     * asserted by the token. A token whose roles claim is missing or unusable
     * yields no authorities, so it authenticates the subject without granting
     * any privilege.
     */
    private Optional<UserPrincipal> resolvePrincipal(JwtTokenProvider.ValidatedToken validated) {
        try {
            UUID userId = UUID.fromString(validated.subject());
            return userRepository.findById(userId)
                    .filter(UserService::isActive)
                    .map(user -> UserPrincipal.of(user, toAuthorities(validated.roles())));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Maps validated role claim values to authorities. {@code JwtTokenProvider}
     * only forwards values that resolved to a declared {@code UserRole} in their
     * canonical {@code ROLE_<ENUM>} form, so no prefixing or case-folding happens
     * here — an unexpected value can never become an administrator authority.
     */
    private List<SimpleGrantedAuthority> toAuthorities(List<String> roles) {
        if (roles.isEmpty()) {
            return List.of();
        }
        return roles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
    }

    private Optional<String> extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            String value = header.substring(BEARER_PREFIX.length()).trim();
            return value.isEmpty() ? Optional.empty() : Optional.of(value);
        }
        return Optional.empty();
    }

    /**
     * Minimal authenticated identity carried in the security context.
     * {@code maskedMobile} is retained for display-name fallbacks; it is null for
     * accounts that signed up by email without a phone.
     */
    public record UserPrincipal(UUID id, String maskedMobile,
                                List<SimpleGrantedAuthority> authorities) {

        public static UserPrincipal of(User user, List<SimpleGrantedAuthority> authorities) {
            String maskedMobile = user.getMobileNumber() == null
                    ? null
                    : MobileNumberNormalizer.mask(user.getMobileNumber());
            return new UserPrincipal(user.getId(), maskedMobile, authorities);
        }
    }
}
