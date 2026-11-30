# Libros Personalizados

Aplicación web donde cualquier persona describe el libro que imagina y recibe un **libro completo, dividido en capítulos**, que puede consultar y conservar en su biblioteca.

El usuario elige una **plantilla** de historia (por ejemplo *"Aventura del héroe"* o *"Cuento con moraleja"*) y un **estilo de ilustración**, e indica el título, el protagonista, la edad del lector, el tema, el tono, el número de capítulos (de 3 a 12) y una dedicatoria. El sistema arma un capítulo por cada sección de la plantilla, reemplazando en su guía los marcadores `{protagonista}`, `{tema}` y `{tono}` con los datos del formulario. En el MVP no se usa un modelo de lenguaje externo, así que funciona sin claves ni costos adicionales.

Proyecto de **Desarrollo de Software 3**, construido con **Spring Boot y microservicios**.

## ¿Para quién es?

- **Familias:** un cuento donde el protagonista es su hijo.
- **Docentes:** material de lectura a la medida de un estudiante.
- **Quien busca un obsequio:** un libro con dedicatoria.
- **Administrador:** mantiene el catálogo de plantillas y estilos.

## Arquitectura

El sistema tiene **5 servicios**: 3 microservicios de negocio, un API Gateway y un front-end con Thymeleaf. Con PostgreSQL son **6 contenedores Docker**, y todo arranca con un solo comando (`docker-compose up --build`).

```
                    Navegador
                        │
             ┌──────────▼──────────┐
             │  frontend-service   │  Thymeleaf
             └──────────┬──────────┘
             ┌──────────▼──────────┐
             │     api-gateway     │  valida el JWT y agrega
             └──────────┬──────────┘  X-User-Id / X-User-Role
         ┌──────────────┴──────────────┐
┌────────▼─────────┐          ┌────────▼─────────┐      ┌───────────────────┐
│ usuarios-service │          │  libros-service  │─────►│ generador-service │
│    puerto 8081   │          │    puerto 8082   │      │    puerto 8083    │
└────────┬─────────┘          └────────┬─────────┘      └───────────────────┘
     usuarios_db                   libros_db
         └────────── PostgreSQL ───────┘
```

| Servicio            | Responsabilidad                                                                 | Estado        |
|---------------------|---------------------------------------------------------------------------------|---------------|
| `usuarios-service`  | Registro, inicio de sesión con JWT y datos del usuario                          | ✅ Hecho      |
| `libros-service`    | "Mis libros" y administración del catálogo de plantillas y estilos              | ✅ Hecho      |
| `generador-service` | Arma los capítulos del libro a partir de las secciones de la plantilla          | ✅ Hecho      |
| `api-gateway`       | Punto único de entrada; protege las rutas con el token                          | ⏳ Pendiente  |
| `frontend-service`  | Pantallas con Thymeleaf: cuenta, formulario del libro, mis libros y administración | ⏳ Pendiente  |
| PostgreSQL          | Una base de datos por microservicio (`usuarios_db` y `libros_db`)               | ✅ Script `db/init.sql` |

Cada microservicio tiene **su propia base de datos**. Por eso `libros.usuario_id` es una referencia lógica y no una llave foránea. `generador-service` no tiene base de datos: solo arma el texto, y `libros-service` guarda los capítulos.

### Generación y Circuit Breaker

`libros-service` llama a `generador-service` (`POST /api/generador/capitulos`) a través de un **Circuit Breaker** de Resilience4j:

- **Cerrado:** las llamadas pasan normal.
- **Abierto:** si fallan al menos la mitad de las últimas 5 llamadas (mínimo 3), deja de llamar al generador durante 20 segundos y falla de inmediato.
- **Semiabierto:** pasados los 20 segundos deja pasar una llamada de prueba; si sale bien, se cierra.

Si el generador está apagado, lento (más de 5 s) o el circuito está abierto, el libro se guarda igual con el estado `ERROR_GENERACION` y se puede reintentar con `POST /api/libros/{id}/reintentar`.

## Módulos del MVP

| Módulo               | Qué puede hacer el usuario                                                                 | Servicio            |
|----------------------|--------------------------------------------------------------------------------------------|---------------------|
| Cuenta               | Registrarse, iniciar sesión y consultar o actualizar sus datos                             | `usuarios-service`  |
| Formulario del libro | Elegir plantilla y estilo e indicar título, protagonista, edad, tema, tono, capítulos y dedicatoria | `frontend-service`  |
| Generación           | Recibir su libro dividido en capítulos armados con sus datos                               | `generador-service` |
| Mis libros           | Ver el listado, abrir un libro, eliminarlo y reintentar si la generación falló             | `libros-service`    |
| Administración       | Crear, editar y eliminar plantillas y estilos (solo el administrador)                      | `libros-service`    |
| Acceso seguro        | Entrar por un único punto con sesión protegida por token                                   | `api-gateway`       |

## Cómo funciona

1. La persona se registra e inicia sesión.
2. Llena el formulario con las características de su libro.
3. El sistema guarda el libro y le pide al generador un capítulo por cada sección de la plantilla.
4. El libro aparece en "Mis libros" con el estado **Generado** y sus capítulos listos para leer.
5. Desde ahí puede leerlo, eliminarlo o crear otro libro.

Si el generador no responde, el libro se guarda igual con el estado **Error de generación** y el usuario puede reintentar sin volver a llenar el formulario.

## CRUD

| Entidad             | Crear                | Consultar        | Editar             | Eliminar           |
|---------------------|----------------------|------------------|--------------------|--------------------|
| Usuario             | Sí, al registrarse   | Sí               | Sí, sus datos      | Solo el administrador |
| Plantilla (y secciones) | Solo el administrador | Cualquier usuario | Solo el administrador | Solo el administrador |
| Estilo de ilustración | Solo el administrador | Cualquier usuario | Solo el administrador | Solo el administrador |
| Libro               | Sí, con el formulario | Solo su dueño    | No                 | Solo su dueño      |

El libro no se edita porque es el resultado de la generación: si el usuario quiere uno distinto, crea otro. La única acción extra sobre un libro es **reintentar** la generación cuando falló.

## Modelo de datos

6 tablas relacionadas con llaves foráneas. JPA las crea al arrancar cada servicio.

| Base          | Tabla                 | Descripción                                    | Relaciones                         |
|---------------|-----------------------|------------------------------------------------|------------------------------------|
| `usuarios_db` | `usuarios`            | Nombre, correo, contraseña cifrada y rol       | —                                  |
| `libros_db`   | `plantillas`          | Tipo de historia (nombre, género, descripción) | 1 → N secciones, 1 → N libros      |
| `libros_db`   | `secciones_plantilla` | Esqueleto de cada capítulo (orden, guía)       | FK `plantilla_id`                  |
| `libros_db`   | `estilos_ilustracion` | Estilo visual del libro                        | 1 → N libros                       |
| `libros_db`   | `libros`              | Libro creado por un usuario y su estado        | FK `plantilla_id`, FK `estilo_id`  |
| `libros_db`   | `capitulos`           | Texto de cada capítulo                         | FK `libro_id` (se borran con el libro) |

Estados de un libro: `PENDIENTE`, `GENERADO` y `ERROR_GENERACION`.

`libros-service` carga datos iniciales (`data.sql`): 3 estilos y 2 plantillas con sus secciones.

## Capacidad del libro

| Característica      | Límite del MVP                                              |
|---------------------|-------------------------------------------------------------|
| Capítulos por libro | De 3 a 12                                                   |
| Texto por capítulo  | Unas 80 palabras (la guía de cada sección admite 500 caracteres) |
| Extensión total     | De 1 a 4 páginas (unas 240 a 960 palabras)                  |
| Según la plantilla  | Un capítulo por sección; nunca más capítulos que secciones  |

## Tecnologías

| Tecnología                    | Uso                                                  |
|-------------------------------|------------------------------------------------------|
| **Java 17**                   | Lenguaje                                             |
| **Spring Boot 4.1**           | Framework de los microservicios                      |
| Spring Web MVC                | API REST                                             |
| Spring Data JPA / Hibernate   | Persistencia y creación de tablas desde entidades    |
| Bean Validation               | Validación de las peticiones (`@Valid`, `@Min`, ...) |
| Spring Security Crypto        | Cifrado de contraseñas con BCrypt                    |
| **JJWT 0.12**                 | Tokens JWT                                           |
| **Thymeleaf**                 | Pantallas del front-end (pendiente)                  |
| **Resilience4j 2.4**          | Circuit Breaker ante fallas del generador            |
| RestClient                    | Llamadas HTTP de libros-service al generador         |
| **PostgreSQL**                | Base de datos                                        |
| Lombok                        | Menos código repetitivo                              |
| **Maven**                     | Construcción (incluye Maven Wrapper `mvnw`)          |
| **Docker / Docker Compose**   | Contenedores de cada servicio                        |
| JUnit / Spring Boot Test      | Pruebas                                              |

## Endpoints

Los servicios leen las cabeceras `X-User-Id` y `X-User-Role`, que agrega el gateway a partir del JWT. Mientras el gateway no exista, se pueden enviar a mano (por ejemplo desde Postman).

### usuarios-service — `http://localhost:8081`

| Método | Ruta                  | Acceso                     |
|--------|-----------------------|----------------------------|
| POST   | `/api/auth/register`  | Público                    |
| POST   | `/api/auth/login`     | Público                    |
| GET    | `/api/usuarios`       | ADMIN                      |
| GET    | `/api/usuarios/{id}`  | ADMIN o el propio usuario  |
| PUT    | `/api/usuarios/{id}`  | El propio usuario          |
| DELETE | `/api/usuarios/{id}`  | ADMIN                      |

### libros-service — `http://localhost:8082`

| Método              | Ruta                             | Acceso                  |
|---------------------|----------------------------------|-------------------------|
| GET / POST          | `/api/libros`                    | Usuario autenticado     |
| GET / DELETE        | `/api/libros/{id}`               | Dueño del libro         |
| POST                | `/api/libros/{id}/reintentar`    | Dueño del libro (si la generación falló) |
| GET                 | `/api/plantillas`, `/{id}`       | Todos                   |
| POST / PUT / DELETE | `/api/plantillas`, `/{id}`       | ADMIN                   |
| GET / POST          | `/api/plantillas/{id}/secciones` | GET todos, POST ADMIN   |
| PUT / DELETE        | `/api/secciones/{id}`            | ADMIN                   |
| GET                 | `/api/estilos`, `/{id}`          | Todos                   |
| POST / PUT / DELETE | `/api/estilos`, `/{id}`          | ADMIN                   |

El libro no tiene `PUT`: un libro generado no se edita.

### generador-service — `http://localhost:8083`

| Método | Ruta                        | Acceso                                  |
|--------|-----------------------------|-----------------------------------------|
| POST   | `/api/generador/capitulos`  | Interno: lo llama `libros-service`      |

Recibe el protagonista, el tema, el tono, el número de capítulos y las secciones de la plantilla, y devuelve los capítulos con los marcadores reemplazados.

## Cómo ejecutarlo

### Con Docker (cuando esté el `docker-compose.yml`)

```bash
docker-compose up --build
```

### Sin Docker 

Requisitos: Java 17 y PostgreSQL con un usuario `libros` / `libros123`.

1. Ejecuta `db/init.sql` en PostgreSQL para crear `usuarios_db` y `libros_db`.
2. Levanta cada servicio en su carpeta:

   ```bash
   cd usuarios-service
   ./mvnw spring-boot:run
   ```

   ```bash
   cd libros-service
   ./mvnw spring-boot:run
   ```

   ```bash
   cd generador-service
   ./mvnw spring-boot:run
   ```

   También se pueden levantar desde IntelliJ con la flecha ▶ de cada clase `...Application` (antes, agregar cada `pom.xml` con **Add as Maven Project**).

Las tablas se crean solas al arrancar (`ddl-auto: update`).

### Variables de entorno

Cada valor de `application.yml` se puede cambiar con una variable de entorno; si no existe, se usa el valor por defecto.

| Variable                      | Valor por defecto                                 |
|-------------------------------|---------------------------------------------------|
| `SPRING_DATASOURCE_URL`       | `jdbc:postgresql://localhost:5432/<servicio>_db`  |
| `SPRING_DATASOURCE_USERNAME`  | `libros`                                          |
| `SPRING_DATASOURCE_PASSWORD`  | `libros123`                                       |
| `JWT_SECRET`                  | clave de ejemplo (cámbiala, mínimo 32 caracteres) |
| `JWT_EXPIRACION_MINUTOS`      | `120`                                             |
| `ADMIN_EMAIL`                 | `admin@libros.com`                                |
| `ADMIN_PASSWORD`              | `admin123`                                        |
| `GENERADOR_URL`               | `http://localhost:8083` (lo usa `libros-service`) |

### Pruebas

```bash
./mvnw test
```

## Qué no incluye el MVP

- Ilustraciones generadas (se guarda el estilo elegido, pero no se crean imágenes).
- Exportación a PDF o EPUB.
- Redacción con un modelo de lenguaje.
- Generación asíncrona con RabbitMQ para libros largos.
- Impresión, envío y pagos.
- Editar un libro ya generado, compartir libros, recuperar la contraseña o verificar el correo.

## Autores

- Jessica Viviana Viscue
- Juan Sebastian Falla
