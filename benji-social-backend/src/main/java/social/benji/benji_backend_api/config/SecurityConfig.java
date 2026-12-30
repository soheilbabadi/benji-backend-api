package social.benji.benji_backend_api.config;

import tools.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * Security configuration class for Spring Boot with Spring Security 6+.
 * Configures stateless JWT authentication, CORS, and authorization rules.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          ObjectMapper objectMapper) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.objectMapper = objectMapper;
    }

    /**
     * Configure security filter chain with stateless session management.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) ->
                        writeSecurityError(response, 401, "Unauthorized", authException))
                .accessDeniedHandler((request, response, accessDeniedException) ->
                        writeSecurityError(response, 403, "Forbidden", accessDeniedException))
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/payments/callback").permitAll()
                // Public endpoints (OTP request/verify/refresh/logout). The global
                // logout endpoint sits under /api/auth/** but is additionally
                // protected by the @AuthenticationPrincipal null-check in the controller.
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                // Lookup reads are public reference data; writes stay authenticated
                // (further restricted to ADMIN via @PreAuthorize on LookupController)
                .requestMatchers(HttpMethod.GET, "/api/lookups/**").permitAll()
                // Lookup writes (POST/PUT/PATCH/DELETE) are ADMIN-only; this mirrors the
                // @PreAuthorize on LookupController so 403 is decided at the request layer too.
                .requestMatchers(HttpMethod.POST, "/api/lookups/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/lookups/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/lookups/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/lookups/**").hasRole("ADMIN")
                // Error dispatches run without the JWT filter, so /error must be
                // public or every forwarded error (403, 404, 500) turns into a 401.
                .requestMatchers("/error").permitAll()
                .requestMatchers("/api/health").permitAll()
                .requestMatchers("/api/actuator/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                // Blog: reading posts/comments is public, and anonymous visitors may
                // submit comments. Every other blog write requires a logged-in user;
                // the administrator-only rules are enforced inside the blog services.
                .requestMatchers(HttpMethod.GET, "/api/blog/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/blog/comments").permitAll()
                .requestMatchers("/api/blog/**").authenticated()

                // Admin only endpoints
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                
                // User endpoints - require authentication
                .requestMatchers(HttpMethod.GET, "/api/users/me").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/users/me").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/users/me").authenticated()
                
                // Feedback endpoints
                .requestMatchers("/api/feedbacks/**").authenticated()
                
                // Any other request requires authentication
                .anyRequest().authenticated()
            )
            // Validate the Bearer access token (HS256 signature + expiry) and
            // populate the SecurityContext before authorization checks run.
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void writeSecurityError(jakarta.servlet.http.HttpServletResponse response,
                                    int status,
                                    String error,
                                    Exception ignoredDetails) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        objectMapper.writeValue(response.getWriter(), java.util.Map.of(
                "error", error,
                "message", status == 401
                        ? "Authentication is required"
                        : "Access is denied"));
    }
}
