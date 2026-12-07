# Agente IA de Green Move

Servicio FastAPI con CrewAI que responde consultas sobre movilidad utilizando datos
reales obtenidos del backend de Spring Boot.

## Requisitos

- Python compatible con las dependencias de `requirements.txt`.
- Credenciales válidas para el proveedor configurado en `LLM_MODEL`.
- Una instancia accesible del backend de Spring Boot.

## Instalación

Desde la raíz del repositorio:

```powershell
cd ai-agent
python -m venv .venv
.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
Copy-Item .env.example .env
```

Completa `.env` sin subir credenciales ni valores privados al repositorio.

## Variables de entorno

- `LLM_API_KEY`: credencial del proveedor del modelo.
- `LLM_MODEL`: identificador del modelo utilizado por CrewAI.
- `BACKEND_BASE_URL`: URL base accesible del backend de Spring Boot.
- `BACKEND_SERVICE_TOKEN`: token opcional para autenticación entre servicios.
- `PORT`: puerto del servidor FastAPI. El valor predeterminado es `8000`.

## Ejecución

```powershell
python src\main.py
```

El servidor se inicia por defecto en `http://localhost:8000`.

## Endpoints

### `GET /health`

Comprueba que el servicio está activo.

### `POST /chat`

Ejemplo de solicitud:

```json
{
  "message": "¿Cuál es la tarifa activa?",
  "user_id": null,
  "role": "PASAJERO"
}
```

Ejemplo de respuesta:

```json
{
  "reply": "Respuesta basada en datos obtenidos del backend",
  "sources_used": []
}
```

## Herramientas

- `get_active_tariff`: consulta la tarifa activa.
- `get_user_trips`: consulta viajes por `user_id`.
- `get_metrics`: consulta métricas generales.

Las herramientas requieren que `BACKEND_BASE_URL` esté configurada y devuelven errores
transparentes cuando el backend no está disponible o la configuración es incompleta.

## Seguridad

- No confirmar `.env`.
- No incluir claves reales en ejemplos, código, documentación o commits.
- Mantener `BACKEND_SERVICE_TOKEN` vacío si el backend no requiere autenticación.

## Estado y pendientes

El agente y sus componentes principales están implementados. Antes de considerarlo
integrado, es necesario validar las herramientas contra el backend real, ejecutar pruebas
automatizadas y conectar el servicio desde Angular.
