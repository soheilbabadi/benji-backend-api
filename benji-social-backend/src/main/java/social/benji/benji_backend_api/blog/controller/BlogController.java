package social.benji.benji_backend_api.blog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import social.benji.benji_backend_api.blog.dto.BlogCommentDto;
import social.benji.benji_backend_api.blog.dto.BlogPostDto;
import social.benji.benji_backend_api.blog.dto.CreateBlogCommentDto;
import social.benji.benji_backend_api.blog.dto.CreateBlogPostDto;
import social.benji.benji_backend_api.blog.dto.UpdateBlogPostDto;
import social.benji.benji_backend_api.blog.enums.BlogPostStatus;
import social.benji.benji_backend_api.blog.enums.CommentStatus;
import social.benji.benji_backend_api.blog.service.BlogCommentService;
import social.benji.benji_backend_api.blog.service.BlogPostService;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Blog REST API. GET endpoints are public (see SecurityConfig); every write
 * endpoint requires a valid Bearer token and enforces author ownership (or
 * ROLE_ADMIN) inside the service layer. The caller identity always comes from
 * the verified JWT principal, never from the request body.
 */
@Tag(name = "Blog Posts & Comments", description = "Exposes blog post discovery and author-owned post management, plus comment threads, reactions, and moderation.")
@RestController
@RequestMapping("/api/blog")
@RequiredArgsConstructor
public class BlogController {

    private final BlogPostService blogPostService;
    private final BlogCommentService blogCommentService;

    @Operation(summary = "List blog posts",
            description = "Lists posts newest first. Only PUBLISHED posts are returned to anonymous callers "
                    + "and regular users; the status filter is honoured for ROLE_ADMIN only.")
    @GetMapping("/posts")
    public ResponseEntity<Page<BlogPostDto>> listPosts(
            @Parameter(description = "status parameter") @RequestParam(required = false) BlogPostStatus status,
            @Parameter(description = "page parameter") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "param parameter") @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogPostService.list(status, page, size, principal));
    }

    @Operation(summary = "Get a blog post by ID",
            description = "Administrators can read a post of any status; any other caller sees published posts only.")

    @GetMapping("/posts/{id}")
    public ResponseEntity<BlogPostDto> getPostById(
            @Parameter(description = "resource identifier") @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogPostService.findById(id, principal));
    }

    @Operation(summary = "Get a blog post by slug",
            description = "Administrators can read a post of any status; any other caller sees published posts only.")

    @GetMapping("/posts/slug/{slug}")
    public ResponseEntity<BlogPostDto> getPostBySlug(
            @Parameter(description = "resource identifier") @PathVariable String slug,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogPostService.findBySlug(slug, principal));
    }

    @Operation(summary = "List blog posts by author",
            description = "Administrators see posts of every status by this author; any other caller sees published posts only.")

    @GetMapping("/posts/author/{authorId}")
    public ResponseEntity<List<BlogPostDto>> getPostsByAuthor(
            @Parameter(description = "resource identifier") @PathVariable String authorId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogPostService.findByAuthorId(authorId, principal));
    }

    @Operation(summary = "Create a blog post")

    @PostMapping("/posts")
    public ResponseEntity<BlogPostDto> createPost(
            @Valid @RequestBody CreateBlogPostDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogPostService.create(dto, principal));
    }

    @Operation(summary = "Update a blog post")

    @PutMapping("/posts/{id}")
    public ResponseEntity<BlogPostDto> updatePost(
            @Parameter(description = "resource identifier") @PathVariable String id,
            @Valid @RequestBody UpdateBlogPostDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogPostService.update(id, dto, principal));
    }

    @Operation(summary = "Delete a blog post")

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<Void> deletePost(
            @Parameter(description = "resource identifier") @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        blogPostService.deleteById(id, principal);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List paginated comments for a blog post",
            description = "Administrators receive comments of every status (optionally narrowed by `status`); "
                    + "any other caller receives approved comments only.")

    @GetMapping("/comments/post/{blogPostId}")
    public ResponseEntity<Page<BlogCommentDto>> listCommentsByPost(
            @Parameter(description = "blog post identifier") @PathVariable String blogPostId,
            @Parameter(description = "page parameter") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "param parameter") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "status filter, honored for administrators only")
            @RequestParam(required = false) CommentStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogCommentService.listByPost(blogPostId, page, size, status, principal));
    }

    @Operation(summary = "List all comments for a blog post",
            description = "Administrators receive comments of every status (optionally narrowed by `status`); "
                    + "any other caller receives approved comments only.")

    @GetMapping("/comments/post/{blogPostId}/all")
    public ResponseEntity<List<BlogCommentDto>> getAllCommentsByPost(
            @Parameter(description = "resource identifier") @PathVariable String blogPostId,
            @Parameter(description = "status filter, honored for administrators only")
            @RequestParam(required = false) CommentStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogCommentService.findAllByPost(blogPostId, status, principal));
    }

    @Operation(summary = "Get a blog comment thread")

    @GetMapping("/comments/thread/{rootCommentId}")
    public ResponseEntity<List<BlogCommentDto>> getCommentThread(
            @Parameter(description = "resource identifier") @PathVariable String rootCommentId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogCommentService.findThread(rootCommentId, principal));
    }

    @Operation(summary = "Get a blog comment by ID")

    @GetMapping("/comments/{id}")
    public ResponseEntity<BlogCommentDto> getCommentById(
            @Parameter(description = "resource identifier") @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogCommentService.findById(id, principal));
    }

    @Operation(summary = "Create a blog comment")

    @PostMapping("/comments")
    public ResponseEntity<BlogCommentDto> createComment(
            @Valid @RequestBody CreateBlogCommentDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogCommentService.create(dto, principal));
    }

    @Operation(summary = "Moderate a blog comment")

    @PatchMapping("/comments/{id}/moderate")
    public ResponseEntity<Void> moderateComment(
            @Parameter(description = "resource identifier") @PathVariable String id,
            @Parameter(description = "status parameter") @RequestParam CommentStatus status,
            @Parameter(description = "note parameter") @RequestParam(required = false) String note,
            @AuthenticationPrincipal UserPrincipal principal) {
        blogCommentService.moderate(id, status, principal, note);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete a blog comment")

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(
            @Parameter(description = "resource identifier") @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        blogCommentService.deleteById(id, principal);
        return ResponseEntity.noContent().build();
    }
}
