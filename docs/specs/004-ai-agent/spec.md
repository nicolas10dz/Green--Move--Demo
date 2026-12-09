# Contrato del agente IA con CrewAI

## Objetivo

El módulo `ai-agent` expone un servicio FastAPI que recibe consultas en español desde el
frontend y las procesa con CrewAI. Las respuestas deben basarse exclusivamente en datos
reales obtenidos mediante herramientas HTTP `GET` desde el backend de Spring Boot.

El agente no debe simular respuestas, tarifas, viajes, métricas ni estados.

## Alcance actual

La implementación incluye:

- FastAPI como API HTTP.
- Pydantic para validar las solicitudes y respuestas.
- CrewAI con un agente de movilidad, una tarea y un flujo.
- Tres herramientas `GET`: tarifa activa, viajes de usuario y métricas.
- Datos de configuración obtenidos mediante variables de entorno.

Quedan fuera de este contrato los cambios en el backend, la interfaz Angular y los datos
de prueba o demostración.

## Endpoints

### `GET /health`

Permite comprobar que el proceso del agente está activo.

Respuesta:

```json
{
  "status": "ok"
}
```

### `POST /chat`

Recibe una consulta del usuario y devuelve una respuesta generada con CrewAI. Requiere
el header `Authorization: Bearer <JWT>` emitido por el backend.

Solicitud:

```json
{
  "message": "Texto de la consulta",
  "user_id": 1,
  "role": "PASAJERO"
}
```

Campos:

- `message`: texto obligatorio, sin espacios vacíos ni longitud cero.
- `user_id`: entero opcional utilizado para consultar viajes asociados a un usuario.
- `role`: texto opcional con el rol de usuario, sin validación fija en la especificación
  actual.

Respuesta:

```json
{
  "reply": "Respuesta basada en datos reales",
  "sources_used": []
}
```

Campos:

- `reply`: respuesta textual generada por el agente.
- `sources_used`: nombres de las herramientas consultadas. Debe representar las fuentes
  realmente utilizadas y no una lista fija de todas las herramientas disponibles.

## Herramientas disponibles

### `get_active_tariff`

Consulta la tarifa activa mediante `GET /api/tarifas/activa`. El endpoint requiere un
JWT válido de cualquier usuario autenticado.

### `get_user_trips`

Consulta `GET /api/viajes`, que devuelve los viajes permitidos para la identidad del JWT:
los del pasajero, los asignados al conductor o todos los viajes para un administrador.
Un administrador puede solicitar el filtro opcional `idUsuario` con un `user_id`
positivo. El backend rechaza ese filtro para los demás roles. El agente no debe usar el
`user_id` ni el `role` del cuerpo como autorización.

### `get_metrics`

Consulta las métricas generales mediante `GET /api/metricas`. El endpoint requiere un
JWT válido con rol administrador.

Las herramientas reenvían el header `Authorization: Bearer ...` recibido en `POST /chat`
al backend. El agente no debe sustituirlo por una credencial privilegiada configurada en
el servidor. El backend valida el JWT y aplica sus permisos. No se debe registrar ni
incluir el token en la respuesta del chat.

## Variables de entorno

- `LLM_API_KEY`: credencial del proveedor del modelo.
- `LLM_MODEL`: identificador del modelo utilizado por CrewAI.
- `BACKEND_BASE_URL`: URL base del backend de Spring Boot.
- `PORT`: puerto local del servidor FastAPI; debe tener un valor predeterminado válido
  en la ejecución.

Las variables sensibles no deben incluirse en archivos versionados ni registrarse en
ejemplos con valores reales.

## Comportamiento esperado

1. FastAPI valida el cuerpo de `POST /chat`.
2. La consulta se entrega al flujo `MobilityChatFlow`.
3. CrewAI selecciona únicamente las herramientas necesarias.
4. Las herramientas consumen datos reales del backend mediante `httpx`.
5. El agente reenvía el JWT del usuario; el backend aplica sus permisos y determina qué
   viajes y métricas puede consultar esa identidad.
6. FastAPI rechaza `/chat` sin un header Bearer antes de iniciar CrewAI.
7. Si falta otra configuración o falla una consulta, el agente debe explicar el problema
   sin inventar datos.
8. FastAPI devuelve una respuesta estructurada compatible con Pydantic y solo informa las
   herramientas que completaron exitosamente una consulta.

## Estados pendientes

- La validación en vivo requiere el backend ejecutándose, la base de datos disponible y un
  JWT válido; las pruebas unitarias no sustituyen esa verificación.
- La publicación de cambios requiere revisión del equipo.
