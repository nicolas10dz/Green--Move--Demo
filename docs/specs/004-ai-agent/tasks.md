# Tareas — Spec 004

- [x] Revisar la estructura actual de `ai-agent/` y sus dependencias.
- [x] Crear `.env.example` sin valores reales.
- [x] Crear esquemas Pydantic de entrada y salida para el chat.
- [x] Implementar herramientas HTTP `GET` con `httpx`.
- [x] Configurar `LLM`, `Agent`, `Task`, `Crew` y `Flow` con CrewAI.
- [x] Crear el router en `src/api/routes` y el arranque desde `src/main.py`.
- [x] Integrar `POST /chat` con Angular.
- [x] Alinear rutas, filtros y autenticación de las herramientas con los controladores reales de Spring Boot.
- [x] Registrar en `sources_used` únicamente las herramientas consultadas exitosamente.
- [x] Completar pruebas unitarias del API, las herramientas y el flujo, y ejecutarlas.
- [x] Actualizar la documentación de ejecución y autenticación con JWT.
- [x] Permitir conversación general sin relajar la autenticación ni la veracidad de los datos de Green Move; añadir pruebas de instrucciones y respuesta.
- [x] Validar en vivo las llamadas a Spring Boot con la base disponible y JWTs válidos.
- [ ] Abrir Pull Request para revisión del equipo.
