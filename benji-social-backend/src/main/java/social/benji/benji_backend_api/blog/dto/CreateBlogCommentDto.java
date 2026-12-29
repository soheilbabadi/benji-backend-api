package social.benji.benji_backend_api.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Creation DTO for blog post comments. Anonymous visitors submit their display
 * name (and optionally an email) here; for authenticated authors these fields
 * are ignored and the identity comes from the verified principal.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "CreateBlogCommentDto", description = "Payload for creating a comment on a blog post")
public class CreateBlogCommentDto {

    @Schema(description = "Blog post the comment belongs to", example = "66f1c2a4b8d4e5f60718293a",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "blogPostId is required")
    private String blogPostId;

    @Schema(description = "Comment body", example = "Great article, thanks!",
            requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 5000)
    @NotBlank(message = "Comment content must not be blank")
    @Size(max = 5000, message = "Comment content must be at most 5000 characters")
    private String content;

    /**
     * Display name for an anonymous submission. Required when no authenticated
     * principal is present; ignored for authenticated authors.
     */
    @Schema(description = "Display name for anonymous commenters; required when not authenticated",
            example = "Sara", maxLength = 120)
    @Size(max = 120, message = "authorName must be at most 120 characters")
    private String authorName;

    /** Optional contact address for an anonymous submission. */
    @Schema(description = "Optional email for anonymous commenters", example = "sara@example.com")
    @Size(max = 254, message = "authorEmail must be at most 254 characters")
    private String authorEmail;

    /** Immediate parent comment id; null for top-level comments. */
    @Schema(description = "Immediate parent comment id; omit for a top-level comment",
            example = "66f1c2a4b8d4e5f60718293d")
    private String parentId;

    /** Client-generated id for idempotent submission. */
    @Schema(description = "Client-generated idempotency key; a repeated value returns the original comment",
            example = "req-abc-123", maxLength = 100)
    @Size(max = 100, message = "clientRequestId must be at most 100 characters")
    private String clientRequestId;
}
