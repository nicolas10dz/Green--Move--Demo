# Arquitectura

## Backend (backend/)
- API REST en Spring Boot, puerto 8080, todas las rutas bajo /api.
- Paquete base: com.greenmove.api
  - controller: recibe las peticiones HTTP.
  - service: reglas de negocio.
  - repository: acceso a MySQL.
  - entity: tablas (usuarios, vehiculos, tarifas, viajes, pagos).
  - dto: objetos de entrada y salida de la API.
  - config: configuración (BCrypt, registro del filtro JWT, interceptor de roles y CORS).
  - filter: JwtValidationFilter valida el token en cada petición.
  - security: @RequiresRole e interceptor que revisa el rol del usuario.
  - enums: RolEnum (pasajero, conductor, administrador).
  - exception: errores y su formato de respuesta.
- Flujo: controller -> service -> repository -> MySQL.
- La base de datos green_move se crea con los scripts de backend/db/.
- El precio del viaje lo calcula el procedimiento almacenado calcular_precio_viaje.
- La configuración está en backend/src/main/resources/application.yaml; los secretos van en variables de entorno.
- Autenticación: el filtro JWT deja pasar solo login, registro y health; a los demás exige el header Authorization: Bearer <token> y guarda userId, rol y correo en la petición. Cada endpoint indica sus roles con @RequiresRole.

## Cómo se conecta el resto
- El frontend (Angular, puerto 4200) llama a http://localhost:8080/api (CORS habilitado).
- El agente de IA usa herramientas que hacen GET a la API del backend.
- El backend llama al Cloudflare Worker para enviar correos (spec 005).