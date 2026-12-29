package social.benji.benji_backend_api.blog.service;

import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.blog.config.BlogCommentProperties;
import social.benji.benji_backend_api.exception.BenjiCustomException;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * In-memory fixed-window limiter for anonymous comment submissions.
 *
 * <p>Scope: application-wide, not per-visitor. Anonymous submissions carry no
 * authenticated identity, and IP-based or cookie/session-based identification is
 * excluded by the module's constraints, so there is no per-client key available.
 * The limit therefore protects the application from submission floods rather than
 * giving each visitor an independent quota; a busy public blog shares one budget.
 *
 * <p>The window is a sliding counter of submission instants kept in memory. It is
 * intentionally not persisted: a restart clears the budget, which is the accepted
 * trade-off for avoiding any datastore or distributed infrastructure.
 */
@Component
public class CommentSubmissionRateLimiter {

    private final BlogCommentProperties properties;

    /** Submission instants inside the current window, oldest first. */
    private final Deque<Instant> submissions = new ArrayDeque<>();

    public CommentSubmissionRateLimiter(BlogCommentProperties properties) {
        this.properties = properties;
    }

    /**
     * Records one submission, rejecting with {@code 429} once the window already
     * holds {@code maxAnonymousRequestsPerWindow} of them.
     */
    public synchronized void acquire() {
        Instant now = Instant.now();
        Instant windowStart = now.minus(Duration.ofSeconds(properties.windowSeconds()));

        // Drop entries that have aged out of the window before counting.
        while (!submissions.isEmpty() && submissions.peekFirst().isBefore(windowStart)) {
            submissions.pollFirst();
        }

        if (submissions.size() >= properties.maxAnonymousRequestsPerWindow()) {
            Instant oldest = submissions.peekFirst();
            long retryAfter = Duration.between(now, oldest.plus(Duration.ofSeconds(properties.windowSeconds())))
                    .toSeconds();
            throw new BenjiCustomException.CommentRateLimitedException(Math.max(1, retryAfter));
        }

        submissions.addLast(now);
    }
}