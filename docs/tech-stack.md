# Stack

## Backend
- Java 17
- Spring Boot 4.2.0 (Maven, con wrapper ./mvnw)
- API REST: spring-boot-starter-webmvc
- Persistencia: Spring Data JPA (Hibernate) con MySQL
- Validación: spring-boot-starter-validation
- Monitoreo: spring-boot-starter-actuator
- Base de datos: green_move, puerto 3306
- Pruebas: JUnit 5, Mockito y MockMvc (incluidos en los starters de prueba del pom.xml)

## Autenticación (módulo JWT)
- Tokens JWT: jjwt 0.12.6
- Cifrado de contraseñas: BCrypt con spring-security-crypto (sin Spring Security completo)
- Lombok

## Otros módulos
- Frontend: Angular
- Worker: Cloudflare Worker + SendGrid
- Agente de IA: Python, CrewAI, FastAPI