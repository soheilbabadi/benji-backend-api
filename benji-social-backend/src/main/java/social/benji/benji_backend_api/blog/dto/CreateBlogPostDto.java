package social.benji.benji_backend_api.blog.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import social.benji.benji_backend_api.blog.enums.BlogPostStatus;

/**
 * Creation DTO for blog posts. The author is never taken from the payload:
 * it is derived from the authenticated principal in the service.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "CreateBlogPostDto", description = "Payload for creating a blog post")
public class CreateBlogPostDto {

    @Schema(description = "Post title", example = "10 Heartworm Prevention Tips for Dogs",
            requiredMode = Schema.RequiredMode.REQUIRED, maxLength = 300)
    @NotBlank(message = "Blog post title is required")
    @Size(max = 300, message = "Blog post title must be at most 300 characters")
    private String title;

    @Schema(description = "Full post body (HTML allowed; rendered as HTML on the public post page)", example = "<h2>Why year-round prevention matters</h2><p>...</p>",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Blog post content is required")
    private String content;

    @Schema(description = "Free-form tags", example = "[\"health\", \"dogs\"]")
    @Size(max = 20, message = "At most 20 tags are allowed")
    private List<@Size(max = 50, message = "Each tag must be at most 50 characters") String> tags;

    @Schema(description = "Categories the post belongs to", example = "[\"wellness\"]")
    @Size(max = 10, message = "At most 10 categories are allowed")
    private List<@Size(max = 50, message = "Each category must be at most 50 characters") String> categories;

    @Schema(description = "Attachment ids referenced by the post", example = "[\"66f1c2a4b8d4e5f60718293b\"]")
    @Size(max = 50, message = "At most 50 attachments are allowed")
    private List<String> attachmentIds;

    @Schema(description = "Initial lifecycle status; defaults to DRAFT when omitted",
            allowableValues = {"DRAFT", "PENDING_REVIEW", "PUBLISHED", "ARCHIVED"})
    private BlogPostStatus blogPostStatus;

    /** Optional display-name snapshot; falls back to the masked mobile when absent. */
    @Schema(description = "Optional display-name snapshot; falls back to the caller's masked mobile",
            example = "Dr. Sara", maxLength = 120)
    @Size(max = 120, message = "Author name must be at most 120 characters")
    private String authorName;
}
