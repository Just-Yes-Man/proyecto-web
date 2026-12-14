# Feature Specification: Migración de JSF a Jakarta Faces

**Feature Branch**: `001-jakarta-faces-migration`

**Created**: 2026-12-06

**Status**: Draft

**Input**: User description: "Migrar proyectoUII de JSF 2.0/Java 6/Tomcat a Jakarta Faces 4.0/Java 17/Glassfish 7. Debe compilar con release 17 sin errores, usar jakarta.* en Java, web.xml y XHTML, tener web.xml, faces-config.xml y beans.xml actualizados, reemplazar @ManagedBean por @Named con ámbitos CDI (LoginJB y ConsultaArticulos RequestScoped; Identificado y EdicionArticulo SessionScoped), y desplegar funcionando igual que la versión original. Criterio de aceptación: los mismos flujos de la línea base (login/logout, consulta pública del catálogo, alta, modificación y baja lógica por el administrador, validadores propios) dan el mismo resultado."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Acceso administrativo (Priority: P1)

Como administrador, quiero iniciar y cerrar sesión para acceder a las funciones de gestión con las mismas reglas de autenticación de la versión original.

**Why this priority**: La gestión de artículos depende de una sesión administrativa válida y su cierre correcto.

**Independent Test**: Ejecutar los casos de login válido, login no válido y logout, comparando resultado, mensajes y acceso posterior con la versión original.

**Acceptance Scenarios**:

1. **Given** un administrador sin sesión y credenciales válidas, **When** inicia sesión, **Then** obtiene el mismo resultado y permisos que en la versión original.
2. **Given** credenciales no válidas, **When** se intenta iniciar sesión, **Then** el acceso se deniega con el mismo resultado visible que en la versión original.
3. **Given** una sesión administrativa activa, **When** el administrador cierra sesión, **Then** la sesión deja de autorizar operaciones administrativas como en la versión original.

---

### User Story 2 - Consulta pública del catálogo (Priority: P1)

Como visitante, quiero consultar el catálogo sin iniciar sesión y ver los artículos disponibles con el mismo contenido que ofrece la versión original.

**Why this priority**: El catálogo es la función pública central de la tienda y debe seguir disponible durante la migración.

**Independent Test**: Consultar el catálogo sin sesión con el mismo conjunto de datos y comparar artículos y detalles mostrados con la versión original.

**Acceptance Scenarios**:

1. **Given** un visitante sin sesión, **When** consulta el catálogo, **Then** puede acceder y obtiene los mismos artículos y detalles que en la versión original.
2. **Given** un artículo dado de baja lógicamente, **When** un visitante consulta el catálogo, **Then** su visibilidad coincide con la versión original.

---

### User Story 3 - Alta y registro (Priority: P1)

Como administrador, quiero dar de alta artículos; como cliente, quiero registrar mis datos, conservando los resultados y validaciones de ambos flujos originales.

**Why this priority**: Ambos flujos crean datos necesarios para la operación de la tienda y son parte del comportamiento de referencia.

**Independent Test**: Completar por separado el alta administrativa de un artículo y el registro de un cliente, usando casos aceptados y rechazados por la versión original.

**Acceptance Scenarios**:

1. **Given** un administrador autenticado y datos de artículo aceptados por la versión original, **When** registra el artículo, **Then** se obtiene el mismo resultado y disponibilidad que en la versión original.
2. **Given** un cliente y datos de registro aceptados por la versión original, **When** envía el alta, **Then** obtiene el mismo resultado que en la versión original.
3. **Given** datos que la versión original rechaza en cualquiera de los dos formularios, **When** se intenta el alta, **Then** la operación se rechaza con el mismo resultado visible y sin crear el registro.

---

### User Story 4 - Modificación y baja lógica (Priority: P1)

Como administrador autenticado, quiero modificar artículos y darlos de baja lógicamente sin alterar las reglas de acceso ni el efecto persistente de la versión original.

**Why this priority**: Mantiene la gestión del catálogo y evita que una migración cambie el ciclo de vida de los artículos.

**Independent Test**: Modificar un artículo y dar de baja lógicamente otro, comprobando los datos después de cada operación y la visibilidad pública resultante.

**Acceptance Scenarios**:

1. **Given** un administrador autenticado y un artículo modificable, **When** guarda cambios válidos, **Then** los datos mostrados y persistidos coinciden con el resultado de la versión original.
2. **Given** un administrador autenticado y un artículo activo, **When** confirma su baja lógica, **Then** se aplica el mismo cambio de estado y resultado que en la versión original.
3. **Given** un visitante o cliente sin permisos administrativos, **When** intenta acceder a alta, modificación o baja de artículos, **Then** el acceso y resultado coinciden con la protección de la versión original.

---

### User Story 5 - Validadores propios (Priority: P1)

Como usuario de los formularios, quiero que los validadores propios sigan aceptando y rechazando los mismos valores para que las reglas de negocio no cambien.

**Why this priority**: Las reglas de validación afectan directamente a los resultados de login, registro y gestión de artículos.

**Independent Test**: Ejecutar los mismos casos de entrada válidos e inválidos usados para la versión original y comparar aceptación, rechazo y mensajes visibles.

**Acceptance Scenarios**:

1. **Given** un valor aceptado por un validador propio en la versión original, **When** se envía el mismo valor, **Then** el formulario lo acepta y produce el mismo resultado.
2. **Given** un valor rechazado por un validador propio en la versión original, **When** se envía el mismo valor, **Then** el formulario lo rechaza con el mismo resultado visible y no completa la operación.

### Edge Cases

- El usuario intenta abrir una operación administrativa con sesión ausente, cerrada o de tipo cliente.
- Un artículo dado de baja se consulta desde el catálogo público.
- Un formulario recibe datos incompletos, mal formados o que activan un validador propio.
- Una vista conserva referencias a los nombres EL actuales de los beans durante la sustitución de sus mecanismos de administración.
- La aplicación se despliega desde un WAR en un servidor limpio sin configuración residual de la versión anterior.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: La aplicación MUST conservar los resultados observables de la versión original para login, logout, consulta pública del catálogo, registro de clientes, alta de artículos, modificación, baja lógica y validadores propios.
- **FR-002**: El sistema MUST permitir la consulta pública del catálogo sin autenticación, con las mismas reglas de inclusión y presentación que la versión original.
- **FR-003**: El sistema MUST permitir alta, modificación y baja lógica de artículos únicamente según los permisos y estados de sesión establecidos por la versión original.
- **FR-004**: El sistema MUST conservar el flujo de registro de clientes y sus resultados de validación y persistencia.
- **FR-005**: Los validadores propios MUST producir los mismos resultados de aceptación, rechazo y presentación al usuario que los casos equivalentes de la versión original.
- **FR-006**: La aplicación MUST compilar con Java 17 y `--release 17` sin errores de compilación.
- **FR-007**: La aplicación MUST construirse con Maven como WAR y desplegarse en GlassFish 7 con Jakarta EE 10 y Jakarta Faces 4.0, sin errores que impidan su uso.
- **FR-008**: Las referencias a APIs Jakarta EE en Java, `web.xml` y XHTML MUST usar el espacio de nombres `jakarta.*`; la migración MUST actualizar `web.xml`, `faces-config.xml` y `beans.xml` para el entorno objetivo.
- **FR-009**: Los beans `LoginJB` y `ConsultaArticulos` MUST tener ámbito CDI `RequestScoped`; `Identificado` y `EdicionArticulo` MUST tener ámbito CDI `SessionScoped`.
- **FR-010**: Los beans administrados actualmente mediante `@ManagedBean` MUST exponerse mediante CDI `@Named`, conservando las referencias necesarias para que las vistas actuales sigan enlazadas correctamente.
- **FR-011**: La migración MUST limitarse a compatibilidad de plataforma y preservación de comportamiento; no MUST introducir cambios funcionales incidentales respecto de la versión original.
- **FR-012**: Cada fase de migración MUST validarse contra pantallas, datos de prueba y resultados de la versión original para todos los flujos incluidos en esta especificación.
- **FR-013**: Las consultas SQL que utilicen datos variables MUST enlazar esos valores mediante parámetros de `PreparedStatement`, sin concatenarlos en las sentencias.

### Key Entities *(include if feature involves data)*

- **Administrador**: Usuario autenticado con permisos para dar de alta, modificar y dar de baja lógicamente artículos.
- **Cliente**: Usuario que consulta el catálogo público y puede completar el flujo de registro de la tienda.
- **Artículo**: Elemento del catálogo con datos visibles y estado que determina su disponibilidad pública.
- **Datos de formulario**: Valores de entrada de login, registro y gestión de artículos sujetos a validación.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: El 100% de los escenarios de aceptación de los cinco flujos de usuario produce el mismo resultado observable que su caso equivalente en la versión original.
- **SC-002**: El 100% de los casos de prueba de validadores propios conserva la misma decisión de aceptación o rechazo y el mismo resultado visible que la línea base.
- **SC-003**: Los seis grupos funcionales de referencia (login/logout, catálogo público, registro de clientes, alta de artículos, modificación/baja lógica y validadores propios) quedan comprobados contra la línea base antes de aprobar la migración.
- **SC-004**: Ningún caso de prueba de acceso no autorizado permite completar una operación administrativa.
- **SC-005**: Un usuario de prueba puede completar cada flujo autorizado y obtener el mismo resultado final que en la versión original.

## Assumptions

- El término “alta” incluye tanto el registro de clientes como el alta administrativa de artículos; la aplicación original contiene ambos flujos.
- La versión original, sus pantallas y un conjunto de datos representativo estarán disponibles para usarse como línea base de comparación.
- Las reglas de autorización, validación, persistencia y visibilidad del catálogo se conservan según el comportamiento observado de la versión original, sin rediseño funcional.
- El destino técnico requerido es Java 17 con `--release 17`, Maven con empaquetado WAR, Jakarta EE 10, Jakarta Faces 4.0 y GlassFish 7.
- La migración conserva el modelo y los datos existentes; cualquier cambio independiente de datos o de reglas de negocio queda fuera del alcance.
