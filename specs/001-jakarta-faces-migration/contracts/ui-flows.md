# UI Flow Contract

This contract records the user-visible interface that the migration must preserve.
The canonical acceptance source is the corresponding screen and outcome in the
original application; no REST or third-party API contract is introduced.

## Source-Derived Baseline Capture

The following facts are captured from the original Java, Facelets, and
`script/llenado.sql`. They are a reproducible source baseline, not a claim that the
original application has been launched or visually observed. Screenshots, exact
browser messages/navigation results, and original-versus-migrated database checks
must be recorded during the live comparison when both deployments are available.

| Flow | Source-derived test data / expected behavior | Live baseline |
|---|---|---|
| Administrator login | Seeded administrator is `admin` / `123456`; `LoginJB` queries `Cliente` first, then `Usuario`, and successful login navigates to `index`. Invalid credentials navigate to `failure`; exceptions navigate to `error`. | Pending browser run and message capture |
| Customer login | Seed SQL inserts user key `opp026` and customer key `opp`; because authentication uses `cliente NATURAL JOIN usuario`, these seed rows do not form a matching customer account. Prepare matching keys in a disposable database before comparing a successful customer login. | Seed inconsistency confirmed from SQL; successful customer case pending |
| Logout | Logout invalidates the current HTTP session, then navigates to `index`. | Pending browser run and post-logout authorization check |
| Public catalog | Seeded active article keys are `SW00001`, `SW00002`, `SW00003`, and `SW00004`; catalog lookup filters `bajaLogica = 0`. The seeded rows all set `bajaLogica` to `0`. | Pending rendered catalog capture and database comparison |
| Customer registration | Registration inserts corresponding `usuario` and `cliente` rows; the original custom name rule is 3-20 ASCII letters/digits and password rule is 6-12 ASCII letters/digits. Use a disposable database; exact form values/messages still need live capture. | Pending accepted/rejected browser cases and persisted-row check |
| Article creation | A blank image key defaults to the article key; insertion stores `bajaLogica = 0`. Exact success/failure view and messages need live capture. | Pending administrator browser case and persisted-row check |
| Article modification | Save updates the article fields and reports `consultarCatalogo` when at least one row is affected; zero affected rows navigates to `failure`. Preserve date handling and compare stored values live. | Pending administrator browser case and persisted-row check |
| Logical deletion | Delete updates `bajaLogica` to `1`, does not issue a physical delete, and returns to `consultarCatalogo` when a row is affected. | Pending row-retention and catalog visibility check |
| Custom validators | Account-name and password summaries/details are `nombre incorrecto` / `Formato de nombre incorrecto y sólo se permiten números y letras` and `contraseña incorrecta` / `Formato de contraseña incorrecto y sólo se permiten números y letras`. Date validator uses `fecha incorrecta` / `La fecha no es correcta`. | Pending browser capture of boundary inputs and rendered messages |

Source review also found that the original customer insert SQL supplies `tipo=1` as
an expression where a smallint value is expected and supplies eight values for the
seven listed `cliente` columns. The migrated code binds `tipo` as `1` and binds the
seven schema fields in one transaction. This preserves the specified data model and
intended atomic registration, but its runtime result must be compared with the
original before parity can be claimed.

The repository currently has no captured screenshots or completed browser/database
baseline results. Do not mark the parity checkpoints complete until those live
comparisons have been performed and recorded.

| Flow | Actor / precondition | Observable contract |
|---|---|---|
| Login | Visitor submits credentials | Valid client/admin credentials establish the same identity and page outcome; invalid credentials produce the same failure outcome and message. |
| Logout | Authenticated user selects logout | Session is invalidated and the next request has no authenticated identity. |
| Public catalog | Visitor, no session required | Existing catalog page and data are available without login; logically deleted items follow the original visibility rule. |
| Customer registration | Visitor submits customer form | Existing field validation, confirmation/result page and persisted customer data match the original. |
| Article creation | Authenticated administrator | Existing article fields, validation, saved result and catalog visibility match the original. |
| Article modification | Authenticated administrator | Existing article can be selected and updated; displayed and persisted values match the original. |
| Logical deletion | Authenticated administrator | The article's existing logical-delete state changes; its record is not physically removed and catalog visibility matches the original. |
| Custom validators | User submits a form value | The same accepted/rejected values and validation message/result are retained. |

## View and Navigation Compatibility

- Preserve the current application context root `/proyectoUII`, Faces servlet mapping
  `/faces/*`, welcome resource `faces/index.xhtml`, and existing navigation outcomes.
- Preserve the Facelets bean names `oLogin`, `oConsArticulos`, `oIdentificado` and
  `oEdicion` so current expressions continue to resolve after conversion to `@Named`.
- Keep plain HTML CSS classes unchanged; use `styleClass` for JSF component styling.
- The current `FiltroAcceso` class has no declaration or URL mapping in `web.xml`.
  This migration does not activate it; the current view-level authorization result
  remains the parity baseline.

## Validation Method

For each flow, use the same test database state and equivalent input in the original
and migrated deployments. Compare page/result, visible messages, persisted values,
permission outcome, and catalog visibility. Any mismatch blocks completion of that
migration phase.
