# Implementation Plan: Migración de JSF a Jakarta Faces

**Branch**: `001-jakarta-faces-migration` | **Date**: 2026-12-06 | **Spec**: [spec.md](spec.md)

**Input**: Maven WAR, Java 17, Jakarta EE 10 dependencies, OpenRewrite migration,
CDI session state, Jakarta descriptors and Facelets, JDBC cleanup and repository ignores.

## Summary

Convert the existing NetBeans/Ant JSF 2.0 application into a reproducible Maven WAR
targeting Java 17, Jakarta EE 10, Jakarta Faces 4.0 and GlassFish 7. Use OpenRewrite's
Jakarta EE 10 migration recipe for Java APIs, then explicitly migrate descriptors and
Facelets. Replace manual session attributes with CDI injection while preserving bean
names and scopes. Modernize all data access callers around parameterized SQL and
try-with-resources. Validate each phase against the original screens and outcomes.

## Technical Context

**Language/Version**: Java 17; Maven compiler `release` set to 17

**Primary Dependencies**: `jakarta.platform:jakarta.jakartaee-web-api:10.0.0`
(`provided`); `org.postgresql:postgresql:42.7.15`; `maven-compiler-plugin:3.13.0`,
`maven-war-plugin:3.4.0`, `rewrite-maven-plugin:6.46.1` and
`org.openrewrite.recipe:rewrite-migrate-java:3.42.1`

**Storage**: Existing PostgreSQL `tiendasw` database and schema; no schema redesign

**Testing**: `mvn -f proyectoUII/pom.xml clean verify`; deploy to GlassFish 7 and
compare all specified flows against the original using the same test data

**Target Platform**: GlassFish 7, Jakarta EE 10, Jakarta Faces 4.0

**Project Type**: Existing server-rendered JSF web application, packaged as one WAR

**Performance Goals**: No new performance target; preserve baseline response behavior

**Constraints**: Preserve observable behavior; Java EE APIs use `jakarta.*`; CDI
scopes and bean names remain compatible with Facelets; use `PreparedStatement` for
variable SQL values; keep the existing schema and context root `/proyectoUII`.

**Scale/Scope**: One web application, four managed beans, three custom validators,
the existing Facelets pages/templates and PostgreSQL entities; no new user flows

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Before design | After design |
|---|---|---|
| Java 17, Maven WAR, Jakarta EE 10 / Faces 4.0 / GlassFish 7 | PASS: explicit target | PASS: pinned in Maven and deployment design |
| CDI instead of `@ManagedBean`; no incidental behavior changes | PASS: named scopes and injected session state are specified | PASS: preserve EL names, flow contracts and existing filter registration |
| Parameterized SQL | PASS: included in migration scope | PASS: all `AccesoDatos` callers are included; transaction semantics retained |
| Original-flow parity each phase | PASS: baseline comparison required | PASS: quickstart contains the flow matrix |
| Small commits and changelog per relevant change | PASS: implementation gate | PASS: add/update `CHANGELOG.md` in each relevant phase |

No constitution violations are proposed.

## Project Structure

### Documentation (this feature)

```text
specs/001-jakarta-faces-migration/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/ui-flows.md
└── tasks.md             # Created by /speckit-tasks
```

### Source Code (repository root)
```text
CHANGELOG.md
.gitignore
proyectoUII/
├── pom.xml
├── src/java/                         # Preserve current Java source layout
│   ├── modelo/
│   └── modelo/jbs/                   # CDI beans
├── src/test/java/                    # Focused tests added for migration
├── web/                              # Preserve current WAR content layout
│   ├── WEB-INF/web.xml
│   ├── WEB-INF/faces-config.xml
│   ├── WEB-INF/beans.xml
│   ├── WEB-INF/glassfish-web.xml
│   ├── WEB-INF/facelets/templates/
│   └── *.xhtml
└── target/                           # Maven build output; ignored by Git

script/                               # Existing SQL setup remains unchanged

specs/001-jakarta-faces-migration/
├── plan.md
├── research.md
├── data-model.md
├── contracts/ui-flows.md
└── quickstart.md
```

**Structure Decision**: Keep the current Ant-era `src/java` and `web` directories
and configure Maven's source and WAR source directories accordingly. This avoids a
large file move during a behavior-preserving migration. Put `pom.xml` in
`proyectoUII/`; put the root `.gitignore` and `CHANGELOG.md` at repository root.

## Implementation Sequence

1. Capture the original UI and data outcomes for every scenario in
  [contracts/ui-flows.md](contracts/ui-flows.md); make no application changes yet.
2. Add Maven WAR build with the pinned plugins/dependencies, root `.gitignore` and
  initial `CHANGELOG.md` entry; configure Java 17 and the existing source/resource
  paths.
3. Run the Jakarta EE 10 OpenRewrite recipe on all Java sources and inspect its
  diff; update `web.xml`, Faces/CDI descriptors and the GlassFish deployment
  descriptor.
4. Convert all packaged Facelets and CDI beans, preserving EL names, scopes,
   navigation, CSS classes and rendered outcomes; inject session identity into
   `LoginJB` and `FiltroAcceso` without activating the currently unmapped filter.
5. In the same foundational phase, refactor `AccesoDatos` and migrate every SQL
  caller in `Articulo`, `Usuario` and `Cliente` to `PreparedStatement`; do not
  leave a raw-SQL compatibility path for later stories. Preserve transaction
  boundaries, result mapping and row counts.
6. Build and deploy the WAR, then run the complete original-flow matrix at the
  foundational gate and after every user-story phase. Record each phase in the
  changelog and commit it as a small, reviewable increment.

The current `web/WEB-INF/web.xml` has no `FiltroAcceso` declaration or mapping.
The source migration adds the requested CDI injection but does not activate a new
filter mapping; therefore, injection in this unused filter is not a runtime access
control mechanism in this release. Registering it would change original behavior and
requires a separate baseline-backed decision.

## Complexity Tracking

No constitution violations; no additional application modules or service layers are
introduced.
