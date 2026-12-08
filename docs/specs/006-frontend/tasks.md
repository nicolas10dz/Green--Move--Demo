# Tareas — Spec 006

- [x] Revisar `environments/` y `proxy.conf.json` en `frontend/`.
- [x] Reemplazar carpetas heredadas en `app/features/` (`hotels`, `routes`, `tourist-sites`) por `trips`, `vehicles`, `tariffs`, `payments` y `metrics`.
- [x] Crear modelos TypeScript en `app/core/models/`.
- [x] Implementar `auth.interceptor.ts`, `auth.guard.ts` y `role.guard.ts` en `app/core/`.
- [x] Implementar servicios HTTP en `app/core/services/` conectados al contrato de la API.
- [x] Construir pantallas por rol en `app/features/` (`auth`, `home`, `trips`, `vehicles`, `tariffs`, `payments`, `metrics`, `notifications`, `ai-chat`).
- [x] Configurar rutas protegidas en `app.routes.ts` y validar compilación con `ng build`.
- [ ] Probar flujo completo contra el backend real y abrir Pull Request para revisión.