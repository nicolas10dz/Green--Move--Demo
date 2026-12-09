# Plan 002

## Sin dependencias nuevas
Todo lo necesario ya está en el pom.xml (módulo de autenticación incluido).

## Estructura (com.greenmove.api)
- entity: Vehiculo, Tarifa, Viaje, Pago, mapeadas con @Table a las tablas existentes (Usuario ya existe).
- enums: EstadoViaje, MetodoPago, EstadoPago, guardados en la base en minúsculas (con conversor), por ejemplo en_curso. RolEnum ya existe.
- repository: VehiculoRepository, TarifaRepository, ViajeRepository, PagoRepository.
- service: VehiculoService, TarifaService, ViajeService, PagoService, MetricasService.
- controller: VehiculoController, TarifaController, ViajeController, PagoController, MetricasController.
- dto: una clase por cada JSON de entrada y salida; las entidades no se exponen.
- exception: excepciones propias y GlobalExceptionHandler.

## Convenciones
- Rutas bajo /api. Claves JSON en camelCase y en español como en la base (idViaje, distanciaKm).
- Los ids son Integer en las entidades porque las columnas son INT (con ddl-auto: validate un Long falla).
- Roles: cada endpoint lleva @RequiresRole con los roles permitidos, por ejemplo @RequiresRole({RolEnum.ADMINISTRADOR}). Sin la anotación, entra cualquier usuario autenticado. Un rol no permitido recibe 403.
- Usuario que hace la petición: el filtro JWT guarda userId (Long) y rol en la petición. En el controlador se leen con @RequestAttribute("userId") y se convierten con intValue() para comparar con los ids Integer.
- Las reglas de pertenencia (el viaje es de ese pasajero o conductor, el vehículo es de ese conductor) se validan en los services.
- Tras llamar al procedimiento calcular_precio_viaje (con @Procedure en ViajeRepository), refrescar la entidad para leer el precio que dejó la base.
- Validaciones de entrada: en los services, con excepciones propias.


## Errores
- 400 validación, 403 sin permiso, 404 no existe, 409 conflicto (estado inválido, duplicado, sin tarifa activa).
- Formato: { "error": "mensaje" }, igual que las respuestas del filtro JWT y de @RequiresRole.
- El 401 (sin token o token inválido) lo devuelve el filtro JWT.

## Contrato de la API
Rol: P pasajero, C conductor, A administrador, T cualquiera autenticado. Todas las rutas, salvo auth y health, exigen el header Authorization: Bearer <jwt>.

Ya implementado (módulo de autenticación):

| Ruta | Entrada | Salida |
|---|---|---|
| POST /api/auth/register | { nombre, correo, telefono, contrasena, rol } con rol pasajero o conductor | 201 { message } |
| POST /api/auth/login | { correo, contrasena } | 202 { message, jwt } |

El token trae userId, name (nombre), rol y subject (correo). El frontend puede leer el nombre y el rol de ahí.

Por implementar en esta spec:

| Ruta | Rol | Entrada | Salida |
|---|---|---|---|
| POST /api/vehiculos | C | { placa, marca, modelo, color } | 201 vehiculo |
| GET /api/vehiculos | C (los suyos), A (todos) | - | lista de vehiculo |
| GET /api/tarifas | T | - | lista de tarifa |
| GET /api/tarifas/activa | T | - | tarifa |
| POST /api/tarifas | A | { nombre, tarifaBase, valorKm, tarifaMinima } | 201 tarifa |
| PUT /api/tarifas/{id} | A | { nombre, tarifaBase, valorKm, tarifaMinima } | tarifa |
| PATCH /api/tarifas/{id}/activar | A | - | tarifa |
| POST /api/viajes | P | { origen, destino, distanciaKm } | 201 viaje |
| GET /api/viajes | T | opcional ?estado= y, solo A, ?idUsuario= | lista de viaje (P los suyos, C los asignados, A todos) |
| GET /api/viajes/disponibles | C | - | viajes en estado solicitado |
| GET /api/viajes/{id} | dueño o A | - | viaje |
| PATCH /api/viajes/{id}/aceptar | C | { idVehiculo } | viaje + notificacion (spec 005) |
| PATCH /api/viajes/{id}/iniciar | C del viaje | - | viaje |
| PATCH /api/viajes/{id}/finalizar | C del viaje | - | viaje + notificacion (spec 005) |
| PATCH /api/viajes/{id}/cancelar | P o C del viaje | - | viaje |
| POST /api/viajes/{id}/calificacion | P del viaje | { calificacion, comentario } | viaje |
| POST /api/pagos | P del viaje | { idViaje, metodo } | 201 pago + notificacion (spec 005) |
| GET /api/pagos?idViaje= | dueño o A | - | pago |
| GET /api/metricas | A | - | metricas |

Objetos de salida:
```json
vehiculo: { "idVehiculo": 1, "idConductor": 2, "placa": "ABC123", "marca": "Chevrolet", "modelo": "Spark", "color": "Blanco" }
tarifa:   { "idTarifa": 1, "nombre": "Estandar", "tarifaBase": 3000, "valorKm": 1200, "tarifaMinima": 6000, "activa": true }
viaje:    { "idViaje": 1, "idPasajero": 1, "idConductor": null, "idVehiculo": null, "idTarifa": 1, "origen": "...", "destino": "...", "distanciaKm": 4.5, "precio": 8400, "estado": "solicitado", "calificacion": null, "comentario": null, "fecha": "2026-12-02T10:00:00" }
pago:     { "idPago": 1, "idViaje": 1, "metodo": "nequi", "monto": 8400, "estado": "pagado", "fechaPago": "2026-12-02T10:30:00" }
metricas: { "viajesPorEstado": { "solicitado": 0, "aceptado": 0, "en_curso": 0, "finalizado": 1, "cancelado": 0 }, "ingresosTotales": 8400, "calificacionPromedio": 5.0, "viajesPorConductor": [ { "idConductor": 2, "nombre": "Carlos Rojas", "viajes": 1 } ] }
notificacion: { "enviado": true, "mensaje": "Correo enviado a ana@correo.com" }
```

El campo "notificacion" (spec 005) solo viene en la respuesta de PATCH /api/viajes/{id}/aceptar, PATCH /api/viajes/{id}/finalizar y POST /api/pagos, dentro del objeto viaje o pago. Indica si se envió el correo al pasajero. Si el Worker no está configurado, falla o no responde en 5 segundos, la acción igual se guarda y llega "enviado": false con el motivo en "mensaje". Las demás respuestas no traen este campo.

## Lógica clave
- Solicitar viaje: busca la tarifa activa, guarda el viaje con precio 0, llama a calcular_precio_viaje con la distancia y devuelve el viaje con el precio.
- Cambios de estado: cada acción valida el estado actual (solicitado a aceptado, aceptado a en_curso, en_curso a finalizado, cancelar si no está finalizado) y que el usuario sea parte del viaje.
- Aceptar: valida que el vehículo pertenezca a ese conductor, y asigna idConductor e idVehiculo.
- Pago: monto = precio del viaje; estado pagado; el UNIQUE de id_viaje evita el doble pago.
- Métricas: consultas con agrupación sobre viajes y pagos (ingresos = suma de pagos pagados).
- Expiración: una tarea programada (@Scheduled, con @EnableScheduling) corre cada minuto y cancela los viajes en estado solicitado con más de N minutos, con un solo UPDATE en ViajeRepository (usa el reloj de la base: fecha < NOW() - INTERVAL N MINUTE). N viene de la propiedad viajes.expiracion-minutos (por defecto 10, variable VIAJES_EXPIRACION_MINUTOS). Sin dependencias nuevas.

## Pruebas
- Services con JUnit 5 y Mockito (repositorios simulados): una prueba por regla de la spec, incluidos los casos de rechazo.
  - VehiculoServiceTest, TarifaServiceTest (una sola activa), ViajeServiceTest (solicitar, aceptar, iniciar, finalizar, cancelar, calificar), PagoServiceTest, MetricasServiceTest.
- Controladores con MockMvc (@WebMvcTest, services simulados): código HTTP, JSON de salida, 400 por validación y 403 por rol. Como el filtro JWT se carga en @WebMvcTest, simular JwtService con @MockitoBean para que devuelva un token válido con el rol que se quiere probar.
- Para probar el cálculo real del procedimiento se usa MySQL con los scripts de la spec 001 y se verifica a mano (task T18); las pruebas unitarias no necesitan base de datos.
- ExpiracionViajesServiceTest: el servicio llama al UPDATE con los minutos configurados. La consulta real se verifica a mano (T20).