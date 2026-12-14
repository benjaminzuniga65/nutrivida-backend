# NutriVida — Backend (Spring Boot + MySQL + JWT)

API REST de la Clínica Nutricional NutriVida (Temuco). Guarda planes, usuarios y reservas en MySQL, expone el CRUD con Swagger y protege los recursos con JWT y roles `USER` / `ADMIN`.

El frontend React está en el repositorio `nutrivida-react` y consume esta API con Axios.

## Tecnologías

| Pieza | Versión | Para qué |
|---|---|---|
| Java | 17 o superior (probado para JDK 25) | Lenguaje |
| Spring Boot | 3.5.16 | Web, JPA, validación y seguridad |
| MySQL | 8 (o MariaDB de XAMPP) | Base de datos |
| Spring Data JPA / Hibernate | (incluido) | Entidades y repositorios |
| Spring Security + JJWT 0.12.7 | | Login con JWT, roles y BCrypt |
| springdoc-openapi 2.8.14 | | Swagger UI |
| JUnit 5 + MockMvc + H2 | (solo pruebas) | Pruebas de integración |

## Cómo ejecutarlo (IntelliJ IDEA)

Se ejecutan tres componentes por separado: **MySQL** (puerto 3306), **backend** en IntelliJ (8080) y **frontend** en VS Code (5173).

1. **Levantar MySQL**
   - **Opción A, XAMPP (la que usamos):** abrir el *XAMPP Control Panel* y apretar *Start* en **Apache** y **MySQL**.
   - **Opción B, MySQL Server 8:** iniciar el servicio de Windows (`MySQL84` o `MySQL80`).
   - Usar solo una de las dos: ambas ocupan el puerto 3306.
2. **Crear y poblar la base**
   - **XAMPP:** entrar a <http://localhost/phpmyadmin> → pestaña *Importar* → elegir `database/nutrivida_xampp.sql` → *Importar*.
   - **MySQL Server:** ejecutar `database/nutrivida.sql` (MySQL Workbench o `mysql -u root -p < database/nutrivida.sql`).
   - Si se te olvida, igual funciona: la app crea la base y las tablas sola y carga los datos de prueba (`DatosIniciales.java`).
3. **Revisar usuario y clave de MySQL** en `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=${DB_USUARIO:root}
   spring.datasource.password=${DB_CLAVE:}
   ```
   Viene listo para XAMPP (root sin contraseña). Si tu MySQL tiene contraseña, escríbela después de los dos puntos, por ejemplo `${DB_CLAVE:root}`.
4. **Abrir el proyecto** en IntelliJ: *File > Open* → seleccionar la carpeta `nutrivida-backend` (la que tiene `pom.xml`). Esperar a que Maven descargue las dependencias.
5. **Ejecutar** `NutrividaBackendApplication.java` (botón ▶). Debe aparecer `Tomcat started on port 8080`.
6. Abrir **Swagger**: <http://localhost:8080/swagger-ui.html>
7. **Levantar el frontend** (repositorio `nutrivida-react`, en VS Code): `npm install` y luego `npm run dev`. Abrir <http://localhost:5173>.

Por consola (sin IntelliJ): `mvn spring-boot:run`

### Pruebas de integración
`mvn test` (o clic derecho en `src/test/java` > *Run 'All Tests'*). Usan una base H2 en memoria, no necesitan MySQL encendido.

## Usuarios de prueba

| Correo | Contraseña | Rol |
|---|---|---|
| admin@duocuc.cl | Admin1234 | ADMIN |
| paciente@gmail.com | Paciente123 | USER |
| camila@gmail.com | Camila1234 | USER (solo si se ejecutó el script SQL) |
| diego.munoz@outlook.com, valentina@duocuc.cl, matias.gonzalez@gmail.com | Paciente123 | USER (solo con `nutrivida_xampp.sql`) |

## Probar en Swagger

1. `POST /api/auth/login` → *Try it out* → ejecutar con el usuario admin.
2. Copiar el valor de `accessToken` de la respuesta.
3. Botón **Authorize** (arriba a la derecha) → pegar el token → *Authorize*.
4. Ahora se pueden ejecutar los endpoints protegidos. Para ver un **403**, repetir con `paciente@gmail.com` e intentar `POST /api/planes`.

## Endpoints

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/registro` | Público | Crea una cuenta con rol USER |
| POST | `/api/auth/login` | Público | Entrega `accessToken` (JWT 15 min) y `refreshToken` (7 días) |
| POST | `/api/auth/refresh` | Público (con refresh token) | Renueva los tokens (el refresh token usado se invalida) |
| POST | `/api/auth/logout` | Público (con refresh token) | Cierra la sesión: borra el refresh token |
| GET | `/api/auth/me` | USER, ADMIN | Datos del dueño del token |
| GET | `/api/planes` | Público | Lista el catálogo |
| GET | `/api/planes/{id}` | Público | Un plan |
| POST | `/api/planes` | ADMIN | Crea un plan |
| PUT | `/api/planes/{id}` | ADMIN | Actualiza un plan |
| DELETE | `/api/planes/{id}` | ADMIN | Elimina un plan |
| POST | `/api/reservas` | USER, ADMIN | Confirma el carrito (el total lo calcula el backend) |
| GET | `/api/reservas/mias` | USER, ADMIN | Reservas propias |
| GET | `/api/reservas` | ADMIN | Todas las reservas |
| PUT | `/api/reservas/{id}/estado` | ADMIN | Cambia a CONFIRMADA / ATENDIDA / ANULADA |
| DELETE | `/api/reservas/{id}` | ADMIN | Elimina una reserva |
| GET | `/api/usuarios` | ADMIN | Lista usuarios |
| PUT | `/api/usuarios/{id}/rol` | ADMIN | Cambia el rol (USER ↔ ADMIN) |
| DELETE | `/api/usuarios/{id}` | ADMIN | Elimina un usuario y sus reservas |

Códigos de respuesta: `200` OK · `201` creado · `204` sin contenido · `400` datos inválidos o regla de negocio · `401` sin token / token inválido o expirado · `403` el rol no tiene permiso · `404` no existe · `409` duplicado.

## Estructura

```
src/main/java/cl/duoc/nutrivida/
  NutrividaBackendApplication.java   punto de entrada
  config/      SecurityConfig (reglas por rol, CORS, BCrypt), OpenApiConfig (Swagger), DatosIniciales
  controller/  AuthController, PlanController, ReservaController, UsuarioController   (capa REST)
  service/     AuthService, PlanService, ReservaService, UsuarioService, RefreshTokenService (lógica de negocio)
  repository/  interfaces JpaRepository (acceso a MySQL)
  model/       entidades JPA: Usuario, Plan, Reserva, DetalleReserva, RefreshToken + enums Rol y EstadoReserva
  dto/         objetos que entran/salen por la API (records): LoginRequest, AuthResponse, UsuarioDTO...
  security/    JwtService (crear/verificar JWT), JwtAuthFilter (lee el header), UsuarioDetailsService
  exception/   excepciones propias + ManejadorGlobalErrores (errores en JSON)
database/nutrivida.sql   script para crear y poblar la base
```

Flujo de una petición: **Controller** (recibe y valida el JSON) → **Service** (reglas de negocio) → **Repository** (SQL vía JPA) → **MySQL**.

## Reglas de negocio implementadas

- Los precios de una reserva se leen desde la BD; el navegador solo envía `planId` y `sesiones`.
- Si el mismo plan viene repetido en el carrito, se suman sus sesiones (máx. 20 por plan).
- No se pueden crear dos planes con el mismo nombre (409).
- Al eliminar un plan, las reservas antiguas se conservan con el nombre y precio pagados (`plan_id` queda NULL).
- El registro siempre crea rol USER; se exige ser mayor de 18 años y correo no repetido.
- Un ADMIN no puede quitarse su propio rol ni eliminar su propia cuenta.
- Las contraseñas se guardan con BCrypt y nunca se devuelven en las respuestas.

## Problemas comunes

| Síntoma | Solución |
|---|---|
| `Access denied for user 'root'@'localhost'` | Usuario/clave de MySQL incorrectos en `application.properties` |
| `Communications link failure` | MySQL no está encendido |
| `Port 8080 was already in use` | Cerrar la otra app o cambiar `server.port` (y `VITE_API_URL` en el frontend) |
| El frontend muestra "No se pudo conectar con el servidor" | El backend no está corriendo |
| Error CORS en la consola del navegador | El frontend debe abrirse en `http://localhost:5173` |
