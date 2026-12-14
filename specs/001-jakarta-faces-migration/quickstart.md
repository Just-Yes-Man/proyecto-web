# Migration Validation Quickstart

## Prerequisites

- JDK 17 and Maven installed.
- GlassFish 7 available locally with Jakarta EE 10 support.
- A disposable PostgreSQL database initialized from `script/creacion.sql` and
  `script/llenado.sql`, with connection settings matching the existing application.
- The original deployment available for side-by-side baseline comparisons.

Do not run the seed scripts against production or a database containing user data.

## Build and Deploy

From the repository root:

```sh
mvn -f proyectoUII/pom.xml clean verify
```

Expected result: build succeeds with Java release 17 and creates
`proyectoUII/target/proyectoUII.war`.

Deploy to a running GlassFish 7 instance:

```sh
asadmin deploy --force=true proyectoUII/target/proyectoUII.war
```

Expected application root: `http://localhost:8080/proyectoUII/`.
Check the GlassFish deployment output/log for descriptor, CDI, Faces, or class-loading
errors before running the browser checks.

## Descriptor and Namespace Checks

- Confirm `WEB-INF/web.xml`, `WEB-INF/faces-config.xml`, `WEB-INF/beans.xml`, and
  `WEB-INF/glassfish-web.xml` are packaged in the WAR.
- Confirm Jakarta EE namespaces and APIs are used in Java sources, XML descriptors
  and Facelets; confirm no Java EE `javax.faces` or `javax.servlet` references remain.
- Confirm the WAR does not bundle Jakarta EE APIs supplied by GlassFish.
- Confirm the GlassFish context root is `/proyectoUII` and existing Faces navigation
  still resolves.

## Baseline Flow Matrix

Run every check against the original and migrated app using equivalent test data.

| Check | Expected result |
|---|---|
| Valid administrator login | Same authenticated role, navigation and visible result |
| Valid customer login and invalid credentials | Same success/failure outcome and messages |
| Logout | Session no longer authorizes protected operations |
| Public catalog with no session | Same records, details and deleted-item visibility |
| Customer registration, accepted and rejected inputs | Same persisted result or rejection and messages |
| Administrator article creation | Same saved values and catalog visibility |
| Administrator article modification | Same post-save displayed and persisted values |
| Administrator logical deletion | Same state change; no physical row deletion; same public visibility |
| Custom account-name, password and date validation | Same accepted/rejected inputs and visible validation result |
| Unauthorized article operations | Same page-level result as the original; no new filter mapping is enabled |

## JDBC Checks

- Exercise reads and writes with values containing quotes and non-ASCII text where
  the existing field rules allow them; verify values are bound, not concatenated.
- Verify customer creation preserves its existing multi-row transaction behavior.
- Verify query results and affected-row counts match the original operations.
- Confirm statements/result sets close on success and exception paths and no finalizer
  is used for connection cleanup.

Record the baseline comparison with the migration phase and update the repository
`CHANGELOG.md` for each relevant change. A phase is not complete if any flow differs.
