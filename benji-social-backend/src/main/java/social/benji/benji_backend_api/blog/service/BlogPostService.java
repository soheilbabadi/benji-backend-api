package social.benji.benji_backend_api.blog.service;

import org.springframework.data.domain.Page;
import social.benji.benji_backend_api.blog.dto.BlogPostDto;
import social.benji.benji_backend_api.blog.dto.CreateBlogPostDto;
import social.benji.benji_backend_api.blog.dto.UpdateBlogPostDto;
import social.benji.benji_backend_api.blog.enums.BlogPostStatus;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;

public interface BlogPostService {

    /**
     * Paginated list of posts, newest first. Unpublished posts (DRAFT,
     * PENDING_REVIEW, ARCHIVED) are only visible to ROLE_ADMIN; any other caller
     * always receives PUBLISHED posts regardless of the requested status.
     */
    Page<BlogPostDto> list(BlogPostStatus status, int page, int size, UserPrincipal viewer);

    /** Single post; ROLE_ADMIN sees any status, everyone else published only. */
    BlogPostDto findById(String id, UserPrincipal viewer);

    /** Single post by slug; ROLE_ADMIN sees any status, everyone else published only. */
    BlogPostDto findBySlug(String slug, UserPrincipal viewer);

    /** Posts by creator; ROLE_ADMIN sees any status, everyone else published only. */
    List<BlogPostDto> findByAuthorId(String authorId, UserPrincipal viewer);

    /** Creates a post stamped with {@code creator} as author; ROLE_ADMIN only. */
    BlogPostDto create(CreateBlogPostDto dto, UserPrincipal creator);

    /** Updates a post (including publish/unpublish); ROLE_ADMIN only. */
    BlogPostDto update(String id, UpdateBlogPostDto dto, UserPrincipal editor);

    /** Deletes a post and its comments; ROLE_ADMIN only. */
    void deleteById(String id, UserPrincipal requester);
}
