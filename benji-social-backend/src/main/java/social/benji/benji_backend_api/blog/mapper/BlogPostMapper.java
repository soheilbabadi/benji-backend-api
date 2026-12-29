package social.benji.benji_backend_api.blog.mapper;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import social.benji.benji_backend_api.blog.domain.BlogPostModel;
import social.benji.benji_backend_api.blog.dto.BlogPostDto;
import social.benji.benji_backend_api.blog.dto.CreateBlogPostDto;
import social.benji.benji_backend_api.blog.dto.UpdateBlogPostDto;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

/**
 * MapStruct mapper between {@link BlogPostModel} and its DTOs.
 * Server-managed fields (id, slug, author identity, counters, timestamps)
 * are never writable from a client payload.
 */
@Mapper(componentModel = "spring")
public interface BlogPostMapper {

    BlogPostDto toDto(BlogPostModel model);

    List<BlogPostDto> toDtoList(List<BlogPostModel> models);

    /**
     * Maps a creation payload to a new post. Identity fields are stamped from
     * the authenticated principal via {@link #applyCreator}, never from the
     * payload. Counters/status-derived flags are set by the service.
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "title", source = "title")
    @Mapping(target = "content", source = "content")
    @Mapping(target = "tags", source = "tags")
    @Mapping(target = "categories", source = "categories")
    @Mapping(target = "attachmentIds", source = "attachmentIds")
    @Mapping(target = "blogPostStatus", source = "blogPostStatus")
    @Mapping(target = "authorName", source = "authorName")
    BlogPostModel toModel(CreateBlogPostDto dto);

    /**
     * Stamps author identity from the verified principal. {@code authorName}
     * falls back to the masked mobile, then to a stable "user-&lt;id&gt;"
     * placeholder when the payload did not supply one.
     */
    @Mapping(target = "authorId", expression = "java(creator.id() != null ? creator.id().toString() : null)")
    @Mapping(target = "authorName", expression = "java(resolveAuthorName(model.getAuthorName(), creator))")
    BlogPostModel applyCreator(@MappingTarget BlogPostModel model, UserPrincipal creator);

    /**
     * Partial update: only non-null fields of the payload are copied, so a
     * client can never clear server-managed fields it did not send.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "authorId", ignore = true)
    @Mapping(target = "authorName", ignore = true)
    @Mapping(target = "excerpt", ignore = true)
    @Mapping(target = "coverImageUrl", ignore = true)
    @Mapping(target = "views", ignore = true)
    @Mapping(target = "commentsCount", ignore = true)
    @Mapping(target = "likesCount", ignore = true)
    @Mapping(target = "featured", ignore = true)
    @Mapping(target = "published", ignore = true)
    @Mapping(target = "publishedAt", ignore = true)
    @Mapping(target = "scheduledFor", ignore = true)
    @Mapping(target = "readingTimeMinutes", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateModel(UpdateBlogPostDto dto, @MappingTarget BlogPostModel model);

    default String resolveAuthorName(String requested, UserPrincipal creator) {
        if (requested != null && !requested.isBlank()) {
            return requested.trim();
        }
        if (creator != null && creator.maskedMobile() != null && !creator.maskedMobile().isBlank()) {
            return creator.maskedMobile();
        }
        return creator != null && creator.id() != null ? "user-" + creator.id() : null;
    }
}
