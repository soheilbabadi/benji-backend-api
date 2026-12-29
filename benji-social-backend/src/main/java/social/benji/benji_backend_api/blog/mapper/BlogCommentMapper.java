package social.benji.benji_backend_api.blog.mapper;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import social.benji.benji_backend_api.blog.domain.BlogCommentModel;
import social.benji.benji_backend_api.blog.dto.BlogCommentDto;
import social.benji.benji_backend_api.blog.dto.CreateBlogCommentDto;

/**
 * MapStruct mapper between {@link BlogCommentModel} and its DTOs.
 * Server-managed fields (id, author identity, moderation state, thread
 * bookkeeping, timestamps) are never writable from a client payload.
 */
@Mapper(componentModel = "spring")
public interface BlogCommentMapper {

    BlogCommentDto toDto(BlogCommentModel model);

    List<BlogCommentDto> toDtoList(List<BlogCommentModel> models);

    /**
     * Maps a creation payload to a new comment. Thread fields, moderation
     * fields and timestamps stay unset - the service computes them.
     */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "blogPostId", source = "blogPostId")
    @Mapping(target = "content", source = "content")
    @Mapping(target = "parentId", source = "parentId")
    @Mapping(target = "clientRequestId", source = "clientRequestId")
    BlogCommentModel toModel(CreateBlogCommentDto dto);

    /**
     * Partial update used by the service for relinking children during delete.
     * Only the fields the service explicitly sets are copied.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateModel(BlogCommentModel source, @MappingTarget BlogCommentModel target);
}
