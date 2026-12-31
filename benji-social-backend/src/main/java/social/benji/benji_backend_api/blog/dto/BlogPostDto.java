package social.benji.benji_backend_api.blog.dto;

import java.time.Instant;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import social.benji.benji_backend_api.blog.enums.BlogPostStatus;

/**
 * Read DTO for a blog post. Mirrors every field of
 * {@link social.benji.benji_backend_api.blog.domain.BlogPostModel}; server-owned
 * fields are read-only on the wire.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "BlogPostDto", description = "A published-or-managed blog post as returned by the API")
public class BlogPostDto {

    @Schema(description = "Post identifier (Mongo document id)", example = "66f1c2a4b8d4e5f60718293a")
    private String id;

    @Schema(description = "URL-safe unique slug derived from the title", example = "heartworm-prevention-tips")
    private String slug;

    @Schema(description = "Post title", example = "10 Heartworm Prevention Tips for Dogs", maxLength = 300)
    private String title;

    @Schema(description = "Short SEO/social preview text shown in listings", example = "Keep your dog protected all year round...")
    private String excerpt;

    @Schema(description = "Cover/hero image URL used by cards and social share previews", example = "https://cdn.benji.social/blog/covers/heartworm.jpg")
    private String coverImageUrl;

    @Schema(description = "Full post body (HTML allowed; rendered as HTML on the public post page)", example = "<h2>Why year-round prevention matters</h2><p>...</p>")
    private String content;

    @Schema(description = "Author user id", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private String authorId;

    @Schema(description = "Author display name snapshot", example = "Dr. Sara")
    private String authorName;

    @Schema(description = "Free-form tags", example = "[\"health\", \"dogs\"]")
    private List<String> tags;

    @Schema(description = "Categories the post belongs to", example = "[\"wellness\"]")
    private List<String> categories;

    @Schema(description = "Attachment ids referenced by the post", example = "[\"66f1c2a4b8d4e5f60718293b\"]")
    private List<String> attachmentIds;

    @Schema(description = "Lifecycle status of the post", allowableValues = {"DRAFT", "PENDING_REVIEW", "PUBLISHED", "ARCHIVED"})
    private BlogPostStatus blogPostStatus;

    @Schema(description = "Total view counter", example = "1284")
    private Long views;

    @Schema(description = "Cached count of approved comments", example = "17")
    private Integer commentsCount;

    @Schema(description = "Cached count of likes/reactions", example = "42")
    private Integer likesCount;

    @Schema(description = "True when the post is pinned/featured in feeds", example = "false")
    private Boolean featured;

    @Schema(description = "True once the post has been published", example = "true")
    private Boolean published;

    @Schema(description = "Timestamp when the post actually went live", example = "2026-12-20T10:15:30Z")
    private Instant publishedAt;

    @Schema(description = "Optional future date for scheduling publication", example = "2027-01-05T09:00:00Z")
    private Instant scheduledFor;

    @Schema(description = "Estimated read time in minutes", example = "6")
    private Integer readingTimeMinutes;

    @Schema(description = "Creation timestamp", example = "2026-12-18T08:00:00Z")
    private Instant createdAt;

    @Schema(description = "Last modification timestamp", example = "2026-12-21T11:45:00Z")
    private Instant updatedAt;
}
