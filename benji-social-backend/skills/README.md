# Skills index

Durable, invocable rules for this repository (`social.benji.benji_backend_api`, Spring Boot 4 / Java 25 / JPA + Liquibase + Envers / MapStruct).

Each skill is `skills/<name>/SKILL.md` with YAML frontmatter (`name`, `description`).

| Skill | Use it when |
|---|---|
| `project-conventions` | You need the ground truth: module list, layer names, DTO/Lombok/Jackson style, errors, security principal, build commands, Liquibase rules |
| `package-layout` | Adding/moving a module or package, or saw `api` / `application` / `infrastructure` / `persistence` packages |
| `dto-schema` | Creating a DTO, auditing an existing DTO, adding `@Schema` |
| `mapstruct-mappers` | Creating or completing a MapStruct mapper |
| `no-manual-mapping` | Replacing hand-written model<->DTO conversion code |
| `column-annotations` | Adding explicit `@Column(name = ...)` to model fields |
| `model-auditing` | Making every model auditable (`@EnableJpaAuditing`, `AuditorAware`, base class, Envers) |
| `request-validation` | Adding Bean Validation to POST / PUT / DELETE endpoints |
| `ownership-checks` | Enforcing owner-vs-token checks on PUT / DELETE |
| `model-dto-mapper-hardening` | The full ordered refactor workflow (orchestrates every skill above) |

## How to use

- Need one rule: load that skill. Need the whole refactor: load `model-dto-mapper-hardening`, which
  tells you the order and pulls in the rule skills at the right step.
- Always start from `project-conventions` - it holds the facts about this repo so rules are applied
  in the existing style instead of an invented one.
- **Rules must never live only in a chat message.** When a new rule appears (in a prompt, a review,
  a decision), write it as a skill here: `skills/<kebab-case-name>/SKILL.md` with `name` matching the
  directory and a `description` that says exactly when to load it, plus a row in this table.
