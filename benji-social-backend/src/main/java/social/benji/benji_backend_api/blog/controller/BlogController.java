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
@Tag(name = "Blog", description = "Blog API endpoints")
@RestController
@RequestMapping("/api/blog")
@RequiredArgsConstructor
public class BlogController {

    private final BlogPostService blogPostService;
    private final BlogCommentService blogCommentService;

    @Operation(summary = "List posts", description = "Executes the listPosts endpoint.")
    @GetMapping("/posts")
    public ResponseEntity<Page<BlogPostDto>> listPosts(
            @Parameter(description = "status parameter") @RequestParam(required = false) BlogPostStatus status,
            @Parameter(description = "page parameter") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "param parameter") @RequestParam(defaultValue = "10") int size) {
        if (status == null) {
            return ResponseEntity.ok(blogPostService.list(page, size));
        }
        return ResponseEntity.ok(blogPostService.list(status, page, size));
    }

    @Operation(summary = "Get post by id", description = "Executes the getPostById endpoint.")

    @GetMapping("/posts/{id}")
    public ResponseEntity<BlogPostDto> getPostById(@Parameter(description = "resource identifier") @PathVariable String id) {
        return ResponseEntity.ok(blogPostService.findById(id));
    }

    @Operation(summary = "Get post by slug", description = "Executes the getPostBySlug endpoint.")

    @GetMapping("/posts/slug/{slug}")
    public ResponseEntity<BlogPostDto> getPostBySlug(@Parameter(description = "resource identifier") @PathVariable String slug) {
        return ResponseEntity.ok(blogPostService.findBySlug(slug));
    }

    @Operation(summary = "Get posts by author", description = "Executes the getPostsByAuthor endpoint.")

    @GetMapping("/posts/author/{authorId}")
    public ResponseEntity<List<BlogPostDto>> getPostsByAuthor(@Parameter(description = "resource identifier") @PathVariable String authorId) {
        return ResponseEntity.ok(blogPostService.findByAuthorId(authorId));
    }

    @Operation(summary = "Create post", description = "Executes the createPost endpoint.")

    @PostMapping("/posts")
    public ResponseEntity<BlogPostDto> createPost(
            @Valid @RequestBody CreateBlogPostDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogPostService.create(dto, principal));
    }

    @Operation(summary = "Update post", description = "Executes the updatePost endpoint.")

    @PutMapping("/posts/{id}")
    public ResponseEntity<BlogPostDto> updatePost(
            @Parameter(description = "resource identifier") @PathVariable String id,
            @Valid @RequestBody UpdateBlogPostDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogPostService.update(id, dto, principal));
    }

    @Operation(summary = "Delete post", description = "Executes the deletePost endpoint.")

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<Void> deletePost(
            @Parameter(description = "resource identifier") @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        blogPostService.deleteById(id, principal);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List comments by post", description = "Executes the listCommentsByPost endpoint.")

    @GetMapping("/comments/post/{blogPostId}")
    public ResponseEntity<Page<BlogCommentDto>> listCommentsByPost(
            @Parameter(description = "blog post identifier") @PathVariable String blogPostId,
            @Parameter(description = "page parameter") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "param parameter") @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(blogCommentService.listByPost(blogPostId, page, size));
    }

    @Operation(summary = "Get all comments by post", description = "Executes the getAllCommentsByPost endpoint.")

    @GetMapping("/comments/post/{blogPostId}/all")
    public ResponseEntity<List<BlogCommentDto>> getAllCommentsByPost(@Parameter(description = "resource identifier") @PathVariable String blogPostId) {
        return ResponseEntity.ok(blogCommentService.findAllByPost(blogPostId));
    }

    @Operation(summary = "Get comment thread", description = "Executes the getCommentThread endpoint.")

    @GetMapping("/comments/thread/{rootCommentId}")
    public ResponseEntity<List<BlogCommentDto>> getCommentThread(@Parameter(description = "resource identifier") @PathVariable String rootCommentId) {
        return ResponseEntity.ok(blogCommentService.findThread(rootCommentId));
    }

    @Operation(summary = "Get comment by id", description = "Executes the getCommentById endpoint.")

    @GetMapping("/comments/{id}")
    public ResponseEntity<BlogCommentDto> getCommentById(@Parameter(description = "resource identifier") @PathVariable String id) {
        return ResponseEntity.ok(blogCommentService.findById(id));
    }

    @Operation(summary = "Create comment", description = "Executes the createComment endpoint.")

    @PostMapping("/comments")
    public ResponseEntity<BlogCommentDto> createComment(
            @Valid @RequestBody CreateBlogCommentDto dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogCommentService.create(dto, principal));
    }

    @Operation(summary = "Like comment", description = "Executes the likeComment endpoint.")

    @PostMapping("/comments/{id}/like")
    public ResponseEntity<BlogCommentDto> likeComment(@Parameter(description = "resource identifier") @PathVariable String id) {
        return ResponseEntity.ok(blogCommentService.like(id));
    }

    @Operation(summary = "Unlike comment", description = "Executes the unlikeComment endpoint.")

    @DeleteMapping("/comments/{id}/like")
    public ResponseEntity<BlogCommentDto> unlikeComment(@Parameter(description = "resource identifier") @PathVariable String id) {
        return ResponseEntity.ok(blogCommentService.unlike(id));
    }

    @Operation(summary = "Moderate comment", description = "Executes the moderateComment endpoint.")

    @PatchMapping("/comments/{id}/moderate")
    public ResponseEntity<Void> moderateComment(
            @Parameter(description = "resource identifier") @PathVariable String id,
            @Parameter(description = "status parameter") @RequestParam CommentStatus status,
            @Parameter(description = "note parameter") @RequestParam(required = false) String note,
            @AuthenticationPrincipal UserPrincipal principal) {
        blogCommentService.moderate(id, status, principal, note);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete comment", description = "Executes the deleteComment endpoint.")

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(
            @Parameter(description = "resource identifier") @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        blogCommentService.deleteById(id, principal);
        return ResponseEntity.noContent().build();
    }
}
