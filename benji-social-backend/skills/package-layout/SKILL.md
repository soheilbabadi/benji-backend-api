---
name: package-layout
description: Layer naming law for this repository - api becomes controller, application becomes service, infrastructure/persistence becomes repository with the intermediate sub-packages removed. Use when adding or moving a module/package, when you find api/application/infrastructure/persistence packages, or as part of any refactor that touches package structure.
---

# Package layout law

Base package: `social.benji.benji_backend_api`. One package per feature module, one layer package
per layer.

## Hard rules

| Concept | Required package | Forbidden names |
|---|---|---|
| HTTP / REST | `<module>.controller` (payloads in `controller/dto`) | `api` |
| Use cases / application | `<module>.service` (`service/impl`, `service/mapper`, `service/scheduler`) | `application` |
| Persistence | `<module>.repository` | `infrastructure`, `persistence` |
| Domain | `<module>.domain` (`domain/entity`, `domain/model`, `domain/valueobject`) | - |

1. **`api` -> `controller`** (always; `api/dto` -> `controller/dto`).
2. **`application` -> `service`** (always; `application/impl` -> `service/impl`,
   `application/scheduler` -> `service/scheduler`, `application/dto` -> `service/dto`).
3. **`infrastructure` / `persistence` -> `repository`**, and the intermediate `persistence` /
   nested `repository` sub-packages are **removed** (flatten):
   `<module>.infrastructure.persistence.repository.X` -> `<module>.repository.X`.
4. Meaningful sub-packages under a layer are **kept**: `controller/dto`, `service/impl`,
   `service/scheduler`, `repository/seed`, `repository/event`, `repository/gateway`,
   `repository/entity`, `repository/migration`.
5. Never introduce a new `api`, `application`, `infrastructure` or `persistence` package.
   A new feature module starts as `<module>/{controller,controller/dto,service,service/impl,repository,domain,domain/entity,domain/valueobject}`.
6. A module that already owns the target package merges into it
   (e.g. `lostfound/application/*` merged into the existing `lostfound/service/*`).
7. One layer package per module - never leave two sources of the same layer
   (`consultation/repository` + a second repository package).

## Mapping table (as applied)

| Before | After |
|---|---|
| `checkin/api`, `reminder/api`, `weight/api`, `payment/api` | `<module>/controller` |
| `checkin/application`, `reminder/application`, `weight/application`, `petmedia/application`, `payment/application`, `lostfound/application` | `<module>/service` |
| `checkin|reminder|weight/infrastructure/persistence/repository` | `<module>/repository` |
| `consultation/infrastructure/persistence/repository` | `consultation/repository` (merged) |
| `consultation/infrastructure/persistence/entity` | `consultation/repository/entity` |
| `consultation/infrastructure/migration` | `consultation/repository/migration` |
| `payment/infrastructure/event` | `payment/repository/event` |
| `payment/infrastructure/gateway` | `payment/repository/gateway` |

## Known exceptions (do not rename without being asked)

- `usermanagement/web` (+ `web/dto`) and `lostfound/web` (+ `web/dto`) hold `*Controller` classes
  under the legacy `web` name.
- `usermanagement/port` + `usermanagement/port/impl` (hexagonal SMS port).
- `consultation/{mapper,security,listener}`, `lostfound/event` (module-level supporting packages).
- `careplan/repository/seed` keeps `seed` as a sub-package of `repository`.

## Procedure for a package move

```bash
# 1. move with git (keeps history)
git mv "$SRC/<module>/api" "$SRC/<module>/controller"

# 2. rewrite package + import declarations across the whole tree (anchored, word-boundary)
find src -name '*.java' -print0 | xargs -0 sed -i \
  's/social\.benji\.benji_backend_api\.<module>\.api\b/social.benji.benji_backend_api.<module>.controller/g'

# 3. every package must equal its directory
for f in $(find src/main/java -name '*.java'); do
  pkg=$(grep -m1 '^package ' "$f" | sed -e 's/^package //' -e 's/;$//')
  dir=$(dirname "$f" | sed -e 's|^src/main/java/||' -e 's|/|.|g')
  [ "$pkg" = "$dir" ] || echo "MISMATCH $f pkg=$pkg dir=$dir"
done

# 4. no leftovers
grep -rn -E 'benji_backend_api\.[a-z]+\.(api|application|infrastructure|persistence)' src

# 5. purge stale classes and compile
./mvnw -o clean compile
```

Checklist: no empty directories left behind (`find src/main/java -type d -empty`), no stale
`target/classes/**/{api,application,infrastructure,persistence}` directories, no docs/YAML/properties
referencing the old packages (this repo has none), and `@ComponentScan`/`@EnableJpaRepositories` are
package-agnostic here (the app boots from `social.benji.benji_backend_api`), so no config edits are
needed.
