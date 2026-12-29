package social.benji.benji_backend_api.blog.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.blog.domain.BlogCommentModel;
import social.benji.benji_backend_api.blog.domain.BlogPostModel;
import social.benji.benji_backend_api.blog.dto.BlogCommentDto;
import social.benji.benji_backend_api.blog.dto.CreateBlogCommentDto;
import social.benji.benji_backend_api.blog.enums.BlogPostStatus;
import social.benji.benji_backend_api.blog.enums.CommentStatus;
import social.benji.benji_backend_api.blog.mapper.BlogCommentMapper;
import social.benji.benji_backend_api.blog.repository.BlogCommentRepository;
import social.benji.benji_backend_api.blog.repository.BlogPostRepository;
import social.benji.benji_backend_api.blog.security.BlogAuthorizationService;
import social.benji.benji_backend_api.blog.service.BlogCommentService;
import social.benji.benji_backend_api.blog.service.CommentSubmissionRateLimiter;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogCommentServiceImpl implements BlogCommentService {

    private static final int MAX_DEPTH = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final BlogCommentRepository blogCommentRepository;
    private final BlogPostRepository blogPostRepository;
    private final BlogCommentMapper blogCommentMapper;
    private final BlogAuthorizationService blogAuthorization;
    private final CommentSubmissionRateLimiter commentRateLimiter;

    @Override
    public Page<BlogCommentDto> listByPost(String blogPostId, int page, int size,
                                           CommentStatus status, UserPrincipal viewer) {
        requirePublishedPost(blogPostId);
        Pageable pageable = PageRequest.of(
                requireValidPage(page), requireValidPageSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
        // Administrators see every status (optionally narrowed by `status`);
        // everyone else only ever sees approved comments.
        if (blogAuthorization.isAdmin(viewer)) {
            return status == null
                    ? blogCommentRepository.findByBlogPostId(blogPostId, pageable).map(blogCommentMapper::toDto)
                    : blogCommentRepository.findByBlogPostIdAndStatus(blogPostId, status, pageable)
                            .map(blogCommentMapper::toDto);
        }
        return blogCommentRepository.findByBlogPostIdAndStatus(blogPostId, CommentStatus.APPROVED, pageable)
                .map(blogCommentMapper::toDto);
    }

    @Override
    public List<BlogCommentDto> findAllByPost(String blogPostId, CommentStatus status, UserPrincipal viewer) {
        requirePublishedPost(blogPostId);
        if (blogAuthorization.isAdmin(viewer)) {
            return status == null
                    ? blogCommentMapper.toDtoList(blogCommentRepository.findByBlogPostId(blogPostId))
                    : blogCommentMapper.toDtoList(
                            blogCommentRepository.findByBlogPostIdAndStatus(blogPostId, status));
        }
        return blogCommentMapper.toDtoList(
                blogCommentRepository.findByBlogPostIdAndStatus(blogPostId, CommentStatus.APPROVED));
    }

    @Override
    public List<BlogCommentDto> findThread(String rootCommentId, UserPrincipal viewer) {
        BlogCommentModel root = requireVisibleRoot(rootCommentId, viewer);
        requirePublishedPost(root.getBlogPostId());
        if (blogAuthorization.isAdmin(viewer)) {
            return blogCommentMapper.toDtoList(blogCommentRepository.findByRootCommentId(rootCommentId));
        }
        return blogCommentMapper.toDtoList(
                blogCommentRepository.findByRootCommentIdAndStatus(rootCommentId, CommentStatus.APPROVED));
    }

    @Override
    public BlogCommentDto findById(String id, UserPrincipal viewer) {
        BlogCommentModel comment = blogAuthorization.isAdmin(viewer)
                ? blogCommentRepository.findById(id)
                        .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("Comment not found with id: " + id))
                : blogCommentRepository.findByIdAndStatus(id, CommentStatus.APPROVED)
                        .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("Comment not found with id: " + id));
        requirePublishedPost(comment.getBlogPostId());
        return blogCommentMapper.toDto(comment);
    }

    @Override
    @Transactional
    public BlogCommentDto create(CreateBlogCommentDto dto, UserPrincipal author) {
        if (dto == null || dto.getContent() == null || dto.getContent().isBlank()) {
            throw new BenjiCustomException.ValidationException("Comment content must not be blank");
        }
        if (dto.getBlogPostId() == null || dto.getBlogPostId().isBlank()) {
            throw new BenjiCustomException.ValidationException("blogPostId is required");
        }

        // Anonymous submissions carry no principal; their identity is the display
        // name from the payload and their authorId stays null.
        boolean anonymous = author == null || author.id() == null;
        String authorId = anonymous ? null : author.id().toString();
        if (anonymous) {
            commentRateLimiter.acquire();
            requireAnonymousAuthorName(dto.getAuthorName());
        }

        // Idempotency: return the already-created comment for a repeated client request id.
        if (dto.getClientRequestId() != null && !dto.getClientRequestId().isBlank()) {
            var existing = blogCommentRepository.findByClientRequestId(dto.getClientRequestId());
            if (existing.isPresent()) {
                return blogCommentMapper.toDto(existing.get());
            }
        }

        BlogPostModel post = blogPostRepository.findById(dto.getBlogPostId())
                .orElseThrow(() -> new BenjiCustomException.ParentNotFoundException("Blog post not found with id: " + dto.getBlogPostId()));

        BlogCommentModel parent = null;
        if (dto.getParentId() != null && !dto.getParentId().isBlank()) {
            parent = getExisting(dto.getParentId());
            if (!post.getId().equals(parent.getBlogPostId())) {
                throw new BenjiCustomException.ValidationException("Parent comment belongs to a different post");
            }
            if (parent.getDepth() != null && parent.getDepth() >= MAX_DEPTH) {
                throw new BenjiCustomException.ValidationException("Comment thread nesting limit reached");
            }
        }

        // Authenticated authors are identified by the verified principal; anonymous
        // ones by the display name they submitted.
        String displayName = anonymous
                ? dto.getAuthorName().trim()
                : (author.maskedMobile() != null && !author.maskedMobile().isBlank()
                        ? author.maskedMobile()
                        : "user-" + authorId);

        BlogCommentModel model = BlogCommentModel.builder()
                .blogPostId(post.getId())
                .authorId(authorId)
                .authorName(displayName)
                .authorEmail(anonymous ? trimToNull(dto.getAuthorEmail()) : null)
                .content(dto.getContent())
                .parentId(parent != null ? parent.getId() : null)
                .rootCommentId(parent == null ? null : (Boolean.TRUE.equals(parent.getTopLevel()) ? parent.getId() : parent.getRootCommentId()))
                .topLevel(parent == null)
                .depth(parent == null ? 0 : parent.getDepth() + 1)
                .repliesCount(0)
                .status(CommentStatus.PENDING)
                .edited(false)
                .clientRequestId(dto.getClientRequestId())
                .createdAt(Instant.now())
                .build();

        BlogCommentModel saved = blogCommentRepository.save(model);

        if (saved.getRootCommentId() == null) {
            // Top-level comment: it is its own thread root; store id so thread queries work.
            saved.setRootCommentId(saved.getId());
            saved = blogCommentRepository.save(saved);
        }
        if (parent != null) {
            parent.setRepliesCount((parent.getRepliesCount() == null ? 0 : parent.getRepliesCount()) + 1);
            blogCommentRepository.save(parent);
        }

        post.setCommentsCount((int) blogCommentRepository.countByBlogPostIdAndStatus(post.getId(), CommentStatus.APPROVED));
        blogPostRepository.save(post);

        return blogCommentMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void moderate(String id, CommentStatus status, UserPrincipal moderator, String note) {
        blogAuthorization.requireAdmin(moderator);
        BlogCommentModel comment = getExisting(id);
        comment.setStatus(status);
        comment.setModeratedBy(moderator != null && moderator.id() != null ? moderator.id().toString() : null);
        comment.setModeratedAt(Instant.now());
        comment.setModerationNote(note);
        blogCommentRepository.save(comment);

        refreshPostCommentCount(comment.getBlogPostId());
    }

    @Override
    @Transactional
    public void deleteById(String id, UserPrincipal requester) {
        // Only the blog administrator deletes comments, regardless of authorId.
        blogAuthorization.requireAdmin(requester);
        BlogCommentModel comment = getExisting(id);

        // Decrement the original parent's reply counter before relinking children.
        if (comment.getParentId() != null) {
            blogCommentRepository.findById(comment.getParentId()).ifPresent(parent -> {
                int count = parent.getRepliesCount() == null ? 0 : parent.getRepliesCount();
                parent.setRepliesCount(Math.max(0, count - 1));
                blogCommentRepository.save(parent);
            });
        }

        // Keeps other authors' replies reachable: they are relinked onto the deleted
        // comment's parent instead of pointing at a document that no longer exists
        // (which made thread lookups 404 while the replies still sat in the DB).
        reparentChildren(comment);

        blogCommentRepository.deleteById(id);
        refreshPostCommentCount(comment.getBlogPostId());
    }

    private void reparentChildren(BlogCommentModel deleted) {
        List<BlogCommentModel> children = blogCommentRepository.findByParentId(deleted.getId());
        if (children.isEmpty()) {
            return;
        }
        String newParentId = deleted.getParentId();
        for (BlogCommentModel child : children) {
            child.setParentId(newParentId);
            if (newParentId == null) {
                // Child of a top-level root becomes a new thread root.
                child.setRootCommentId(child.getId());
                child.setTopLevel(true);
                child.setDepth(0);
            } else {
                // Child keeps its original thread; only the direct parent changed.
                child.setTopLevel(false);
                child.setDepth(Math.max(0, (deleted.getDepth() == null ? 0 : deleted.getDepth())));
            }
        }
        blogCommentRepository.saveAll(children);
        // Relinked children are now direct replies of the surviving parent (when
        // there is none, they became roots and no counter needs updating).
        if (newParentId != null) {
            blogCommentRepository.findById(newParentId).ifPresent(parent -> {
                int count = parent.getRepliesCount() == null ? 0 : parent.getRepliesCount();
                parent.setRepliesCount(count + children.size());
                blogCommentRepository.save(parent);
            });
        }
    }

    private int requireValidPage(int page) {
        if (page < 0) {
            throw new BenjiCustomException.ValidationException("page must be zero or greater");
        }
        return page;
    }

    private int requireValidPageSize(int size) {
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BenjiCustomException.ValidationException(
                    "size must be between 1 and " + MAX_PAGE_SIZE);
        }
        return size;
    }

    private void refreshPostCommentCount(String blogPostId) {
        blogPostRepository.findById(blogPostId).ifPresent(post -> {
            post.setCommentsCount((int) blogCommentRepository.countByBlogPostIdAndStatus(blogPostId, CommentStatus.APPROVED));
            blogPostRepository.save(post);
        });
    }

    private BlogCommentModel getExisting(String id) {
        return blogCommentRepository.findById(id)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("Comment not found with id: " + id));
    }

    /** A thread root is visible to admins in any status, to others only when approved. */
    private BlogCommentModel requireVisibleRoot(String rootCommentId, UserPrincipal viewer) {
        if (blogAuthorization.isAdmin(viewer)) {
            return getExisting(rootCommentId);
        }
        return blogCommentRepository.findByIdAndStatus(rootCommentId, CommentStatus.APPROVED)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Comment not found with id: " + rootCommentId));
    }

    private void requireAnonymousAuthorName(String authorName) {
        if (authorName == null || authorName.isBlank()) {
            throw new BenjiCustomException.ValidationException("authorName is required for anonymous comments");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void requirePublishedPost(String blogPostId) {
        if (!blogPostRepository.existsByIdAndBlogPostStatus(blogPostId, BlogPostStatus.PUBLISHED)) {
            throw new BenjiCustomException.ResourceNotFoundException("Blog post not found with id: " + blogPostId);
        }
    }
}
