# Tareas — Spec 006

- [ ] Revisar `environments/` y `proxy.conf.json` en `frontend/`.
- [ ] Reemplazar carpetas heredadas en `app/features/` (`hotels`, `routes`, `tourist-sites`) por `trips`, `vehicles`, `tariffs`, `payments` y `metrics`.
- [ ] Crear modelos TypeScript en `app/core/models/`.
- [ ] Implementar `auth.interceptor.ts`, `auth.guard.ts` y `role.guard.ts` en `app/core/`.
- [ ] Implementar servicios HTTP en `app/core/services/` conectados al contrato de la API.
- [ ] Construir pantallas por rol en `app/features/` (`auth`, `home`, `trips`, `vehicles`, `tariffs`, `payments`, `metrics`, `notifications`, `ai-chat`).
- [ ] Configurar rutas protegidas en `app.routes.ts` y validar compilación con `ng build`.
- [ ] Probar flujo completo contra el backend real y abrir Pull Request para revisión.