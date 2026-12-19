# EnvaControl

Sistema web de almacén y precios por cliente para Envaplas (Proyecto Integrador, grupo Beta).
Java 21 · Spring Boot 3.3 (MVC) · Spring Security · Thymeleaf + Bootstrap · MySQL 8.4 (Docker opcional) · Maven.

## Cómo arrancar
1. Configurar MySQL 8.4. Para usar Docker: `docker compose up -d` (puerto del host 3307). Para MySQL instalado en Windows: iniciar el servicio MySQL y ejecutar:
   ```sql
   CREATE DATABASE envacontrol CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
   CREATE USER 'envacontrol'@'localhost' IDENTIFIED BY 'envacontrol';
   GRANT ALL PRIVILEGES ON envacontrol.* TO 'envacontrol'@'localhost';
   FLUSH PRIVILEGES;
   ```
2. Si usa Docker, ejecutar con `DB_PORT=3307` (PowerShell: `$env:DB_PORT="3307"`). Si usa MySQL local en el puerto estándar, no necesita cambiar `DB_PORT` (por defecto 3306). Usuario/clave por defecto: `envacontrol`.
3. `mvn spring-boot:run` — Flyway crea las tablas y, en el perfil `dev` (por defecto), carga datos de prueba.
4. Abrir http://localhost:8080 (pide iniciar sesión; usuarios de prueba más abajo).

Pruebas: `mvn test`. Las pruebas de `service/` y `model/` no necesitan base de datos; `EnvaControlApplicationTests` sí (MySQL del paso 1).
Para empezar de cero: `docker compose down -v` y volver a levantar.

## Sprint 2: historias implementadas
| Historia | Pantalla | Código principal |
|---|---|---|
| HU-01 Productos y presentaciones | `/productos` | `ProductoController`, `ProductoService` |
| HU-02 Clientes | `/clientes` | `ClienteController`, `ClienteService` |
| HU-03 Precio por cliente | `/precios` | `PrecioController`, `PrecioService` |
| HU-04 Historial de precios | `/precios/historial` | `PrecioController`, `PrecioService` |
| HU-05 Ingresos de producción | `/inventario`, `/inventario/ingreso` | `InventarioController`, `InventarioService` |
| HU-06 Salidas y kardex | `/inventario/salida`, `/inventario/kardex/{productoId}` | `InventarioController`, `InventarioService` |
| HU-07 Alerta de stock mínimo | `/inventario/alertas` | `InventarioController`, `InventarioService`, `Producto.enAlerta()` |
| HU-08 Inicio de sesión con roles | `/login` | `SecurityConfig`, `UsuarioDetailsService`, `LoginController` |

Pendiente (Sprint 3): HU-09 carga inicial desde Excel.

## Usuarios y roles (HU-08)
Usuarios de prueba (perfil dev, `db/seed/V4__usuarios_prueba.sql`; las claves se guardan como hash BCrypt):

| Usuario | Clave | Rol | Puede |
|---|---|---|---|
| `admin` | `admin123` | Administrador | Todo |
| `ventas` | `ventas123` | Ventas | Clientes y precios; productos e inventario solo lectura |
| `almacen` | `almacen123` | Almacén | Productos e inventario (registrar ingresos); no ve clientes ni precios |

Cada ingreso o salida de stock guarda el usuario que lo registró. En un entorno real no se cargan estos usuarios: se crea el administrador inicial con un `INSERT` en la tabla `usuario` usando una clave propia en BCrypt.

## HU-06 y HU-07 (Sprint 3)
- HU-06 descuenta del stock las unidades equivalentes a la presentación elegida. Si no hay stock suficiente, rechaza la operación y no guarda el movimiento. El kardex muestra los movimientos del producto con fecha, tipo, cantidad, unidades, stock resultante, usuario y observación.
- HU-07 permite configurar el stock mínimo en el formulario del producto. La alerta se activa cuando `stock_unidades <= stock_minimo`; el listado está en `/inventario/alertas`.
- El stock siempre se almacena en unidades base, aunque el usuario registre paquetes o millares.

## Datos de prueba (perfil dev)
`db/seed/V2__datos_prueba.sql`: 4 productos (2 botellas y 2 tapas) con presentaciones, y 3 clientes ficticios. No hay precios ni stock: se registran desde las pantallas (HU-03 y HU-05).
En un entorno real, arrancar con otro perfil (`--spring.profiles.active=prod`) para no cargarlos.

## Estructura (MVC en capas)
- `controller/` recibe la petición y devuelve la vista.
- `service/` reglas de negocio.
- `repository/` acceso a MySQL (Spring Data JPA).
- `model/` entidades.
- `dto/` formularios con validaciones.
- `resources/templates/` vistas Thymeleaf · `resources/static/` CSS.
- `resources/db/migration/` scripts SQL versionados: un cambio de tabla es un `V3__...sql` nuevo; no se edita un script ya aplicado.


## Tarjetas
EC-01 proyecto base · EC-02 modelo de datos · EC-03 HU-01 · EC-04 HU-05 · EC-05 HU-02 · EC-06 HU-03 · EC-07 HU-04 · EC-08 y EC-09 pruebas · HU-08 seguridad (`SecurityConfig`, tabla de usuarios V3).
