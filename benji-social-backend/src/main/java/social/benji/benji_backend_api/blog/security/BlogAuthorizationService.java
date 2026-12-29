package social.benji.benji_backend_api.blog.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

/**
 * Authorization helper for blog resources. Blog ids are Mongo String ids, so
 * the JPA-oriented guards (pet ownership, consultation authorization) do not
 * apply; this mirrors {@code ConsultationAuthorizationService}'s shape for the
 * blog module's author-or-admin rule.
 */
@Component
public class BlogAuthorizationService {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    public UserPrincipal currentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof UserPrincipal principal)
                || principal.id() == null) {
            throw new BenjiCustomException.ResourceUnauthorizedException("Authentication is required");
        }
        return principal;
    }

    /**
     * Returns the caller's user id, or {@code null} for anonymous/public reads.
     * Write paths must use {@link #currentPrincipal()} so a missing token is an
     * explicit 401 instead of a silent null.
     */
    public String optionalCallerId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UserPrincipal principal
                && principal.id() != null) {
            return principal.id().toString();
        }
        return null;
    }

    public boolean isAdmin(UserPrincipal principal) {
        return principal != null
                && principal.authorities() != null
                && principal.authorities().stream()
                .anyMatch(a -> ROLE_ADMIN.equals(a.getAuthority()));
    }

    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UserPrincipal
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> ROLE_ADMIN.equals(authority.getAuthority()));
    }

    public void requireAdmin(UserPrincipal principal) {
        if (!isAdmin(principal)) {
            throw new BenjiCustomException.ResourceForbiddenException("Administrator role is required");
        }
    }
}
