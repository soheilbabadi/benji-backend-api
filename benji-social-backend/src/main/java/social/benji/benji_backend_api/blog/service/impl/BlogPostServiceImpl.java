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
import social.benji.benji_backend_api.blog.dto.BlogPostDto;
import social.benji.benji_backend_api.blog.dto.BlogPostMapper;
import social.benji.benji_backend_api.blog.dto.CreateBlogPostDto;
import social.benji.benji_backend_api.blog.dto.UpdateBlogPostDto;
import social.benji.benji_backend_api.blog.enums.BlogPostStatus;
import social.benji.benji_backend_api.blog.repository.BlogCommentRepository;
import social.benji.benji_backend_api.blog.repository.BlogPostRepository;
import social.benji.benji_backend_api.blog.service.BlogPostService;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BlogPostServiceImpl implements BlogPostService {

    private static final int WORDS_PER_MINUTE = 200;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    /** Persian/Arabic letter -> latin approximation, used only to build slugs. */
    private static final Map<Character, String> PERSIAN_TRANSLITERATION = Map.ofEntries(
            Map.entry('آ', "a"), Map.entry('ا', "a"), Map.entry('ب', "b"), Map.entry('پ', "p"),
            Map.entry('ت', "t"), Map.entry('ث', "s"), Map.entry('ج', "j"), Map.entry('چ', "ch"),
            Map.entry('ح', "h"), Map.entry('خ', "kh"), Map.entry('د', "d"), Map.entry('ذ', "z"),
            Map.entry('ر', "r"), Map.entry('ز', "z"), Map.entry('ژ', "zh"), Map.entry('س', "s"),
            Map.entry('ش', "sh"), Map.entry('ص', "s"), Map.entry('ض', "z"), Map.entry('ط', "t"),
            Map.entry('ظ', "z"), Map.entry('ع', "a"), Map.entry('غ', "gh"), Map.entry('ف', "f"),
            Map.entry('ق', "gh"), Map.entry('ک', "k"), Map.entry('ك', "k"), Map.entry('گ', "g"),
            Map.entry('ل', "l"), Map.entry('م', "m"), Map.entry('ن', "n"), Map.entry('و', "v"),
            Map.entry('ه', "h"), Map.entry('ی', "y"), Map.entry('ي', "y"), Map.entry('ء', "a"),
            Map.entry('ئ', "y"), Map.entry('أ', "a"), Map.entry('إ', "e"), Map.entry('ؤ', "o"),
            Map.entry('ة', "h"), Map.entry('ى', "a"),
            // Persian digits -> latin, so "مقاله ۱۴۰۳" keeps its number.
            Map.entry('۰', "0"), Map.entry('۱', "1"), Map.entry('۲', "2"), Map.entry('۳', "3"),
            Map.entry('۴', "4"), Map.entry('۵', "5"), Map.entry('۶', "6"), Map.entry('۷', "7"),
            Map.entry('۸', "8"), Map.entry('۹', "9"));

    private final BlogPostRepository blogPostRepository;
    private final BlogCommentRepository blogCommentRepository;

    @Override
    public Page<BlogPostDto> list(BlogPostStatus status, int page, int size, UserPrincipal viewer) {
        Pageable pageable = PageRequest.of(
                requireValidPage(page), requireValidPageSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
        // Unpublished posts are private to admins; everyone else only ever sees
        // PUBLISHED posts, whatever status they asked for.
        BlogPostStatus effectiveStatus = isAdmin(viewer) && status != null ? status : BlogPostStatus.PUBLISHED;
        return blogPostRepository.findByBlogPostStatus(effectiveStatus, pageable)
                .map(BlogPostMapper::toDto);
    }

    @Override
    public BlogPostDto findById(String id) {
        return blogPostRepository.findByIdAndBlogPostStatus(id, BlogPostStatus.PUBLISHED)
                .map(BlogPostMapper::toDto)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("Blog post not found with id: " + id));
    }

    @Override
    public BlogPostDto findBySlug(String slug) {
        return blogPostRepository.findBySlugAndBlogPostStatus(slug, BlogPostStatus.PUBLISHED)
                .map(BlogPostMapper::toDto)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("Blog post not found with slug: " + slug));
    }

    @Override
    public List<BlogPostDto> findByAuthorId(String authorId) {
        return BlogPostMapper.toDtoList(
                blogPostRepository.findByAuthorIdAndBlogPostStatus(authorId, BlogPostStatus.PUBLISHED));
    }

    @Override
    public BlogPostDto create(CreateBlogPostDto dto, UserPrincipal creator) {
        if (dto == null || dto.getTitle() == null || dto.getTitle().isBlank()) {
            throw new BenjiCustomException.ValidationException("Blog post title must not be blank");
        }

        BlogPostModel model = BlogPostMapper.toEntity(dto, creator);
        // An omitted status defaults to DRAFT. Leaving it null would make the post
        // unreachable: every read path filters on a concrete status.
        if (model.getBlogPostStatus() == null) {
            model.setBlogPostStatus(BlogPostStatus.DRAFT);
        }
        model.setSlug(buildUniqueSlug(dto.getTitle()));
        model.setExcerpt(buildExcerpt(dto.getContent()));
        model.setReadingTimeMinutes(estimateReadingTimeMinutes(dto.getContent()));
        model.setPublished(BlogPostStatus.PUBLISHED == model.getBlogPostStatus());
        if (Boolean.TRUE.equals(model.getPublished())) {
            model.setPublishedAt(Instant.now());
        }

        model.setCreatedAt(Instant.now());

        return BlogPostMapper.toDto(blogPostRepository.save(model));
    }

    @Override
    public BlogPostDto update(String id, UpdateBlogPostDto dto, UserPrincipal editor) {
        BlogPostModel model = blogPostRepository.findById(id)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("Blog post not found with id: " + id));
        requireOwnership(model, editor, "update");

        boolean wasPublished = BlogPostStatus.PUBLISHED == model.getBlogPostStatus();
        BlogPostMapper.updateEntity(dto, model);
        boolean isPublished = BlogPostStatus.PUBLISHED == model.getBlogPostStatus();
        model.setPublished(isPublished);
        if (!wasPublished && isPublished) {
            model.setPublishedAt(Instant.now());
        } else if (wasPublished && !isPublished) {
            // Unpublishing clears the go-live stamp so listings and feeds stop
            // treating the post as live.
            model.setPublishedAt(null);
        }
        if (dto.getContent() != null) {
            model.setExcerpt(buildExcerpt(dto.getContent()));
            model.setReadingTimeMinutes(estimateReadingTimeMinutes(dto.getContent()));
        }

        return BlogPostMapper.toDto(blogPostRepository.save(model));
    }

    @Override
    @Transactional
    public void deleteById(String id, UserPrincipal requester) {
        BlogPostModel post = blogPostRepository.findById(id)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("Blog post not found with id: " + id));
        requireOwnership(post, requester, "delete");

        // Remove all comments associated with the post from the database, then the post itself.
        List<BlogCommentModel> comments = blogCommentRepository.findByBlogPostId(post.getId());
        if (!comments.isEmpty()) {
            blogCommentRepository.deleteAll(comments);
        }
        blogPostRepository.deleteById(post.getId());
    }

    /**
     * Only the author may modify their own post; ROLE_ADMIN bypasses the check.
     * Throws ForbiddenException (mapped to HTTP 403) otherwise.
     */
    private void requireOwnership(BlogPostModel post, UserPrincipal requester, String action) {
        if (isAdmin(requester)) {
            return;
        }
        String callerId = requester != null && requester.id() != null ? requester.id().toString() : null;
        if (callerId == null || !callerId.equals(post.getAuthorId())) {
            throw new BenjiCustomException.ResourceForbiddenException(
                    "Only the author or an admin can " + action + " this blog post");
        }
    }

    private boolean isAdmin(UserPrincipal principal) {
        return principal != null && principal.authorities() != null
                && principal.authorities().stream().anyMatch(a -> ROLE_ADMIN.equals(a.getAuthority()));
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

    private String buildUniqueSlug(String title) {
        String base = slugify(title);
        if (base.isBlank()) {
            // Nothing latin-usable (e.g. an emoji-only title): fall back to a
            // stable timestamp prefix so the slug stays human-scannable.
            base = "post-" + Instant.now().toEpochMilli();
        }
        String slug = base;
        int suffix = 1;
        while (blogPostRepository.existsBySlug(slug)) {
            slug = base + "-" + suffix++;
        }
        return slug;
    }

    /**
     * Builds a latin slug. Persian/Arabic titles are the norm for this app, so
     * they are transliterated first; without it every such title collapsed to
     * the same "post" slug.
     */
    private String slugify(String title) {
        if (title == null || title.isBlank()) {
            return "";
        }
        return transliterate(title)
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");
    }

    private String transliterate(String input) {
        StringBuilder out = new StringBuilder(input.length());
        for (char c : input.toCharArray()) {
            String mapped = PERSIAN_TRANSLITERATION.get(c);
            out.append(mapped != null ? mapped : c);
        }
        return out.toString();
    }

    private String buildExcerpt(String content) {
        if (content == null || content.isBlank()) {
            return null;
        }
        String plain = content.replaceAll("[#*_>`\\[\\]]", " ").trim();
        return plain.length() <= 200 ? plain : plain.substring(0, 200).trim() + "...";
    }

    private Integer estimateReadingTimeMinutes(String content) {
        if (content == null || content.isBlank()) {
            return 0;
        }
        long words = content.trim().split("\\s+").length;
        return Math.max(1, (int) Math.ceil((double) words / WORDS_PER_MINUTE));
    }
}
