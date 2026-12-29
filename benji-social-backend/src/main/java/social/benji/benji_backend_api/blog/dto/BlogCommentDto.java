package social.benji.benji_backend_api.blog.dto;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import social.benji.benji_backend_api.blog.enums.CommentStatus;

/**
 * Read DTO for a blog post comment. Carries every field of
 * {@link social.benji.benji_backend_api.blog.domain.BlogCommentModel};
 * abuse-review internals (IP, user agent, idempotency key) and raw
 * moderation bookkeeping are kept {@link JsonIgnore}-hidden because comment
 * reads are public.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "BlogCommentDto", description = "A comment on a blog post, including thread and moderation metadata")
public class BlogCommentDto {

    @Schema(description = "Comment identifier (Mongo document id)", example = "66f1c2a4b8d4e5f60718293c")
    private String id;

    @Schema(description = "Blog post this comment belongs to", example = "66f1c2a4b8d4e5f60718293a")
    private String blogPostId;

    @Schema(description = "Author user id; null for legacy anonymous comments", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private String authorId;

    @Schema(description = "Author display name snapshot", example = "Sara")
    private String authorName;

    @Schema(description = "Author email snapshot (rarely populated)", example = "sara@example.com")
    private String authorEmail;

    @Schema(description = "Author avatar URL snapshot", example = "https://cdn.benji.social/avatars/sara.png")
    private String authorAvatarUrl;

    @Schema(description = "Comment body", example = "Great article, thanks!")
    private String content;

    @Schema(description = "Immediate parent comment id; null for top-level comments", example = "66f1c2a4b8d4e5f60718293d")
    private String parentId;

    @Schema(description = "Top-level ancestor of the thread", example = "66f1c2a4b8d4e5f60718293d")
    private String rootCommentId;

    @Schema(description = "True when this comment starts a thread", example = "true")
    private Boolean topLevel;

    @Schema(description = "Nesting depth (0 = top level)", example = "1")
    private Integer depth;

    @Schema(description = "Number of direct replies", example = "3")
    private Integer repliesCount;

    @Schema(description = "Moderation state", allowableValues = {"PENDING", "APPROVED", "SPAM", "DELETED"})
    private CommentStatus status;

    @Schema(description = "Reason recorded by moderator/auto-filter", example = "spam links")
    private String moderationNote;

    @Schema(description = "Id of the moderator who last changed status", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private String moderatedBy;

    @Schema(description = "When the comment was last moderated", example = "2026-12-22T09:00:00Z")
    private Instant moderatedAt;

    @Schema(description = "True when the comment was edited after posting", example = "false")
    private Boolean edited;

    @Schema(description = "Client-generated idempotency key", hidden = true)
    @JsonIgnore
    private String clientRequestId;

    @Schema(description = "IP address captured for abuse review", hidden = true)
    @JsonIgnore
    private String ipAddress;

    @Schema(description = "User agent captured for abuse review", hidden = true)
    @JsonIgnore
    private String userAgent;

    @Schema(description = "Creation timestamp", example = "2026-12-22T08:30:00Z")
    private Instant createdAt;

    @Schema(description = "Last modification timestamp", example = "2026-12-22T08:45:00Z")
    private Instant updatedAt;
}
