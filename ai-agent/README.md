# Agente IA de Green Move

Servicio FastAPI con CrewAI para conversación general y consultas de Green Move. Las
respuestas sobre datos operativos utilizan fuentes reales del backend de Spring Boot.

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
- `PORT`: puerto del servidor FastAPI. El valor predeterminado es `8000`.

`POST /chat` requiere el JWT del usuario en el header `Authorization: Bearer ...`. El
interceptor de Angular lo envía y el agente lo reenvía al backend para que Spring Boot
aplique sus permisos. El agente no usa credenciales de servidor como respaldo. Las
métricas requieren rol administrador. Los viajes se filtran según la identidad del JWT;
el filtro `idUsuario` solo está permitido para administradores.

## Ejecución

```powershell
python -m uvicorn src.main:app --host 0.0.0.0 --port 8000 --reload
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
  "reply": "Respuesta del agente",
  "sources_used": []
}
```

## Herramientas

- `get_active_tariff`: consulta la tarifa activa.
- `get_user_trips`: consulta los viajes permitidos para la identidad autenticada.
- `get_metrics`: consulta métricas generales.

Las herramientas requieren que `BACKEND_BASE_URL` esté configurada y devuelven errores
transparentes cuando el backend no está disponible o la configuración es incompleta.
El cuerpo de chat (`user_id` y `role`) es contexto, no una credencial; el backend determina
la identidad y los permisos a partir del JWT.
Las preguntas generales pueden contestarse sin consultar el backend. Las preguntas sobre
tarifas, viajes o métricas deben basarse en las fuentes disponibles y respetar los permisos
del usuario; el agente no debe inventar datos del sistema.

## Seguridad

- No confirmar `.env`.
- No incluir claves reales en ejemplos, código, documentación o commits.
- Enviar el JWT del usuario en el header Bearer; no configurar credenciales privilegiadas
  del backend dentro del agente.

## Estado y pendientes

La integración Angular y las pruebas unitarias del agente están implementadas. Las
pruebas validan las rutas reales, los filtros permitidos, el reenvío del JWT, el flujo y
las fuentes reportadas.

Ejecuta las pruebas desde la raíz del repositorio:

```powershell
cd ai-agent
python -m unittest discover -s tests -v
```

Para validar la integración de extremo a extremo, ejecuta Spring Boot conectado a la base
de datos y llama `/chat` con un JWT válido. La prueba en vivo no se sustituye con las
pruebas unitarias. `GET /health` permanece público.
