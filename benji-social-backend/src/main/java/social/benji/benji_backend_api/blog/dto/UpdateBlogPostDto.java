package social.benji.benji_backend_api.blog.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import social.benji.benji_backend_api.blog.enums.BlogPostStatus;

/**
 * Partial-update DTO for blog posts. Every field is optional; only sent
 * (non-null) fields are applied. Server-managed fields (slug, author,
 * counters, timestamps) cannot be changed through this payload.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "UpdateBlogPostDto", description = "Partial update payload for a blog post")
public class UpdateBlogPostDto {

    @Schema(description = "Post title", example = "10 Heartworm Prevention Tips for Dogs", maxLength = 300)
    @Size(max = 300, message = "Blog post title must be at most 300 characters")
    private String title;

    @Schema(description = "Full post body (HTML allowed; rendered as HTML on the public post page)", example = "<h2>Why year-round prevention matters</h2><p>...</p>")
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

    @Schema(description = "Lifecycle status transition target",
            allowableValues = {"DRAFT", "PENDING_REVIEW", "PUBLISHED", "ARCHIVED"})
    private BlogPostStatus blogPostStatus;
}
