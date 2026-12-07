# Tareas — Spec 004

- [x] Revisar la estructura actual de `ai-agent/` y sus dependencias.
- [x] Crear `.env.example` sin valores reales.
- [x] Crear esquemas Pydantic de entrada y salida para el chat.
- [x] Implementar herramientas `GET` con `httpx` apuntando a `BACKEND_BASE_URL`.
- [x] Configurar `LLM`, `Agent`, `Task`, `Crew` y `Flow` con CrewAI.
- [x] Crear el router en `src/api/routes` y el arranque desde `src/main.py`.
- [ ] Validar el contrato completo con los endpoints reales del backend.
- [ ] Añadir pruebas automatizadas del agente y sus herramientas.
- [ ] Integrar `POST /chat` con Angular.
- [ ] Registrar en `sources_used` únicamente las herramientas realmente utilizadas.
- [ ] Abrir Pull Request para revisión del compañero.