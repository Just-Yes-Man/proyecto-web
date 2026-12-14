# Tasks: Migración de JSF a Jakarta Faces

**Input**: Design documents from `specs/001-jakarta-faces-migration/`

**Prerequisites**: `plan.md`, `spec.md`, `research.md`, `data-model.md`, `contracts/ui-flows.md`, `quickstart.md`

**Tests**: No automated test framework is currently specified. Each story includes a runnable baseline comparison from `quickstart.md`; preserve and record equivalent inputs and results in `contracts/ui-flows.md`.

**Organization**: Tasks are grouped by the five P1 user stories. Shared platform migration is completed before story work.

## Phase 1: Setup

**Purpose**: Capture the original baseline and establish the Maven build and repository hygiene.

- [ ] T001 Record original screens, test data, expected outcomes and visible messages for all flows in `specs/001-jakarta-faces-migration/contracts/ui-flows.md`.
- [X] T002 [P] Create `proyectoUII/pom.xml` with `war` packaging, `src/java` sources, `web` WAR resources, Java `release` 17, `jakarta.platform:jakarta.jakartaee-web-api:10.0.0` as `provided`, PostgreSQL `org.postgresql:postgresql:42.7.15`, `maven-compiler-plugin:3.13.0` and `maven-war-plugin:3.4.0`.
- [ ] T003 Add root `.gitignore` entries for `/proyectoUII/build/`, `/proyectoUII/dist/`, `/proyectoUII/target/` and `/proyectoUII/nbproject/private/`; create root `CHANGELOG.md` and record T001's baseline capture plus T002's Maven/build setup before committing the small setup phase.

---

## Phase 2: Foundational

**Purpose**: Complete cross-cutting Jakarta, CDI, deployment and JDBC prerequisites before story validation.

- [X] T004 Add pinned `org.openrewrite.maven:rewrite-maven-plugin:6.46.1` and `org.openrewrite.recipe:rewrite-migrate-java:3.42.1` to `proyectoUII/pom.xml`; configure an explicit Jakarta EE 10 recipe run, apply it to all `proyectoUII/src/java/**/*.java`, review the diff, and preserve the canonical fields in [data-model.md](data-model.md): `Venta.articuloclave`, `Venta.fecha`, `Venta.apartado`, `Venta.claveVenta`, `Direccion.calle`, `Direccion.numExt`, `Direccion.numInt`, `Direccion.colonia`, `Direccion.ciudad`, `Direccion.estado`, `Direccion.codigopostal` and `Direccion.ventaarticuloclave`.
- [X] T005 Update `proyectoUII/web/WEB-INF/web.xml` to Jakarta EE 10 and create Jakarta Faces 4.0 `proyectoUII/web/WEB-INF/faces-config.xml`, CDI 4.0 `proyectoUII/web/WEB-INF/beans.xml`, and `proyectoUII/web/WEB-INF/glassfish-web.xml`; preserve `/proyectoUII` and the existing Faces mapping, then remove `proyectoUII/web/META-INF/context.xml`.
- [X] T006 [P] Migrate every packaged view and template under `proyectoUII/web/**/*.xhtml` to Jakarta namespaces and `jakarta.tags.core`; convert JSF EL `${...}` to `#{...}`, JSF component `class` to `styleClass`, named entities to XML-safe text, and JSTL condition branches to equivalent JSF `rendered` conditions without changing plain HTML classes or rendered outcomes.
- [X] T007 [P] Replace `@ManagedBean` with CDI `@Named` in `proyectoUII/src/java/modelo/jbs/LoginJB.java`, `proyectoUII/src/java/modelo/jbs/ConsultaArticulos.java`, `proyectoUII/src/java/modelo/jbs/Identificado.java` and `proyectoUII/src/java/modelo/jbs/EdicionArticulo.java`; preserve EL names `oLogin`, `oConsArticulos`, `oIdentificado`, `oEdicion` and requested scopes. Inject `Identificado` into `LoginJB` and `proyectoUII/src/java/modelo/filtro/FiltroAcceso.java`, removing manual session attribute writes/reads while leaving the unmapped filter inactive.
- [X] T008 Refactor `proyectoUII/src/java/modelo/AccesoDatos.java` and migrate every SQL caller in `proyectoUII/src/java/modelo/Articulo.java`, `proyectoUII/src/java/modelo/Usuario.java` and `proyectoUII/src/java/modelo/Cliente.java` in this phase; remove `Class.newInstance()`, `finalize()` and raw-SQL compatibility methods, use try-with-resources and parameterized `PreparedStatement` operations, and preserve transactions, result mapping and affected-row counts. Use [data-model.md](data-model.md) as the canonical source for `Articulo.clave`, `Articulo.nombre`, `Articulo.marca`, `Articulo.fechasalida`, `Articulo.tipo`, `Articulo.precio`, `Articulo.existencia`, `Articulo.requisitosHW`, `Articulo.requisitosSW`, `Articulo.descripcion`, `Articulo.imagen`, `Articulo.bajaLogica`, `Usuario.clave`, `Usuario.psswd`, `Usuario.tipo`, `Cliente.clave`, `Cliente.nombreUsuario`, `Cliente.apellidoP`, `Cliente.apellidoM`, `Cliente.telefonoF`, `Cliente.telefonoC` and `Cliente.correoE`.
- [ ] T009 Run `mvn -f proyectoUII/pom.xml clean verify`, deploy the WAR to GlassFish 7, and execute the complete original-flow matrix in `specs/001-jakarta-faces-migration/quickstart.md`; compare all five required flows/screens with the baseline, record the results and T004-T008 changes in root `CHANGELOG.md`, then commit the small foundational phase.

**Checkpoint**: Maven WAR layout, Jakarta descriptors, Facelets, CDI declarations and all parameterized JDBC callers build, deploy and pass the full baseline matrix before story work begins.

---

## Phase 3: User Story 1 - Acceso administrativo (Priority: P1)

**Goal**: Preserve login/logout results and share the authenticated identity through CDI injection.

**Independent Test**: Run valid administrator, valid customer, invalid credentials and logout cases against the original and migrated app; compare destination, message, role and authorization after logout using `quickstart.md`.

- [ ] T010 [P] [US1] Compare valid administrator and customer login outcomes, role selection and destination with the original using `specs/001-jakarta-faces-migration/quickstart.md`; record the independent login result in `specs/001-jakarta-faces-migration/contracts/ui-flows.md`.
- [ ] T011 [P] [US1] Compare invalid credentials, logout and post-logout authorization with the original; verify `proyectoUII/src/java/modelo/filtro/FiltroAcceso.java` remains unmapped and is not treated as an active runtime access-control layer.
- [X] T012 [US1] Verify `LoginJB.login()` retains the original client/admin lookup order, identity outcome and failure navigation in `proyectoUII/src/java/modelo/jbs/LoginJB.java` using the parameterized lookups completed in T008.
- [ ] T013 [US1] Execute the complete original-flow matrix after T010-T012; record results in `specs/001-jakarta-faces-migration/contracts/ui-flows.md` and `CHANGELOG.md`, then commit this small phase.

**Checkpoint**: Login and logout match the original, with no manual session identity attributes remaining in `LoginJB` or `FiltroAcceso`.

---

## Phase 4: User Story 2 - Consulta pública del catálogo (Priority: P1)

**Goal**: Keep catalog consultation public and preserve article selection, details and visibility.

**Independent Test**: Open the catalog without a session and compare the same seeded active and logically deleted articles with the original deployment.

- [X] T014 [P] [US2] Preserve the public request-scoped `oConsArticulos.lista` binding between `proyectoUII/src/java/modelo/jbs/ConsultaArticulos.java` and `proyectoUII/web/consultarCatalogo.xhtml` after Jakarta conversion; keep catalog access public.
- [X] T015 [P] [US2] Preserve active-only filtering and field-to-view mapping in `proyectoUII/src/java/modelo/Articulo.java` and `proyectoUII/web/consultarCatalogo.xhtml` using the parameterized query from T008 and canonical fields in [data-model.md](data-model.md): `Articulo.clave`, `Articulo.nombre`, `Articulo.marca`, `Articulo.fechasalida`, `Articulo.tipo`, `Articulo.precio`, `Articulo.existencia`, `Articulo.requisitosHW`, `Articulo.requisitosSW`, `Articulo.descripcion`, `Articulo.imagen` and `Articulo.bajaLogica`.
- [ ] T016 [US2] Compare anonymous catalog access, article details and logical-deletion visibility, then execute the complete original-flow matrix from `specs/001-jakarta-faces-migration/quickstart.md`; record all results in `specs/001-jakarta-faces-migration/contracts/ui-flows.md` and `CHANGELOG.md`, then commit this small phase.

**Checkpoint**: An unauthenticated visitor sees the same catalog content and availability as in the original.

---

## Phase 5: User Story 3 - Alta y registro (Priority: P1)

**Goal**: Preserve customer registration and administrator article creation, including validation and persisted results.

**Independent Test**: Submit accepted and rejected customer registration inputs and create an article as an administrator; compare messages, result pages and database state to the original.

- [X] T017 [P] [US3] Preserve customer registration's atomic relationship between `Cliente` and `Usuario` in `proyectoUII/src/java/modelo/Cliente.java` and `proyectoUII/src/java/modelo/Usuario.java`; use [data-model.md](data-model.md) for `Cliente.clave`, `Cliente.nombreUsuario`, `Cliente.apellidoP`, `Cliente.apellidoM`, `Cliente.telefonoF`, `Cliente.telefonoC`, `Cliente.correoE`, `Usuario.clave`, `Usuario.psswd` and `Usuario.tipo`.
- [X] T018 [P] [US3] Preserve article-creation defaults and saved field values in `proyectoUII/src/java/modelo/Articulo.java`, including active `Articulo.bajaLogica` and the default image key, using [data-model.md](data-model.md) for `Articulo.clave`, `Articulo.nombre`, `Articulo.marca`, `Articulo.fechasalida`, `Articulo.tipo`, `Articulo.precio`, `Articulo.existencia`, `Articulo.requisitosHW`, `Articulo.requisitosSW`, `Articulo.descripcion`, `Articulo.imagen` and `Articulo.bajaLogica`.
- [ ] T019 [US3] Compare registration and article creation for accepted/rejected data and persisted values, then execute the complete original-flow matrix from `specs/001-jakarta-faces-migration/quickstart.md`; record results in `specs/001-jakarta-faces-migration/contracts/ui-flows.md` and `CHANGELOG.md`, then commit this small phase.

**Checkpoint**: Both registration and article creation preserve the original validations and successful outcomes.

---

## Phase 6: User Story 4 - Modificación y baja lógica (Priority: P1)

**Goal**: Preserve administrator-only article modification and logical deletion without physical row removal.

**Independent Test**: Modify one seeded active article and logically delete another as an administrator; compare persisted fields, permissions and public catalog visibility with the original.

- [X] T020 [US4] Preserve article lookup/edit operation state in `proyectoUII/src/java/modelo/jbs/EdicionArticulo.java` and `proyectoUII/src/java/modelo/Articulo.java`; modification must retain the canonical fields in [data-model.md](data-model.md), and deletion must set `Articulo.bajaLogica` to the logical-deletion state without physically removing the row.
- [ ] T021 [US4] Compare modification, administrator-only access, logical deletion and catalog visibility, then execute the complete original-flow matrix from `specs/001-jakarta-faces-migration/quickstart.md`; verify the row remains, record results in `specs/001-jakarta-faces-migration/contracts/ui-flows.md` and `CHANGELOG.md`, then commit this small phase.

**Checkpoint**: The administrator receives the same modification/deletion results and unauthorized users cannot complete these operations.

---

## Phase 7: User Story 5 - Validadores propios (Priority: P1)

**Goal**: Retain the original validators' accepted values, rejected values and visible messages.

**Independent Test**: Run boundary and invalid-input cases for each custom validator in both deployments and compare decisions and messages.

- [X] T022 [P] [US5] Migrate `proyectoUII/src/java/modelo/validadores/ValidarFechaSalida.java` to Jakarta Faces APIs while preserving its existing validator id, input conversion interaction and messages.
- [X] T023 [P] [US5] Migrate `proyectoUII/src/java/modelo/validadores/ValidarUsuarioNombre.java` to Jakarta Faces APIs while preserving the original 3-20 ASCII alphanumeric rule and messages.
- [X] T024 [P] [US5] Migrate `proyectoUII/src/java/modelo/validadores/ValidarUsuarioPsswd.java` to Jakarta Faces APIs while preserving the original 6-12 ASCII alphanumeric rule and messages.
- [ ] T025 [US5] Compare date, account-name and password validator boundaries and visible errors, then execute the complete original-flow matrix from `specs/001-jakarta-faces-migration/quickstart.md`; record results in `specs/001-jakarta-faces-migration/contracts/ui-flows.md` and `CHANGELOG.md`, then commit this small phase.

**Checkpoint**: Every tested validator input produces the same acceptance decision and visible result as the baseline.

---

## Phase 8: Polish & Cross-Cutting Concerns

**Purpose**: Remove migration scaffolding, verify the complete package and satisfy release gates.

- [X] T026 Scan `proyectoUII/src/java/**/*.java`, `proyectoUII/web/**/*.xhtml` and `proyectoUII/web/WEB-INF/*.xml` for variable SQL concatenation, stale Java EE namespaces, `@ManagedBean`, `Class.newInstance()` and `finalize()`; confirm no temporary SQL API remains in `proyectoUII/src/java/modelo/AccesoDatos.java`.
- [ ] T027 Run `mvn -f proyectoUII/pom.xml clean verify`, deploy `proyectoUII/target/proyectoUII.war` to GlassFish 7, execute every scenario in `specs/001-jakarta-faces-migration/quickstart.md`, update root `CHANGELOG.md` with final parity and deployment results, then commit the completed migration as a small change.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: T001 baseline capture and T002 Maven setup can start immediately; T003 records the setup changelog after T002.
- **Foundational (Phase 2)**: Depends on Maven setup; OpenRewrite runs before manual CDI, descriptor, Facelets and JDBC work; T009 verifies schema preservation and a successful Java 17 build before story work.
- **User Stories (Phases 3-7)**: Depend on the foundational migration and a successful Java 17 compile.
- **Polish (Phase 8)**: Depends on all five user stories and their recorded parity results.

### User Story Dependencies

- **US1 (P1)**: Starts after Phase 2; login/logout and credential queries are independently testable.
- **US2 (P1)**: Starts after Phase 2; catalog behavior is independently testable and can run in parallel with US1.
- **US3 (P1)**: Starts after US2 because article creation and catalog behavior share `Articulo.java`; registration model behavior is migrated in the foundation.
- **US4 (P1)**: Starts after US3 because article creation and modification/deletion share `Articulo.java` and the edit view.
- **US5 (P1)**: Starts after Phase 2; validator migration and boundary comparison can run in parallel with US1-US4.

### Parallel Opportunities

- In Phase 1, T001 and T002 touch separate artifacts and can run in parallel; T003 follows T002 to record the build setup.
- After T004 completes, T005-T008 are separable by file ownership; T009 is the build, deployment, full-parity, changelog and commit gate after those tasks.
- US1: T010 and T011 are separate login/logout comparisons; T012 verifies role/failure mapping after the foundational `AccesoDatos` migration, and T013 follows all three.
- US2: T014 and T015 are parallelizable; T016 follows both.
- US3: T017 and T018 are parallelizable after US1/US2; T019 follows both.
- US5: T022-T024 touch separate validator classes and can run in parallel; T025 follows all three.

## Parallel Example: User Story 1

```text
T010: Compare successful administrator/customer login
T011: Compare invalid credentials and logout
T012: Verify role and failure navigation mapping
T013: Run the complete baseline matrix and commit US1
```

## Implementation Strategy

### MVP First

1. Complete Phase 1 and Phase 2 so the application builds and deploys on the target stack.
2. Complete US1 and independently validate administrator/customer login and logout.
3. Continue with the catalog, registration/article creation, modification/logical deletion and custom validators.
4. Do not mark the migration complete until Phase 8 passes and the complete original-flow matrix is recorded.

### Incremental Delivery

- Commit each coherent phase in small changes and update root `CHANGELOG.md` for every relevant change.
- Keep the original application available as a comparison target until every flow is verified.
- Preserve the existing schema and do not activate `FiltroAcceso` as a new filter mapping during this migration.
- Run the complete `quickstart.md` flow matrix at every phase/story checkpoint; stop and resolve any parity difference before proceeding.

## Validation Execution Record (2026-12-14)

### Verified in This Environment

- PostgreSQL accepted the supplied local connection. The `tiendasw` database did not exist and was created. LATIN1 was rejected because the cluster locale requires UTF8, so the database was created as UTF8; `creacion.sql` and `llenado.sql` then completed successfully.
- The customer seed now uses the same `opp026` key in `usuario` and `cliente`; the foreign-key join and customer login were verified.
- `mvn -f proyectoUII/pom.xml clean verify` passed with Java release 17. The WAR contains `postgresql-42.7.15.jar` under `WEB-INF/lib` with runtime scope.
- GlassFish 8 accepted the deployment. Its HTTP listener is port 4949; index and catalog return 200 there. Port 8080 is serving Jenkins and returns 404 for the requested application path.
- Browser checks verified administrator and customer login, public catalog visibility of `SW00001` through `SW00004`, article creation, modification, and logical deletion. The temporary `TST0001`-`TST0003` rows remain in the validation database with `bajaLogica = 1`; the four seed articles remain active.
- A date mismatch found during article creation was corrected by using calendar-year patterns, UTC Faces conversion, and JDBC `LocalDate`; `TST0003` was entered and stored as `2020-01-15`.
- The add form's empty-image getter exception and relative image URLs were corrected. The current index/catalog browser load has no failed requests; all 20 web XML/XHTML files parse, the legacy API/SQL scan is clean, and no new matching severe errors were found after the last deployment.

### Not Verified

- No original deployment was available for side-by-side baseline comparison. Therefore T001, T009, T010, T011, T013, T016, T019, T021, T025 and T027 remain incomplete; implementation checks alone do not prove parity.
- Customer registration, invalid-credential navigation, logout/post-logout behavior, validator boundary/messages, and unauthorized article operations were not exercised in the browser.
- The specified GlassFish 7 runtime was not available; deployment was tested on GlassFish 8. The requested port 8080 check cannot pass while Jenkins owns that listener.
- No commit was made, as requested.
