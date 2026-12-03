# Plan 000

## Requisito previo
- MySQL instalado y en marcha, con la base vacía: CREATE DATABASE green_move;
- Java 17 y las variables de entorno DB_PASSWORD y JWT_SECRET definidas (JWT_SECRET en Base64: openssl rand -base64 32).

## Backend (backend/)
- GreenMoveApplication.java ya existe en com.greenmove.api (clase con @SpringBootApplication y main).
- Revisar application.yaml: URL jdbc:mysql://localhost:3306/green_move, usuario y clave por variables de entorno (DB_PASSWORD ya existe), puerto 8080.
- Crear HealthController en com.greenmove.api.controller con GET /api/health que devuelve { "status": "ok" }. Esta ruta ya está excluida del filtro JWT.
- Sin dependencias nuevas.

## Pruebas
- test: HealthControllerTest con @WebMvcTest y MockMvc: GET /api/health devuelve 200 y { "status": "ok" } (no necesita base de datos). Como el filtro y el interceptor se cargan en @WebMvcTest, simular JwtService con @MockitoBean.

## Verificación manual
- ./mvnw spring-boot:run y abrir http://localhost:8080/api/health.
- Buscar "DB_PASSWORD" y la contraseña real en el repo: solo debe aparecer ${DB_PASSWORD}.