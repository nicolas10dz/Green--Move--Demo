# Plan Técnico — Spec 004

## 1. Estructura propuesta en `ai-agent/`
- `src/main.py`: punto de entrada que inicializa la app FastAPI y carga variables con `python-dotenv`.
- `src/api/routes/`: router con el endpoint `POST /chat`.
- `src/schemas/`: modelos Pydantic para request y response del chat.
- `src/tools/`: herramientas HTTP con `httpx` (`active_tariff_tool.py`, `user_trips_tool.py`, `metrics_tool.py`).
- `src/crew/` (o `src/flows/`): configuración de `LLM`, `Agent`, `Task`, `Crew` y `Flow`.
- `.env.example`: plantilla de variables (`LLM_API_KEY`, `LLM_MODEL`, `BACKEND_BASE_URL`, y opcionalmente `BACKEND_SERVICE_TOKEN` si aplica).

## 2. Flujo de ejecución
1. Angular envía una consulta al endpoint `POST /chat` del agente.
2. FastAPI valida el cuerpo con un esquema Pydantic e invoca el `Flow` / `Crew`.
3. El `Agent` decide qué herramienta `GET` ejecutar según la pregunta del usuario.
4. La herramienta llama con `httpx` al backend desplegado y devuelve los datos reales.
5. El agente redacta la respuesta final basada en esos datos y FastAPI la retorna a Angular.