# Data Model

## Scope and Preservation Rules

The migration keeps the existing PostgreSQL schema and data. It does not rename
columns, normalize tables, change primary/foreign keys, or change the meaning of
stored values. The definitions below come from `script/creacion.sql`; application
behavior and validation remain the baseline described in [spec.md](spec.md).

## Entities

### Articulo

| Field | Database type | Constraint / meaning |
|---|---|---|
| `clave` | `varchar(7)` | Primary key |
| `nombre` | `varchar(50)` | Required catalog name |
| `marca` | `varchar(50)` | Required brand |
| `fechasalida` | `date` | Required release date |
| `tipo` | `varchar(10)` | Required category |
| `precio` | `float4` | Required price |
| `existencia` | `int4` | Required stock |
| `requisitosHW` | `text` | Required hardware requirements |
| `requisitosSW` | `text` | Required software requirements |
| `descripcion` | `text` | Required catalog description |
| `imagen` | `varchar(20)` | Required image key |
| `bajaLogica` | `int2` | `0` active; `1` logically deleted |

Public catalog queries include only records with `bajaLogica = 0`. Logical deletion
updates this state; it does not physically delete the row.

### Usuario

| Field | Database type | Constraint / meaning |
|---|---|---|
| `clave` | `varchar(20)` | Primary key / login identifier |
| `psswd` | `varchar(12)` | Required password value |
| `tipo` | `int2` | `0` administrator; `1` customer |

### Cliente

| Field | Database type | Constraint / meaning |
|---|---|---|
| `clave` | `varchar(20)` | Primary key and foreign key to `usuario.clave` |
| `nombreUsuario` | `varchar(20)` | Customer name |
| `apellidoP` | `varchar(20)` | Paternal surname |
| `apellidoM` | `varchar(20)` | Maternal surname |
| `telefonoF` | `varchar(10)` | Home phone |
| `telefonoC` | `varchar(10)` | Optional mobile phone |
| `correoE` | `varchar(60)` | Email address |

Customer authentication joins `cliente` and `usuario`; customer creation must preserve
the existing atomic relationship between the two rows.

### Venta

| Field | Database type | Constraint / meaning |
|---|---|---|
| `articuloclave` | `varchar(7)` | Primary key and foreign key to `articulo.clave` |
| `fecha` | `date` | Sale/reservation date |
| `apartado` | `int2` | Existing reservation state |
| `claveVenta` | `varchar(10)` | Foreign key to `cliente.clave` |

### Direccion

| Field | Database type | Constraint / meaning |
|---|---|---|
| `calle` | `varchar(80)` | Street |
| `numExt` | `varchar(4)` | Exterior number |
| `numInt` | `varchar(5)` | Interior number |
| `colonia` | `varchar(80)` | Neighborhood |
| `ciudad` | `varchar(80)` | City |
| `estado` | `varchar(30)` | State |
| `codigopostal` | `varchar(5)` | Postal code |
| `ventaarticuloclave` | `varchar(7)` | Primary key and foreign key to `venta.articuloclave` |

## Relationships and Invariants

- A customer row shares its key with its corresponding user row.
- A sale references one article and one customer; the existing schema makes the
  article key the sale primary key. Do not reinterpret or redesign this constraint.
- An address is keyed by and references its sale's article key.
- Article availability and catalog visibility are separate existing concepts:
  preserve stock/release-date behavior and the logical-deletion rule independently.
- Existing DDL, seed data, SQL return counts and transaction behavior are treated as
  compatibility inputs; this feature performs no database migration.

## Validation Rules in Existing Views

- Article editing requires its currently required fields; the release-date validator
  and number/date converters retain their existing decisions and user-visible output.
- The custom account-name validator accepts 3-20 ASCII letters or digits.
- The custom password validator accepts 6-12 ASCII letters or digits.
- Do not broaden or narrow these constraints as part of namespace or API migration.
