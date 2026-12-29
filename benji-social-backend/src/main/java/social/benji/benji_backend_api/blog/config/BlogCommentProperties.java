package social.benji.benji_backend_api.blog.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Tunables for anonymous blog comment submission. Defaults implement the
 * finalized 5-requests-per-10-minutes limit; both can be overridden per
 * environment without touching code.
 */
@ConfigurationProperties(prefix = "benji.blog.comments")
public record BlogCommentProperties(
        int maxAnonymousRequestsPerWindow,
        int windowSeconds) {

    public BlogCommentProperties {
        if (maxAnonymousRequestsPerWindow <= 0) {
            maxAnonymousRequestsPerWindow = 5;
        }
        if (windowSeconds <= 0) {
            windowSeconds = 600;
        }
    }
}