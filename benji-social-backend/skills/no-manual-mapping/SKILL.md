---
name: no-manual-mapping
description: Rule 3 - eliminate every hand-written model<->DTO conversion (BeanUtils.copyProperties, setX(getX()) chains, new XxxDto(...) conversions, private toDto/toEntity helpers) and replace it with the MapStruct mapper, then delete dead code and imports. Use when refactoring mapping code or reviewing a diff that hand-maps entities.
---

# Rule 3 - replace all manual mappings with MapStruct

## Rule

No hand-written model <-> DTO mapping may remain. Replace each with a call to the model's MapStruct
mapper (`mapstruct-mappers`), then delete the now-unused manual method and its imports.
Never touch `target/generated-sources`.

## Find them

```bash
grep -rn 'BeanUtils.copyProperties'                                              --include=*.java src/main/java
grep -rn -E 'new [A-Z][A-Za-z]*(Dto|Response)\('                                --include=*.java src/main/java
grep -rn -E '\.set[A-Z][A-Za-z]*\(\s*[a-zA-Z]+\.[gG]et'                          --include=*.java src/main/java
grep -rn -E '\b(toDto|toEntity|toModel|mapTo|fromEntity|asDto)\s*\('            --include=*.java src/main/java
grep -rn 'static .*Dto .*Model\b'                                                --include=*.java src/main/java
```

Manual mapping shapes to look for in this repo: private `toDto(...)`/`toResponse(...)` helpers in
services, `new XxxResponse(x.getId(), x.getName(), ...)` positional constructors, and
`@Builder`-then-set blocks. Also check `lostfound/web/LostFoundMapper.java` and
`lostfound/web/dto/LostFoundDtos.java` - a hand-written "mapper" class and a DTO container class,
which should become the MapStruct interface + one DTO per model.

## Replace

1. Inject the mapper bean by constructor (`@RequiredArgsConstructor` or explicit constructor - the
   codebase uses both; no `@Autowired` fields).
2. Swap the conversion call for `mapper.toDto(entity)` / `mapper.toModel(dto)`.
3. Delete the private helper once every call site is migrated, plus imports that became unused
   (`java.util.stream.Collectors` chains, `BeanUtils`, now-unused DTO imports).
4. Keep behaviour identical: same JSON shape, same null handling, same `READ_ONLY`/`@JsonIgnore`
   semantics, same default values and derived fields.
5. Watch for name clashes: `payment/PaymentGateway` and `payment/domain/PaymentStatus`,
   `payment/domain/valueobject/PaymentStatus` exist twice in different packages - use explicit
   imports after introducing mappers.
6. `git diff --stat -- target/generated-sources` must stay empty.

## Checklist

- [ ] the four greps above return nothing (except MapStruct `@Mapper` interface declarations)
- [ ] no private conversion helper left behind
- [ ] no unused imports left (`./mvnw -o clean compile` shows no new warnings in touched files)
- [ ] `lostfound/web/*Mapper`/`LostFoundDtos` either converted to MapStruct or reported as a
      deliberate exception
- [ ] generated MapStruct impl untouched
