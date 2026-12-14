# Changelog

## Unreleased

- Captured source-derived migration baseline in `specs/001-jakarta-faces-migration/contracts/ui-flows.md`; live screen, message, and database comparisons remain pending because the original deployment and GlassFish 7 are not available in this environment.
- Added the Maven WAR build for the existing `proyectoUII/src/java` and `proyectoUII/web` layout, targeting Java 17 with pinned Jakarta EE, PostgreSQL, compiler, WAR, and OpenRewrite dependencies. `mvn -f proyectoUII/pom.xml validate` passes.
- Added root ignores for generated Ant/Maven output and NetBeans private state.
- Applied OpenRewrite's pinned Jakarta EE 10 recipe, migrated the four managed beans to CDI with their existing names/scopes, converted all packaged Facelets and Jakarta descriptors, and set the GlassFish context root to `/proyectoUII`.
- Replaced raw JDBC statements with parameterized `PreparedStatement` calls and deterministic resource closure. Customer registration now executes its user/customer inserts in one transaction using the schema's `tipo = 1` and seven customer columns; the original SQL text has inconsistent value expressions/counts, so this intended behavior still requires live parity confirmation.
- `mvn -f proyectoUII/pom.xml clean verify` passes with Java release 17 and produces `proyectoUII/target/proyectoUII.war`; all 20 packaged XML/XHTML files parse, the four descriptors are present, and Jakarta APIs are not bundled. No automated test sources exist. Deployment and original-flow parity remain pending because neither GlassFish 7 nor the original deployment is available here.