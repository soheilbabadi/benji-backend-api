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
 * Validates the bearer access token and rebuilds a fresh principal from the
 * current database row, so status changes (BLOCKED/DELETED) take effect without
 * waiting for the short-lived JWT to expire. Never trusts stale JWT claims for
 * authorization decisions.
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
            String subject = tokenProvider.verify(token);
            if (subject != null) {
                resolvePrincipal(subject).ifPresent(principal -> SecurityContextHolder.getContext()
                        .setAuthentication(new UsernamePasswordAuthenticationToken(
                                principal, null, principal.authorities())));
            }
        });
        filterChain.doFilter(request, response);
    }

    private Optional<UserPrincipal> resolvePrincipal(String subject) {
        try {
            UUID userId = UUID.fromString(subject);
            return userRepository.findById(userId)
                    .filter(UserService::isActive)
                    .map(UserPrincipal::of);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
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

        public static UserPrincipal of(User user) {
            String maskedMobile = user.getMobileNumber() == null
                    ? null
                    : MobileNumberNormalizer.mask(user.getMobileNumber());
            return new UserPrincipal(
                    user.getId(),
                    maskedMobile,
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        }
    }
}
