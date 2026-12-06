# JWT en los microservicios existentes

No se añadió ningún microservicio. La carpeta `seguridad-jwt` y todas sus
dependencias locales se eliminaron. Cada microservicio tiene su configuración
en su propio paquete `security`; no depende del código ni del JAR de otro
microservicio para validar JWT.

## Flujo

Frontend/Postman → Gateway (8088) → microservicio correspondiente.

El Gateway verifica el JWT y el microservicio vuelve a comprobar firma,
caducidad, emisor y permisos. Usuarios genera el JWT durante el login. Los
microservicios utilizan Spring Security OAuth2 Resource Server (biblioteca de
Spring, no un servidor nuevo). Gateway conserva su filtro local.

No se aceptan cabeceras `X-Auth-*` como prueba de autenticación. Las rutas
públicas de catálogo, tallas, reseñas y soporte siguen públicas. Los movimientos,
historial/stock crítico, administración, pedidos, pagos y demás operaciones
privadas requieren un token auténtico y, cuando corresponde, rol administrador.

## Configuración y ejecución

Todos los procesos necesitan la misma `JWT_SECRET`, con al menos 32 bytes, y el
mismo emisor (`JWT_ISSUER`, por defecto `urbanstep`). Cada `application.properties`
incluye ahora un valor local por defecto para que los servicios arranquen sin
configuración adicional; en un despliegue real define `JWT_SECRET` como variable
de entorno (ese valor tiene prioridad y debe ser el mismo en todos los procesos).
No publiques la clave de producción ni la guardes en el repositorio.

Para fijar una clave propia en la sesión actual de PowerShell:

```powershell
$env:JWT_SECRET = "una-clave-propia-de-al-menos-32-bytes"
```

Si ya la guardaste como variable de usuario, puedes cargarla así:

```powershell
$env:JWT_SECRET = [Environment]::GetEnvironmentVariable("JWT_SECRET", "User")
```

Recarga los proyectos Maven en VS Code. Cada proyecto se puede compilar con su
propio `mvnw.cmd`; no se instala ninguna librería local adicional. Desde `Tienda`
se puede compilar el conjunto usando el `pom.xml` que enumera solo los proyectos
existentes:

```powershell
.\gateway\mvnw.cmd -f pom.xml -DskipTests install
```

Reinicia los servicios desde VS Code después de recompilar. El frontend sigue
llamando al Gateway. No inicies dos instancias del mismo servicio/puerto.

Pruebas de seguridad sin base de datos:

```powershell
.\gateway\mvnw.cmd -f pom.xml -pl gateway,usuarios,productos,pagos "-Dtest=Jwt*Test,GatewayApplicationTests,TokenInventarioServiceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

## Postman

1. Con **No Auth**, envía:

```http
POST http://localhost:8088/api/usuarios/login
Content-Type: application/json
```

```json
{"correo":"TU_CORREO","password":"TU_PASSWORD"}
```

2. Guarda el campo `token` en una variable local `jwt`. Selecciona
   **Authorization → Bearer Token → `{{jwt}}`**.
3. Con una cuenta ADMIN/ADMINISTRADOR prueba, siempre por Gateway:

```http
GET http://localhost:8088/api/usuarios
GET http://localhost:8088/api/inventario/critico
GET http://localhost:8088/api/pedidos/admin
GET http://localhost:8088/api/reportes/inventario
GET http://localhost:8088/api/resenas/pendientes
GET http://localhost:8088/api/soporte/admin/solicitudes
```

En una ruta privada: sin token, inventado, firma alterada o caducado → **401**.
Token de cliente sin el rol administrativo → **403**. Token auténtico con los
permisos necesarios → respuesta normal. Un ID inexistente puede dar 404 después
de autenticar; eso no es un error JWT.

Para comprobar que tampoco se puede saltar la autenticación usando un puerto
interno, una prueba de seguridad (no la forma habitual de consumir la API) es
`GET http://localhost:8084/api/usuarios` sin token: también debe dar 401.
La tienda pública puede consultarse sin JWT, de forma intencional.

## Llamadas internas

Los clientes HTTP existentes propagan el Bearer a sus dependencias. Cada destino
vuelve a validar el token. Pagos tiene `TokenInventarioService`, que emite una
credencial interna de 60 segundos, sin rol ADMIN y limitada al descuento de
inventario. No hay una ruta HTTP pública para emitir esa credencial.

La validación de autenticidad no sustituye la comprobación de propiedad de cada
pedido/carrito/pago. El logout local no revoca un JWT en otros clientes. Mantén
HTTPS y los puertos internos aislados en un despliegue real.

## Cambios de la reorganización solicitada

Rutas relativas a `Tienda/`. No se cambió ningún archivo del frontend.

### Revertidos/eliminados para las imágenes

- `productos/src/main/java/com/tiendazapatillas/productos/model/Zapatillas.java`:
  vuelve a `@Column(nullable = false, length = 500)`, sin `@Lob` ni `LONGTEXT`.
- Eliminados `productos/sql/` y su archivo `ampliar_imagen_url.sql`.
- Eliminada la prueba `productos/src/test/java/com/tiendazapatillas/productos/ImagenZapatillaPersistenceTest.java`.
- No se cambió el selector de fotografías ni se ejecutó un SQL para revertir datos.

### Seguridad local dentro de los servicios existentes

Configuraciones creadas/modificadas:

- `usuarios/src/main/java/com/example/usuarios/security/SecurityConfig.java`
- `productos/src/main/java/com/tiendazapatillas/productos/security/SecurityConfig.java`
- `carrito/carrito/src/main/java/com/example/carrito/security/SecurityConfig.java`
- `pedido/src/main/java/com/example/pedido/security/SecurityConfig.java`
- `pagos/src/main/java/com/tiendazapatillas/pagos/security/SecurityConfig.java`
- `envios/src/main/java/com/tiendazapatillas/envios/security/SecurityConfig.java`
- `reportes/src/main/java/com/example/reportes/security/SecurityConfig.java`
- `resenas/src/main/java/com/tiendazapatillas/resenas/security/SecurityConfig.java`
- `soporte/src/main/java/com/example/soporte/security/SecurityConfig.java`

Clases y prueba trasladadas al Gateway:

- `gateway/src/main/java/com/example/gateway/security/JwtVerifier.java`
- `gateway/src/main/java/com/example/gateway/security/JwtPolicy.java`
- `gateway/src/main/java/com/example/gateway/security/JwtVerificationFilter.java`
- `gateway/src/test/java/com/example/gateway/security/JwtVerificationFilterTest.java`

Adaptados para usar esas clases locales:

- `gateway/src/main/java/com/example/gateway/security/JwtService.java`
- `gateway/src/main/java/com/example/gateway/security/JwtAuthenticationFilter.java`
- `gateway/src/main/java/com/example/gateway/security/GatewaySecurityConfig.java`
- `gateway/src/test/java/com/example/gateway/GatewayApplicationTests.java`

Clientes y credenciales internos:

- `pagos/src/main/java/com/tiendazapatillas/pagos/client/JwtPropagation.java`
- `pagos/src/main/java/com/tiendazapatillas/pagos/security/TokenInventarioService.java`
- `pagos/src/main/java/com/tiendazapatillas/pagos/PagosApplication.java`
- `pagos/src/main/java/com/tiendazapatillas/pagos/client/InventarioClient.java`
- `pagos/src/test/java/com/tiendazapatillas/pagos/client/JwtPropagationTest.java`
- `pagos/src/test/java/com/tiendazapatillas/pagos/security/TokenInventarioServiceTest.java`
- `reportes/src/main/java/com/example/reportes/client/JwtPropagation.java`
- `reportes/src/main/java/com/example/reportes/client/PedidoClient.java`
- `reportes/src/main/java/com/example/reportes/client/ProductoClient.java`
- `resenas/src/main/java/com/tiendazapatillas/resenas/client/JwtPropagation.java`
- `resenas/src/main/java/com/tiendazapatillas/resenas/client/PedidoClient.java`
- `carrito/carrito/src/main/java/com/example/carrito/client/FeignAuthConfig.java`
- `soporte/src/main/java/com/example/soporte/client/FeignAuthConfig.java`

También:

- Eliminado `usuarios/src/main/java/com/example/usuarios/security/JwtAuthenticationFilter.java`;
  Spring Security valida el Bearer directamente y no consume identidad de headers.
- Actualizado `usuarios/src/test/java/com/example/usuarios/security/JwtIdentityFilterTest.java`.
- Creado `productos/src/test/java/com/tiendazapatillas/productos/security/JwtSecurityTest.java`,
  únicamente para comprobar autenticación y permisos, sin modificar datos reales.
- Actualizados `gateway/pom.xml`, `usuarios/pom.xml`, `productos/pom.xml`,
  `carrito/carrito/pom.xml`, `pedido/pom.xml`, `pagos/pom.xml`, `envios/pom.xml`,
  `reportes/pom.xml`, `resenas/pom.xml`, `soporte/pom.xml` y `pom.xml` raíz.
- Eliminada toda la carpeta `seguridad-jwt/`, incluidas fuentes y compilados.
- Actualizado este archivo `JWT-POSTMAN.md`.
