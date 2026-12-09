# Spec 006: Aplicación Frontend en Angular (Green Move)

## 1. Propósito
Construir la interfaz web en Angular para que pasajeros, conductores y administradores operen el ciclo completo de movilidad sostenible de **Green Move**, conectada al backend real en Spring Boot y al agente de IA en FastAPI/CrewAI.

## 1.1 Presentación visual
- Aplicar a las pantallas existentes una identidad visual inspirada en el material de referencia `GreenMove.zip`: tonos de bosque oscuro, verde brillante, fotografía ambiental, marca y tarjetas con contraste.
- Mantener una interfaz responsive, legible y accesible en escritorio y móvil, incluidos formularios, botones, mensajes, listas y estados de viaje.
- Conservar los flujos, permisos, textos funcionales y datos reales ya conectados; el rediseño no añade módulos ni datos simulados.

## 1.2 Inicio público
- La ruta `/` muestra una página pública de Green Move con navegación a iniciar sesión y registrarse.
- La composición puede inspirarse en patrones comunes de páginas de movilidad (navegación sencilla, presentación del servicio y llamada a la acción), pero debe tener identidad, textos y recursos propios de Green Move.
- La acción principal dirige a iniciar sesión para pedir un viaje; el registro permite elegir el rol existente.
- No mostrar mapas, cotizaciones, campos de viaje no conectados, indicadores inventados ni promesas de servicios que no estén en el producto.

## 2. Alcance funcional por rol
- **Todos los roles (`auth`, `home`, `notifications`, `ai-chat`):**
  - Registro e inicio de sesión (`POST /auth/register`, `POST /auth/login`) con gestión de sesión mediante token JWT.
  - Consulta de perfil (`GET /usuarios/{id}`) y cierre de sesión.
  - Visualización de confirmaciones de notificación enviadas por el sistema.
  - Chat del agente IA integrado en el panel autenticado `/home`, conectado a `POST /chat`, para conversación general y consultas de Green Move. Las consultas sobre información operativa o personal deben usar datos reales del backend y respetar los permisos del JWT.
- **Pasajero (`trips`, `payments`):**
  - Solicitar un nuevo viaje (`POST /viajes`, precio inicial en `0`).
  - Consultar estado e historial de viajes (`GET /viajes?usuario={id}`), cancelar antes de finalizar (`PATCH /viajes/{id}/cancelar`) y calificar viajes finalizados de `1` a `5` con comentario (`POST /viajes/{id}/calificacion`).
  - Registrar y consultar pagos (`POST /pagos`, `GET /pagos?viaje={id}`) con métodos permitidos (`EFECTIVO`, `TARJETA`, `NEQUI`, `DAVIPLATA`).
- **Conductor (`vehicles`, `trips`):**
  - Registrar y consultar su vehículo (`POST /vehiculos`, `GET /vehiculos`).
  - Gestionar viajes asignados: aceptar (`PATCH /viajes/{id}/aceptar`), iniciar (`PATCH /viajes/{id}/iniciar`), finalizar (`PATCH /viajes/{id}/finalizar`) o cancelar (`PATCH /viajes/{id}/cancelar`).
- **Administrador (`tariffs`, `metrics`):**
  - Listar, crear, editar y activar tarifas (`GET /tarifas`, `GET /tarifas/activa`, `POST /tarifas`, `PUT /tarifas/{id}`).
  - Consultar el panel de métricas (`GET /metricas`: viajes por estado, ingresos totales y calificación promedio).

## 3. Reglas de negocio y seguridad
- Rutas protegidas mediante `authGuard` y `roleGuard` según el rol del usuario (`PASAJERO`, `CONDUCTOR`, `ADMINISTRADOR`).
- Inyección automática del header `Authorization: Bearer <token>` mediante un `HttpInterceptor`.
- Validación en formularios de campos obligatorios, calificación entera entre `1` y `5` y métodos de pago válidos.
- Prohibido entregar vistas con datos simulados (mocks); toda la información debe provenir del backend real y del agente desplegado.

## 4. Criterios de aceptación
1. Cada rol accede únicamente a sus pantallas y acciones permitidas.
2. El flujo completo de viaje (`solicitado` -> `aceptado` -> `en curso` -> `finalizado` / `cancelado`) opera contra la API real.
3. El pasajero puede pagar y calificar un viaje finalizado.
4. El administrador gestiona tarifas y consulta métricas reales sin datos ficticios.
5. Las pantallas existentes comparten una presentación visual coherente, responsive y basada en la referencia GreenMove, sin alterar sus flujos funcionales.
6. La ruta pública `/` presenta Green Move y permite llegar a las pantallas existentes de inicio de sesión y registro.
7. El panel autenticado `/home` permite conversar con el agente y muestra sus respuestas o errores sin simular contenido.