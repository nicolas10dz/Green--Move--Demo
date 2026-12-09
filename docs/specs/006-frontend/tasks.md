# Tareas — Spec 006

- [x] Revisar `environments/` y `proxy.conf.json` en `frontend/`.
- [x] Reemplazar carpetas heredadas en `app/features/` (`hotels`, `routes`, `tourist-sites`) por `trips`, `vehicles`, `tariffs`, `payments` y `metrics`.
- [x] Crear modelos TypeScript en `app/core/models/`.
- [x] Implementar `auth.interceptor.ts`, `auth.guard.ts` y `role.guard.ts` en `app/core/`.
- [x] Implementar servicios HTTP en `app/core/services/` conectados al contrato de la API.
- [x] Construir pantallas por rol en `app/features/` (`auth`, `home`, `trips`, `vehicles`, `tariffs`, `payments`, `metrics`, `notifications`, `ai-chat`).
- [x] Configurar rutas protegidas en `app.routes.ts` y validar compilación con `ng build`.
- [x] Aplicar identidad visual responsive basada en `GreenMove.zip` a las pantallas existentes, sin cambiar sus flujos ni introducir datos simulados; validar compilación, vista de acceso y ancho móvil.
- [x] Crear inicio público propio en `/` con descripción del servicio y accesos funcionales a inicio de sesión y registro.
- [ ] Integrar el chat existente del agente IA en el panel autenticado y validar una conversación desde `/home`.
- [ ] Probar flujo completo contra el backend real y abrir Pull Request para revisión.