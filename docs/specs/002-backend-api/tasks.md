# Tasks 002

Requisito: specs 000 y 001 terminadas y el módulo de autenticación funcionando (registro y login con los usuarios de prueba).

## Base
- [ ] T1: Crear enums (EstadoViaje, MetodoPago, EstadoPago) con conversor a minúsculas + prueba del conversor
- [ ] T2: Crear las entidades Vehiculo, Tarifa, Viaje y Pago (ids Integer) y comprobar que el backend arranca con ddl-auto: validate
- [ ] T3: Crear los 4 repositorios y el método del procedimiento calcular_precio_viaje
- [ ] T4: Crear excepciones propias y GlobalExceptionHandler con el formato { "error": "..." } + prueba

## Vehículos y tarifas
- [ ] T5: Vehículos: crear y listar + pruebas (placa repetida, solo conductor)
- [ ] T6: Tarifas: crear, editar, listar y ver la activa + pruebas (solo administrador)
- [ ] T7: Activar tarifa (deja una sola activa) + pruebas

## Viajes
- [ ] T8: Solicitar viaje con tarifa activa y precio por procedimiento + pruebas (sin tarifa activa, distancia inválida)
- [ ] T9: Listar viajes por rol, disponibles y detalle + pruebas de visibilidad
- [ ] T10: Aceptar viaje + pruebas (rol, vehículo ajeno, estado)
- [ ] T11: Iniciar y finalizar viaje + pruebas (orden de estados)
- [ ] T12: Cancelar viaje + pruebas (finalizado, quién cancela)
- [ ] T13: Calificar viaje + pruebas (rango, no finalizado, otro pasajero, repetida)

## Pagos y métricas
- [ ] T14: Registrar y consultar pago + pruebas (no finalizado, método inválido, doble pago)
- [ ] T15: Métricas + pruebas (solo administrador, cálculos)

## Cierre
- [ ] T16: Probar desde el navegador o Thunder Client que el frontend (http://localhost:4200) puede llamar a la API (CORS)
- [ ] T17: Probar el flujo completo a mano: registro, login, tarifa activa, solicitar, aceptar, iniciar, finalizar, calificar, pagar y métricas
- [ ] T18: Comprobar con los datos reales de MySQL que 4,5 km da 8400
- [ ] T19: Verificar los criterios de aceptación y que ./mvnw test pase