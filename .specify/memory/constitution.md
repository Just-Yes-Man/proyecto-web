<!--
Sync Impact Report
Version: unratified/template -> 1.0.0
Modified principles: none (initial adoption)
Added principles: Java 17 and platform baseline; Behavior-preserving migration;
	Parameterized SQL; Original-flow parity; Small, documented changes
Added sections: Platform Constraints; Development Workflow
Removed sections: none
Follow-up TODO: confirm the original ratification date.
-->
# Proyecto proyectoUII Constitution

## Core Principles

### I. Java 17 and Platform Baseline
Production code MUST compile with Java 17 using `--release 17`. The application MUST
use Maven with `war` packaging and target Jakarta EE 10, Faces 4.0, and GlassFish 7.
Dependency and server choices MUST remain within this baseline unless this constitution
is amended. A fixed baseline keeps the migration reproducible and deployable.

### II. Behavior-Preserving Migration
Migration changes MUST preserve the observable behavior of the original JSF store,
including its screens, navigation, validation, and outcomes. CDI MUST be used instead
of deprecated JSF `@ManagedBean` mechanisms. A migration MUST NOT introduce a behavior
change as an incidental consequence of framework or build updates.

### III. Parameterized SQL
Every SQL query that incorporates variable input MUST use `PreparedStatement` parameters;
application code MUST NOT concatenate variable input into SQL statements. This rule
applies to reads and writes to keep data access consistent and avoid injection risks.

### IV. Original-Flow Parity
At each migration phase, validation MUST cover the original application's login,
customer registration, article modification, logical deletion, and catalog consultation
flows. Results MUST be compared with the corresponding screens and outcomes in the
original version; a phase is not complete until parity is confirmed.

### V. Small, Documented Changes
Changes MUST be delivered in small commits. Each relevant change MUST be recorded in
the changelog. This keeps migration progress reviewable and ties behavior or platform
updates to an auditable project history.

## Platform Constraints

The supported target is Java 17 (`--release 17`), Maven `war`, Jakarta EE 10, Faces
4.0, and GlassFish 7. Application-managed components MUST use CDI. Data access MUST
bind user- or application-supplied values through `PreparedStatement` parameters.

## Development Workflow

Work MUST be divided into small commits, and the changelog MUST be updated for every
relevant change. Each migration phase MUST be checked against the original version's
screens and the five required flows: login, customer registration, article
modification, logical deletion, and catalog consultation. Validation results MUST be
recorded with the phase so parity can be reviewed.

## Governance

This constitution governs project implementation and migration decisions. Amendments
MUST document their rationale, be reviewed and approved by project maintainers, and
update the version and amendment date. Versioning follows semantic versioning:
MAJOR for incompatible changes to governance, MINOR for new or materially expanded
requirements, and PATCH for clarifications that do not change requirements. Reviews
and phase validation MUST check relevant work against these principles; deviations
require an amendment before they become part of the project baseline.

**Version**: 1.0.0 | **Ratified**: TODO(RATIFICATION_DATE): confirm original adoption date | **Last Amended**: 2026-12-06
