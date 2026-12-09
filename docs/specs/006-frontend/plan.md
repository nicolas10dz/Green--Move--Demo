# Plan Técnico — Spec 006

## 1. Organización de carpetas en `frontend/src/`
- `environments/environment.ts` y `environments/environment.development.ts`: URLs base de la API backend y del agente de IA.
- `proxy.conf.json`: redirección en desarrollo local hacia el backend local.
- `app/core/`:
  - `models/`: interfaces TypeScript (`user.model.ts`, `vehicle.model.ts`, `tariff.model.ts`, `trip.model.ts`, `payment.model.ts`, `metric.model.ts`, `notification.model.ts`, `chat.model.ts`).
  - `services/`: servicios HTTP (`auth.service.ts`, `user.service.ts`, `vehicle.service.ts`, `tariff.service.ts`, `trip.service.ts`, `payment.service.ts`, `metric.service.ts`, `notification.service.ts`, `ai-chat.service.ts`).
  - `interceptors/auth.interceptor.ts`: adjunta el token JWT en cada petición saliente.
  - `guards/auth.guard.ts` y `guards/role.guard.ts`: controlan acceso autenticado y por rol.
- `app/features/`:
  - `public-home/`, `auth/`, `home/`, `trips/`, `vehicles/`, `tariffs/`, `payments/`, `metrics/`, `notifications/`, `ai-chat/`.
- `app/shared/`: componentes, directivas y pipes reutilizables.

## 2. Flujo de integración
1. El usuario inicia sesión en `auth` y guarda su token JWT y perfil.
2. `auth.interceptor.ts` incluye el token en todas las llamadas a Spring Boot.
3. Las pantallas de `features/` consumen los servicios de `core/services/` y muestran respuestas reales (incluyendo confirmaciones de correo en `notifications` y respuestas del agente en `ai-chat`).
4. El panel autenticado integra el chat existente del agente para probarlo desde el inicio de sesión.

## 3. Presentación visual
- Aplicar una capa de estilos global para la paleta, tipografía, fondo, navegación, superficies, formularios, botones, mensajes y adaptación móvil.
- Reutilizar únicamente recursos de marca/fotografía incluidos en el ZIP de referencia y almacenarlos en `frontend/public/assets/`.
- Crear una página de bienvenida pública propia para `/`, con accesos a login y registro y llamada principal a iniciar sesión antes de solicitar un viaje.
- Mantener los flujos de negocio existentes; presentar estados vacíos, errores y resultados sin agregar contenido ficticio ni copiar marca/textos/diseño de terceros.

## 4. Pruebas
- Ejecutar `npm run build` en `frontend/` para validar compilación Angular.
- Iniciar `npm start` y comprobar que `/` carga, que sus accesos navegan a `/login` y `/register`, y que la página pública es responsive.
- Con un usuario autenticado y el agente disponible, enviar una consulta desde `/home` y verificar la respuesta real; comprobar también que los estados de carga y error no simulan respuestas.
- Ejecutar `npm run build` después de integrar el chat en `/home`.