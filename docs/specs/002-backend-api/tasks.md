# Tasks 002

Requisito: specs 000 y 001 terminadas y el módulo de autenticación funcionando (registro y login con los usuarios de prueba).

## Base
- [X] T1: Crear enums (EstadoViaje, MetodoPago, EstadoPago) con conversor a minúsculas + prueba del conversor
- [X] T2: Crear las entidades Vehiculo, Tarifa, Viaje y Pago (ids Integer) y comprobar que el backend arranca con ddl-auto: validate
- [X] T3: Crear los 4 repositorios y el método del procedimiento calcular_precio_viaje
- [X] T4: Crear excepciones propias y GlobalExceptionHandler con el formato { "error": "..." } + prueba

## Vehículos y tarifas
- [X] T5: Vehículos: crear y listar + pruebas (placa repetida, solo conductor)
- [X] T6: Tarifas: crear, editar, listar y ver la activa + pruebas (solo administrador)
- [X] T7: Activar tarifa (deja una sola activa) + pruebas

## Viajes
- [X] T8: Solicitar viaje con tarifa activa y precio por procedimiento + pruebas (sin tarifa activa, distancia inválida)
- [X] T9: Listar viajes por rol, disponibles y detalle + pruebas de visibilidad
- [X] T10: Aceptar viaje + pruebas (rol, vehículo ajeno, estado)
- [X] T11: Iniciar y finalizar viaje + pruebas (orden de estados)
- [X] T12: Cancelar viaje + pruebas (finalizado, quién cancela)
- [X] T13: Calificar viaje + pruebas (rango, no finalizado, otro pasajero, repetida)
- [X] T20: Expirar viajes solicitados tras 10 minutos (tarea programada) + pruebas; comprobar a mano con un viaje solicitado


## Pagos y métricas
- [X] T14: Registrar y consultar pago + pruebas (no finalizado, método inválido, doble pago)
- [X] T15: Métricas + pruebas (solo administrador, cálculos)

## Cierre
- [X] T16: Probar desde el navegador o Thunder Client que el frontend (http://localhost:4200) puede llamar a la API (CORS)
- [X] T17: Probar el flujo completo a mano: registro, login, tarifa activa, solicitar, aceptar, iniciar, finalizar, calificar, pagar y métricas
- [X] T18: Comprobar con los datos reales de MySQL que 4,5 km da 8400
- [X] T19: Verificar los criterios de aceptación y que ./mvnw test pase