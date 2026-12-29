package social.benji.benji_backend_api.blog.service;

import org.springframework.data.domain.Page;
import social.benji.benji_backend_api.blog.dto.BlogCommentDto;
import social.benji.benji_backend_api.blog.dto.CreateBlogCommentDto;
import social.benji.benji_backend_api.blog.enums.CommentStatus;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;

public interface BlogCommentService {

    /**
     * Paginated comments for a post, newest first. ROLE_ADMIN receives every
     * status (narrowed by {@code status} when supplied); any other caller only
     * ever receives approved comments.
     */
    Page<BlogCommentDto> listByPost(String blogPostId, int page, int size,
                                    CommentStatus status, UserPrincipal viewer);

    /**
     * Every comment of a post; ROLE_ADMIN sees all statuses (narrowed by
     * {@code status} when supplied), others approved only.
     */
    List<BlogCommentDto> findAllByPost(String blogPostId, CommentStatus status, UserPrincipal viewer);

    /** Whole thread (root + replies) for a top-level comment. */
    List<BlogCommentDto> findThread(String rootCommentId, UserPrincipal viewer);

    BlogCommentDto findById(String id, UserPrincipal viewer);

    /**
     * Creates a comment. Open to anonymous visitors: with no principal the
     * display name comes from the payload and {@code authorId} stays null.
     * Authenticated authors are identified by the verified principal. New
     * comments always enter the moderation workflow as PENDING.
     */
    BlogCommentDto create(CreateBlogCommentDto dto, UserPrincipal author);

    /** Moderation is restricted to ROLE_ADMIN. */
    void moderate(String id, CommentStatus status, UserPrincipal moderator, String note);

    /**
     * Permanently deletes a comment; ROLE_ADMIN only. Direct replies are
     * reparented to the deleted comment's parent so they stay reachable instead
     * of being orphaned.
     */
    void deleteById(String id, UserPrincipal requester);
}