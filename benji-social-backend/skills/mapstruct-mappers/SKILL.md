---
name: mapstruct-mappers
description: Rule 2 - every model must have a MapStruct mapper (@Mapper(componentModel = "spring")) with entity->DTO and DTO->entity methods. Use when creating or completing a MapStruct mapper, when a mapper already exists and needs finishing, or when deciding mapper package/method naming in this repo.
---

# Rule 2 - one MapStruct mapper per model

## Rule

For every model there is a MapStruct interface annotated `@Mapper(componentModel = "spring")`
exposing mapping between entity and DTO (`toDto(entity)` and `toModel(dto)` / `toEntity(dto)`).
If a mapper already exists, **complete it** instead of creating a new one.

## Existing pattern to copy (`consultation/mapper/ConsultationMapper.java`)

```java
@Mapper(componentModel = "spring", uses = ConsultationAnswerMapper.class)
public interface ConsultationMapper {

    ConsultationDto toDto(Consultation consultation);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "petId", source = "petId")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "subject", source = "subject")
    Consultation toModel(ConsultationDto consultationDto);
}
```

## Conventions

- Interface name `XxxMapper`, package `<module>.mapper` (or `<module>.service.mapper` /
  `<module>.controller.mapper` where that is the module's existing convention).
- Entity -> DTO: `XxxDto toDto(Xxx entity)`; add `List<XxxDto> toDto(List<Xxx> entities)` when a
  collection mapping is needed.
- DTO -> entity: this repo's existing mappers use **`toModel`**. Keep `toEntity` only where a module
  already uses it; report the choice per module.
- DTO -> entity methods **must** be `@BeanMapping(ignoreByDefault = true)` with explicit `@Mapping`s
  so client payloads can never set server-managed fields (`id`, `ownerId`, `publicId`, `status`,
  `version`, `createdAt`, ...).
- `uses = {...}` when the DTO embeds another DTO/mapper (nested graph).
- Mappers stay stateless; no business logic. Use `qualifiedByName` helper methods rather than
  long `expression = "java(...)"` strings.
- Mapper is a Spring bean -> inject by constructor (no `@Autowired` fields, no `static` access).
- MapStruct + Lombok are already wired via `lombok-mapstruct-binding` in `annotationProcessorPaths`;
  do not change `pom.xml` and do not annotate the mapper for Lombok.
- Never edit generated sources under `target/generated-sources/annotations`.

## Checklist

- [ ] `@Mapper(componentModel = "spring")` present
- [ ] entity -> DTO method (plus collection variant if needed)
- [ ] DTO -> entity method with `@BeanMapping(ignoreByDefault = true)` and explicit `@Mapping`s
- [ ] every unmapped target/source warning resolved (`unmappedTargetPolicy = ReportingPolicy.ERROR`
      is acceptable to enforce completeness)
- [ ] `./mvnw -o clean compile` generates `target/generated-sources/annotations/**/XxxMapperImpl.java`
- [ ] no duplicate mapper for the same model

## Verification

```bash
grep -rln 'org.mapstruct.Mapper' --include=*.java src/main/java | wc -l   # == number of models with a DTO
grep -rln 'org.mapstruct.Mapper' --include=*.java src/main/java | sort
find target/generated-sources/annotations -name '*MapperImpl.java' | wc -l
```

Baseline: only `consultation/mapper/*Mapper.java` uses MapStruct today; the rest of the modules
have hand-written conversion (see `no-manual-mapping`).
