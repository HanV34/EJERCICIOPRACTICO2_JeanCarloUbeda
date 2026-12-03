# Cine Kratos — Caso Práctico 2

Aplicación web para la gestión de cartelera, funciones y reservas de un cine.
El caso del curso se llama **Cine Luciérnaga**. En este proyecto el cine se presenta como **Cine Kratos**.

- **Curso:** Desarrollo de Aplicaciones Web y Patrones, Universidad Fidélitas
- **Tecnologías:** Spring Boot 3.5, Spring Web, Spring Data JPA (Hibernate), Spring Security, Thymeleaf, Bootstrap 5 y MySQL 8
- **Puerto:** `93` (el 95 lo bloquean Chrome y Edge con ERR_UNSAFE_PORT)

## Requisitos

- JDK 17 o superior
- Maven 3.9 o superior (o el que trae NetBeans)
- MySQL Server 8.0 o superior
- Conexión a internet para descargar las dependencias y cargar Bootstrap desde su CDN

## 1. Importar la base de datos

El script `cine.sql`, en la raíz del repositorio, crea el esquema `cine` con sus tablas y datos de prueba.

**Opción A: consola**
```bash
mysql -u root -p < cine.sql
```

**Opción B: MySQL Workbench**
1. Abra `cine.sql` con *File → Open SQL Script*.
2. Ejecútelo completo con el rayo ⚡.

> El script se ejecuta una sola vez y en una instalación que todavía no tenga el esquema `cine`.
> Para reiniciar los datos, primero ejecute `DROP DATABASE cine;`.

## 2. Configurar la conexión

`src/main/resources/application.properties` lee la conexión de variables de entorno.
Lo que va después de `:` es solo un valor de ejemplo:

| Variable      | Valor de ejemplo                                                      |
|---------------|-----------------------------------------------------------------------|
| `DB_URL`      | `jdbc:mysql://localhost:3306/cine?useSSL=false&allowPublicKeyRetrieval=true` |
| `DB_USERNAME` | `root`                                                                |
| `DB_PASSWORD` | `root`                                                                |

**En NetBeans:** clic derecho al proyecto → *Properties* → *Actions* → *Run project*.
En *Set Properties* agregue una línea por variable:

```
Env.DB_USERNAME=root
Env.DB_PASSWORD=su_contraseña
```

**En la consola (Windows PowerShell):**
```powershell
$env:DB_PASSWORD="su_contraseña"; mvn spring-boot:run
```

Las credenciales reales no se suben al repositorio. `.gitignore` excluye `nbactions.xml`, el archivo donde NetBeans guarda esas propiedades.

La aplicación usa `spring.jpa.hibernate.ddl-auto=validate`. Hibernate no crea ni modifica tablas: solo verifica que las entidades coincidan con el esquema de `cine.sql`.

## 3. Ejecutar

- **NetBeans:** abra la carpeta del proyecto y presione *Run* (F6).
- **Consola:** `mvn spring-boot:run`

Luego abra **http://localhost:93**.

## Cuentas de prueba

| Rol     | Correo                 | Contraseña  | Al iniciar sesión va a…     |
|---------|------------------------|-------------|-----------------------------|
| ADMIN   | `admin@cine.example`   | `Cine2026!` | Panel de administración (`/admin`) |
| USUARIO | `usuario@cine.example` | `Cine2026!` | Cartelera (`/cartelera`)    |

También puede crear cuentas nuevas en `/registro`. El registro público siempre asigna el rol USUARIO.

## Estructura de paquetes

```
com.kratos.cine
├── domain        Entidades JPA: Rol, Usuario, Pelicula, Funcion, Reserva, EstadoReserva
├── repository    Interfaces Spring Data JPA (consultas derivadas y @Query)
├── service       Interfaces de la lógica de negocio y excepciones
├── serviceimpl   Implementaciones de la lógica (validaciones, cupos, cancelaciones)
├── controllers   Controladores web y manejo de errores
├── config        Seguridad (Spring Security) y configuración web
└── forms         Objetos de formulario validados (registro, contacto, reserva, usuario)

src/main/resources
├── templates     Vistas Thymeleaf (plantilla.html con encabezado, menú y pie)
├── static        CSS, JS y el tráiler animado (media/trailer.html)
└── messages.properties   Nombre y textos de la marca
```

## Funcionalidades

**Público**
- Inicio con un tráiler en `iframe`, las próximas funciones y los beneficios del cine.
- Cartelera con filtros por rango de fechas, género y parte del título. Solo muestra funciones futuras y activas de películas activas.
- Contacto con un formulario validado y una confirmación en pantalla.
- Registro e inicio de sesión.

**USUARIO**
- Reservar una o más entradas. El sistema valida que la cantidad sea positiva, que la función esté disponible y que haya cupo.
- *Mis reservas*: consultar el detalle y cancelar antes de que empiece la función. La reserva cancelada se conserva con estado `CANCELADA` y su cupo se libera.

**ADMIN**
- Panel con indicadores.
- Películas, funciones y usuarios: listar, consultar, crear, editar, desactivar y volver a activar.
- Nada se borra físicamente. Las películas y funciones se desactivan, así que se conserva el historial de reservas.

## Detalles técnicos

- **Contraseñas:** se guardan con BCrypt (`BCryptPasswordEncoder`, que acepta los hashes `$2y$` del script).
- **Cuentas desactivadas:** `activo = false` deshabilita la cuenta. Spring Security rechaza el inicio de sesión y muestra un aviso.
- **Rutas protegidas en el servidor:**
  - `/admin/**` requiere el rol ADMIN.
  - `/reservas/**` requiere el rol USUARIO.
  - Cada reserva se busca por `id` **y** por el correo del usuario autenticado, así que nadie puede ver ni cancelar reservas ajenas.
- **Reservas simultáneas:** antes de sumar las entradas confirmadas, el servicio bloquea la fila de la función con `@Lock(PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`). Si dos personas reservan a la vez, la segunda espera a que termine la primera y ve el cupo actualizado, por lo que nunca se supera la capacidad.
- **Consultas JPA:** `FuncionRepository.buscarCartelera` (`@Query` con visibilidad y filtros), `ReservaRepository.sumarEntradasPorEstado` (`@Query`), `PeliculaRepository.buscarGenerosActivos` (`@Query`) y varias consultas derivadas, por ejemplo `findByUsuarioEmailIgnoreCaseOrderByFechaCreacionDesc` y `findByIdAndUsuarioEmailIgnoreCase`.
