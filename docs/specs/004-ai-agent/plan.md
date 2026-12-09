# Plan Técnico — Spec 004

## 1. Objetivo

Completar el agente FastAPI/CrewAI para que consulte exclusivamente datos reales del
backend y respete la autenticación y autorización ya implementadas en Spring Boot.

## 2. Contrato verificado con el backend

- `GET /api/tarifas/activa`: cualquier usuario autenticado.
- `GET /api/viajes`: lista según el usuario y rol del JWT. El parámetro opcional
  `idUsuario` solo puede usarlo un administrador.
- `GET /api/metricas`: solo administrador.
- Los tres endpoints requieren `Authorization: Bearer <JWT>`. El backend no implementa
  autenticación con un token de servicio genérico.

`POST /chat` requiere el header `Authorization: Bearer ...`; las herramientas reenvían ese
header a Spring Boot. El agente no usa credenciales privilegiadas propias como respaldo.
El cuerpo de chat (`user_id` y `role`) no concede permisos; estos los determina el backend
a partir del token.

## 3. Implementación

1. Rechazar solicitudes a `/chat` sin un header Bearer y añadir almacenamiento por
   contexto de solicitud para propagar el JWT entrante a las llamadas HTTP del agente.
2. Alinear `get_user_trips` con `GET /api/viajes`: no filtrar usuarios comunes por un
   parámetro inexistente; enviar `idUsuario` únicamente cuando el rol indicado solicite
   viajes de un usuario y dejar que el backend haga cumplir el rol real del JWT.
3. Registrar una fuente únicamente después de una respuesta HTTP exitosa.
4. Mantener la validación Pydantic existente y la respuesta estructurada de `/chat`.
5. Actualizar README y `.env.example` para documentar URL, JWT y pruebas sin incluir
   credenciales ni un token de servicio que el backend no soporta.

## 4. Pruebas

- Unitarias con `unittest` y `unittest.mock`, sin llamadas de red ni dependencias nuevas:
  - validación de mensaje e `user_id`;
  - rechazo de solicitudes de chat sin Bearer;
  - rutas, query params y reenvío del JWT en cada herramienta;
  - ausencia de registro de fuente en errores HTTP/de conexión;
  - `sources_used` limitado a las herramientas exitosas de la solicitud;
  - respuesta del flujo CrewAI.
- Ejecutar `python -m unittest discover -s tests -v` desde `ai-agent/`.
- Verificación en vivo separada: arrancar Spring Boot conectado a la base descargada y
  probar cada endpoint con JWTs de pasajero y administrador. No declarar esta verificación
  completada sin haber ejecutado esas llamadas.

## 5. Fuera de alcance

- Cambios en el backend, el esquema de base de datos o Angular.
- Crear un mecanismo nuevo de autenticación entre servicios.
- Agregar dependencias.
- Abrir un Pull Request sin solicitud explícita.
