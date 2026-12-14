# Research and Decisions

## Maven WAR Layout

**Decision**: Put `pom.xml` in `proyectoUII/` and keep the existing `src/java` and
`web` directories by configuring Maven's Java source directory and WAR source
directory explicitly. Set `maven.compiler.release` to `17`, use `war` packaging,
pin `maven-compiler-plugin` to `3.13.0` and `maven-war-plugin` to `3.4.0`.

**Rationale**: The repository is currently an Ant/NetBeans web project, not a Maven
project. A direct Maven conversion avoids moving every Java and web resource while
still producing a standard WAR. Maven output is `target/`; the existing Ant outputs
remain `build/` and `dist/` until removed.

**Alternatives considered**: Move everything to `src/main/java` and
`src/main/webapp`. This is conventional but creates broad mechanical churn unrelated
to the migration's behavior and increases the number of paths to verify.

## Runtime Dependencies

**Decision**: Use `jakarta.platform:jakarta.jakartaee-web-api:10.0.0` with scope
`provided`, plus a pinned PostgreSQL JDBC driver from the 42.7 series. Pin
`org.postgresql:postgresql:42.7.15` for this plan.

**Rationale**: GlassFish 7 supplies Jakarta EE APIs at runtime, so the web API must
not be packaged inside the WAR. Maven Central metadata reports 42.7.15 as the latest
42.7.x release on 2026-12-06; an exact version is reproducible and satisfies the
requested version family.

**Alternatives considered**: A floating Maven version range such as `42.7.x` is not
valid version pinning for a reproducible build. Packaging Jakarta EE APIs in the WAR
would duplicate server-provided classes.

**Source**: [PostgreSQL JDBC Maven metadata](https://repo.maven.apache.org/maven2/org/postgresql/postgresql/maven-metadata.xml)

## OpenRewrite Jakarta Migration

**Decision**: Configure `org.openrewrite.maven:rewrite-maven-plugin:6.46.1` with
`org.openrewrite.recipe:rewrite-migrate-java:3.42.1` and execute
`org.openrewrite.java.migrate.jakarta.JakartaEE10` as a deliberate migration step.
Review the generated diff before accepting it. Treat descriptors and Facelets as
separate, explicit transformations with parity review.

**Rationale**: OpenRewrite's `JakartaEE10` composite includes the Javax-to-Jakarta
migration and Jakarta EE 10 API/plugin updates. It is the closest target-level
recipe for the requested runtime; a broad namespace replacement alone would not
address platform version updates. Keep OpenRewrite execution opt-in and pinned so it
cannot silently rewrite files during every normal build.

**Alternatives considered**: Text replacement across the repository risks changing
Java SE packages such as `javax.sql` and does not preserve Facelets semantics.
Updating Java imports alone misses XML namespaces, EL expressions, component
attributes and JSTL rendering behavior.

**Source**: [OpenRewrite Jakarta migration recipes](https://github.com/openrewrite/rewrite-migrate-java),
including `org.openrewrite.java.migrate.jakarta.JavaxMigrationToJakarta` and
`org.openrewrite.java.migrate.jakarta.JakartaEE10`.

## CDI Session State

**Decision**: Annotate the existing beans with CDI `@Named` and the requested CDI
scopes, preserving explicit EL names: `oLogin`, `oConsArticulos`, `oIdentificado`
and `oEdicion`. Inject `Identificado` into `LoginJB` and `FiltroAcceso`; remove
manual `new Identificado()` and session attribute reads/writes. Keep logout's session
invalidation behavior.

**Rationale**: A normal-scoped `@SessionScoped` CDI bean provides one session
identity state shared with request-scoped login actions and CDI-managed components.
The existing Facelets refer to the current names, so retaining them avoids view
binding changes.

**Deployment observation**: `FiltroAcceso` is not declared or mapped in the current
`web/WEB-INF/web.xml`, and it has no `@WebFilter`. The migration therefore updates
its source to use CDI injection but does not register/activate it. Activating a filter
would change current request behavior and needs an explicit baseline-backed decision.
Because the container does not create the currently unmapped filter, its injected
field is not an active runtime access-control mechanism in this release.

## Jakarta Descriptors and GlassFish

**Decision**: Update `web.xml` to the Jakarta EE 10 web-app schema and
`jakarta.faces.*` parameters/servlet class; add Faces 4.0 `faces-config.xml` and CDI
4.0 `beans.xml`; replace `META-INF/context.xml` with `WEB-INF/glassfish-web.xml`
whose context root remains `/proyectoUII`.

**Rationale**: These descriptors make Faces and CDI discovery explicit for the
GlassFish 7 deployment target and preserve the current application context path.
Keep the existing Faces servlet mapping and welcome path unless parity checks prove
that the current URL contract requires a different value.

## Facelets Conversion

**Decision**: Convert JSF namespaces to `jakarta.faces.*` and JSTL tags to
`jakarta.tags.core`; convert bean expressions from `${...}` to `#{...}`. Change
`class` to `styleClass` only on JSF components, keeping normal HTML `class`
attributes unchanged. Replace conditional JSTL tags (`c:if`, `c:choose`, `c:when`,
`c:otherwise`) with JSF components whose `rendered` conditions preserve branch
exclusivity. Replace HTML named entities with XML-safe numeric character references
or UTF-8 characters.

**Rationale**: Facelets are XML views, and these transformations affect rendering
and lifecycle semantics. They require a semantic pass after OpenRewrite, not blind
search-and-replace.

## JDBC Resource and Query Handling

**Decision**: Remove `Class.forName(...).newInstance()` and `finalize()`. Use
try-with-resources for statements and result sets, and close the connection
explicitly at the operation boundary. Change query APIs to accept SQL plus bound
values; update all callers in `Articulo`, `Usuario` and `Cliente` to use
`PreparedStatement` in the same foundational phase. Do not retain raw-SQL
compatibility methods for later story phases. Preserve transaction boundaries,
result mapping and affected-row counts.

**Rationale**: JDBC 4 drivers are service-loaded; finalizers are nondeterministic and
cannot replace deterministic resource ownership. Parameter binding is required by
the project constitution and avoids concatenating form values into SQL.

**Alternatives considered**: Keeping raw SQL string APIs would preserve an injection
risk and make it impossible to enforce the repository's parameterization rule.
Introducing an ORM would increase scope and could change query and data semantics.

## Repository Hygiene and Change Log

**Decision**: Add a repository-root `.gitignore` for
`/proyectoUII/build/`, `/proyectoUII/dist/`, `/proyectoUII/target/` and
`/proyectoUII/nbproject/private/`. Add/update root `CHANGELOG.md` for each relevant
migration phase.

**Rationale**: The three requested paths are generated or machine-local NetBeans
state. Maven also generates `target/`, which must not become a tracked build output.
The changelog is required by the project constitution.
