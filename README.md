# SOFT W-LEARN (proyectoUII)

Aplicación web para consultar un catálogo de software. Los usuarios pueden
iniciar sesión y, según su rol, acceder a funciones de cliente o a la edición
administrativa de artículos.

## Funcionalidades

- Catálogo público con filtros por nombre, marca y tipo, y paginación de 10
  artículos por página.
- Inicio y cierre de sesión de clientes y administradores.
- Registro de clientes.
- Alta, modificación y baja lógica de artículos para administración.

## Requisitos

- JDK 17.
- Apache Maven.
- PostgreSQL.
- Un servidor compatible con Jakarta EE 10 y Jakarta Faces, como GlassFish 7 o
  posterior. El despliegue de esta versión se validó en GlassFish 8.

## Preparar la base de datos

Los scripts crean el esquema y datos iniciales. Ejecútalos solo en una base de
datos de desarrollo o de pruebas: `llenado.sql` inserta datos de ejemplo y las
cuentas de prueba indicadas más abajo.

Desde la raíz del repositorio, crea la base y carga los scripts con `psql`:

```sh
createdb -U postgres tiendasw
psql -U postgres -d tiendasw -f script/creacion.sql
psql -U postgres -d tiendasw -f script/llenado.sql
```

La aplicación obtiene su conexión de estas variables de entorno:

| Variable | Uso | Valor local predeterminado |
|---|---|---|
| `DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/tiendasw` |
| `DB_USER` | Usuario de la base de datos | `postgres` |
| `DB_PASSWORD` | Contraseña de la base de datos | `postgres` |

Configura las variables en el entorno del proceso del servidor de aplicaciones
antes de iniciarlo. Por ejemplo, en una terminal POSIX:

```sh
export DB_URL='jdbc:postgresql://localhost:5432/tiendasw'
export DB_USER='postgres'
export DB_PASSWORD='cambia-esta-contraseña'
```

Los valores predeterminados son solo para desarrollo local. En otros entornos,
usa una cuenta de PostgreSQL con permisos limitados y gestiona la contraseña
fuera del repositorio. La aplicación requiere que el proceso que ejecuta
GlassFish herede dichas variables.

## Compilar

Desde la raíz del repositorio:

```sh
mvn -f proyectoUII/pom.xml clean verify
```

El comando genera el archivo desplegable:

```text
proyectoUII/target/proyectoUII.war
```

## Desplegar y ejecutar

Con GlassFish iniciado y las variables de base de datos configuradas en su
entorno, despliega el WAR:

```sh
asadmin deploy --force=true proyectoUII/target/proyectoUII.war
```

El contexto configurado es `/proyectoUII`. Si GlassFish escucha en el puerto
predeterminado `8080`, abre:

```text
http://localhost:8080/proyectoUII/
```

Para desplegar en otro host o puerto, sustituye `localhost:8080` por la dirección
de tu instancia. Si se modifica el código, vuelve a compilar y despliega el WAR
actualizado con el mismo comando.

## Cuentas de prueba

Estas cuentas se insertan al ejecutar `script/llenado.sql`:

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `123456` |
| Cliente | `opp026` | `123456` |

Son credenciales públicas de muestra para desarrollo y pruebas; no las uses en
un entorno expuesto ni las reutilices para cuentas reales. Cambia o elimina las
cuentas de prueba y revisa la configuración de autenticación antes de publicar
la aplicación.

## Estructura principal

- `proyectoUII/src/java/`: código Java de acceso a datos, modelos y beans JSF.
- `proyectoUII/web/`: páginas Facelets y recursos web.
- `proyectoUII/pom.xml`: configuración Maven para crear el WAR.
- `script/creacion.sql`: esquema PostgreSQL.
- `script/llenado.sql`: artículos y cuentas de prueba.
- [`CHANGELOG.md`](CHANGELOG.md): historial de modificaciones relevantes.

## Notas

- La API de Jakarta EE la proporciona el servidor de aplicaciones; no se incluye
  en el WAR.
- No hay pruebas automatizadas en `src/test/java` actualmente. `mvn clean verify`
  valida la compilación y el empaquetado.
- Los scripts SQL representan la estructura y los datos de esta aplicación; no
  los ejecutes sobre una base de datos de producción.
