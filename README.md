# proyectoUII

## PostgreSQL Connection

The application reads its JDBC connection settings from environment variables:

| Variable | Purpose |
|---|---|
| `DB_URL` | PostgreSQL JDBC connection URL |
| `DB_USER` | Database login name |
| `DB_PASSWORD` | Database login password |

When a variable is unset, the application uses its local development fallback from
`AccesoDatos`. Set these variables in the process environment before starting the
application. Do not commit credentials or put them in the changelog.