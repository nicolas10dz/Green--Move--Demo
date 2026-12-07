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

Recibe una consulta del usuario y devuelve una respuesta generada con CrewAI.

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

Consulta la tarifa activa mediante `GET` al backend usando la URL configurada en
`BACKEND_BASE_URL`.

### `get_user_trips`

Consulta los viajes de un usuario mediante `GET` al backend. Requiere un `user_id`
positivo.

### `get_metrics`

Consulta las métricas generales mediante `GET` al backend.

Las rutas concretas que expone Spring Boot son responsabilidad del contrato del backend
y no deben inventarse dentro de este documento.

## Variables de entorno

- `LLM_API_KEY`: credencial del proveedor del modelo.
- `LLM_MODEL`: identificador del modelo utilizado por CrewAI.
- `BACKEND_BASE_URL`: URL base del backend de Spring Boot.
- `BACKEND_SERVICE_TOKEN`: token opcional para autenticación entre servicios.
- `PORT`: puerto local del servidor FastAPI; debe tener un valor predeterminado válido
  en la ejecución.

Las variables sensibles no deben incluirse en archivos versionados ni registrarse en
ejemplos con valores reales.

## Comportamiento esperado

1. FastAPI valida el cuerpo de `POST /chat`.
2. La consulta se entrega al flujo `MobilityChatFlow`.
3. CrewAI selecciona únicamente las herramientas necesarias.
4. Las herramientas consumen datos reales del backend mediante `httpx`.
5. Si falta configuración, falta el identificador necesario o falla una consulta,
   el agente debe explicar el problema sin inventar datos.
6. FastAPI devuelve una respuesta estructurada compatible con Pydantic.

## Estados pendientes

- Validar el comportamiento contra endpoints reales del backend.
- Implementar pruebas automatizadas para el API, las herramientas y el flujo.
- Integrar el endpoint con Angular.
- Completar la documentación de ejecución y despliegue del módulo.
