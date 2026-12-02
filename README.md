# Electromechanics — Backend (microservicios Spring Boot)

API REST que usa la app Android **ElectroMechanics** (repositorio: https://github.com/maticolocolo/ElectroMechanics).

## Integrantes

| Nombre |
|---|---|
| Matías Herrera |

## Microservicios

El proyecto está organizado en un paquete por microservicio. Cada uno tiene su **entidad**, **repositorio** (Spring Data JPA), **servicio** (reglas de negocio) y **controlador** (endpoints REST):

| Microservicio | Paquete | Entidad / tabla | Responsabilidad |
|---|---|---|---|
| Usuarios y autenticación | `usuario` | `Usuario` / `USUARIOS` | Login, registro, recuperación de contraseña, perfil. Roles `TECNICO` y `SUPERVISOR` |
| Órdenes de trabajo | `orden` | `OrdenTrabajo` / `ORDENES_TRABAJO` | CRUD de órdenes, asignación a técnicos, ciclo de estados |
| Informes técnicos | `informe` | `Informe` / `INFORMES` | Informe con foto (Base64) y GPS; aprobación o rechazo del supervisor |
| Asistencia | `asistencia` | `Marcacion` / `MARCACIONES` | Marcación de entrada/salida con GPS y hora del servidor |

Código común (`common`): `EntidadBase` (herencia de id y fecha de creación), excepciones propias (`ApiException` → `RecursoNoEncontradoException` 404, `ReglaNegocioException` 409, `CredencialesInvalidasException` 401) y `GlobalExceptionHandler`, que convierte cualquier error en un JSON `{"status", "mensaje", "errores"}`.

```
src/main/java/com/electromechanics/backend/
├── BackendApplication.java
├── EstadoController.java          GET /  (comprobar que el backend está arriba)
├── common/                        EntidadBase, excepciones, GlobalExceptionHandler, PasswordUtil, Fechas
├── config/DataInitializer.java    datos de demostración (solo si la BD está vacía)
├── usuario/                       Usuario, Rol, UsuarioRepository, UsuarioService, AuthController, UsuarioController, RutUtil
├── orden/                         OrdenTrabajo, EstadoOrden, Prioridad, OrdenRepository, OrdenService, OrdenController
├── informe/                       Informe, EstadoRevision, InformeRepository, InformeService, InformeController
└── asistencia/                    Marcacion, TipoMarcacion, MarcacionRepository, AsistenciaService, AsistenciaController
```

## Endpoints

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/` | Estado del backend |
| POST | `/api/auth/login` | `{rut, password}` → usuario |
| POST | `/api/auth/registro` | `{rut, nombre, email, telefono, password, rol, especialidad, codigoSupervisor}` |
| POST | `/api/auth/recuperar` | `{rut, email, nuevaPassword}` |
| GET | `/api/usuarios?rol=TECNICO` | Listar usuarios (filtro opcional por rol) |
| GET | `/api/usuarios/{id}` | Obtener usuario |
| PUT | `/api/usuarios/{id}` | Modificar perfil (y contraseña opcional) |
| DELETE | `/api/usuarios/{id}` | Eliminar usuario |
| GET | `/api/ordenes?tecnicoId=&estado=` | Listar órdenes |
| GET | `/api/ordenes/{id}` | Obtener orden |
| POST | `/api/ordenes` | Crear orden (queda `PENDIENTE`) |
| PUT | `/api/ordenes/{id}` | Editar orden (no si está `CERRADA`) |
| PUT | `/api/ordenes/{id}/estado` | `{estado}` cambio de estado validado |
| DELETE | `/api/ordenes/{id}` | Eliminar (solo `PENDIENTE`) |
| GET | `/api/informes?ordenId=&tecnicoId=` | Listar informes |
| GET | `/api/informes/{id}` | Obtener informe |
| POST | `/api/informes` | Crear informe (orden debe estar `EN_PROCESO`; pasa a `FINALIZADA`) |
| PUT | `/api/informes/{id}/revision` | `{aprobado, comentario}` → orden `CERRADA` o vuelve a `EN_PROCESO` |
| DELETE | `/api/informes/{id}` | Eliminar informe |
| GET | `/api/asistencias?tecnicoId=` | Listar marcaciones |
| POST | `/api/asistencias` | `{tecnicoId, tipo, latitud, longitud}` (alterna ENTRADA/SALIDA) |

### Reglas de negocio principales

- RUT chileno validado con dígito verificador; RUT y correo únicos.
- Para registrarse como supervisor se exige el código `SUP-2026` (propiedad `electromechanics.codigo-supervisor`).
- Contraseñas guardadas como hash SHA-256 (nunca en texto plano).
- Estados de la orden: `PENDIENTE → EN_PROCESO → FINALIZADA → CERRADA` (o `FINALIZADA → EN_PROCESO` si se rechaza el informe).
- Solo el técnico asignado puede informar su orden; rechazar un informe exige un motivo.
- La primera marcación debe ser ENTRADA y luego se alternan; la hora la asigna el servidor.

## Base de datos

Por defecto se usa **H2 en archivo** (`./data/electromechanics.mv.db`): no hay que instalar nada y los datos se conservan entre reinicios. Al primer arranque se crean las cuentas de demostración:

| Rol | RUT | Contraseña |
|---|---|---|
| Supervisor | 11.111.111-1 | Super1234 |
| Técnico | 22.222.222-2 | Tecnico123 |
| Técnico | 33.333.333-3 | Tecnico123 |

Para volver a los datos iniciales basta con detener el backend y borrar la carpeta `data/`.

**Oracle Cloud (opcional):** copiar `src/main/resources/application-oracle.example.properties` como `application-oracle.properties`, completar los datos de la Wallet y ejecutar con el perfil `oracle`:

```bash
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=oracle
```

## Ejecución

Requisitos: **JDK 17 o superior** (probado con 21) y conexión a internet la primera vez (Maven descarga dependencias).

```bash
# Windows
mvnw.cmd spring-boot:run
# Linux / macOS
./mvnw spring-boot:run
```

El servidor queda en `http://localhost:8080` y escucha en todas las interfaces, así que un teléfono en la misma red Wi-Fi puede usar `http://IP_DEL_PC:8080/`.

## Pruebas unitarias

JUnit 5 + Mockito + MockMvc + AssertJ, en `src/test/java`:

| Clase | Qué valida |
|---|---|
| `RutUtilTest` | Normalización y dígito verificador del RUT |
| `EstadoOrdenTest` | Transiciones permitidas y prohibidas |
| `UsuarioServiceTest` | Login, registro (RUT inválido/duplicado, código supervisor), recuperación, perfil |
| `OrdenServiceTest` | Crear, cambiar estado, eliminar solo pendientes, no editar cerradas |
| `InformeServiceTest` | Crear informe solo en proceso y por el técnico asignado, aprobar / rechazar |
| `AsistenciaServiceTest` | Alternancia ENTRADA / SALIDA |
| `OrdenControllerTest` | Endpoints con MockMvc: 200, 201, 400 (validación) y 404 |
| `BackendApplicationTests` | El contexto completo levanta con H2 en memoria |

En los servicios se **mockean los repositorios** con Mockito (no se toca la base de datos); en el controlador se mockea el servicio.

```bash
mvnw.cmd test
```

## Probar con Postman

1. `POST http://localhost:8080/api/auth/login` con body `{"rut":"11111111-1","password":"Super1234"}`.
2. `GET http://localhost:8080/api/ordenes`.
3. `POST http://localhost:8080/api/ordenes` con
   `{"titulo":"Cambio de luminarias","descripcion":"Reemplazo de 20 luminarias LED","sucursal":"Bodega Sur","direccion":"Camino Lo Boza 230","fechaProgramada":"2026-12-20 10:00","prioridad":"ALTA","tecnicoId":2,"supervisorId":1}`.


   ## Trello
   https://trello.com/invite/b/6ad8492633d9ab0dc8f1e5ef/ATTI0e573ed8b1c6394ae30711f7a85b486dD939BD4E/electromechanics-dsy1105
   

