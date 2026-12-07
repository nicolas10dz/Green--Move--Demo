# 002 - API del backend

## Requisito previo
El registro, el login y la validación del token ya están hechos (módulo de autenticación). Esta spec solo cubre el negocio de Green Move.

## Objetivo
Que el frontend, el agente de IA y el Worker puedan gestionar vehículos y tarifas, pedir y completar viajes, registrar pagos y consultar métricas, siempre con datos reales de la base de datos green_move.

## Historias
**Vehículos**
- Como conductor, quiero registrar mi vehículo y ver mis vehículos.

**Tarifas**
- Como administrador, quiero crear, editar y activar tarifas.
- Como usuario, quiero ver las tarifas y cuál está activa.

**Viajes**
- Como pasajero, quiero solicitar un viaje con origen, destino y distancia, y ver su precio.
- Como conductor, quiero ver los viajes solicitados y aceptar uno con mi vehículo.
- Como conductor, quiero iniciar y finalizar un viaje que acepté.
- Como pasajero o conductor, quiero cancelar un viaje mientras no esté finalizado.
- Como pasajero, quiero calificar de 1 a 5 (con comentario opcional) un viaje finalizado.
- Como usuario, quiero ver mis viajes y el detalle de cada uno.
- Como pasajero, quiero que mi viaje se cancele solo si ningún conductor lo acepta a tiempo, para pedir uno nuevo.

**Pagos**
- Como pasajero, quiero pagar un viaje finalizado con efectivo, tarjeta, nequi o daviplata.
- Como usuario, quiero consultar el pago de un viaje.

**Métricas**
- Como administrador, quiero ver viajes por estado, ingresos, calificación promedio y viajes por conductor.

## Reglas de negocio
- Estados del viaje: solicitado, aceptado, en_curso, finalizado y cancelado. Solo se avanza en ese orden; cancelado se permite mientras no esté finalizado.
- El precio sigue la regla de docs/product.md y lo calcula la base de datos (spec 001).
- La calificación va de 1 a 5, solo en viajes finalizados, solo la pone el pasajero del viaje y solo una vez.
- Un viaje tiene un solo pago, por el valor del precio del viaje.
- Solo un conductor puede aceptar un viaje, y con un vehículo suyo.
- Cada persona solo ve sus propios viajes y pagos; el administrador ve todo.
- Un viaje que sigue en estado solicitado pasados 10 minutos desde su creación se cancela automáticamente. El pasajero debe solicitar un viaje nuevo.

## Criterios de aceptación
**Vehículos y tarifas**
- [ ] Un conductor registra un vehículo y lo ve en su lista; una placa repetida se rechaza.
- [ ] Un pasajero no puede registrar vehículos (sin permiso).
- [ ] El administrador crea y edita tarifas; los demás roles no (sin permiso).
- [ ] Activar una tarifa deja a las demás inactivas: siempre hay una sola activa.
- [ ] Cualquier usuario autenticado ve la lista de tarifas y la tarifa activa.
- [ ] Un viaje solicitado que supera el tiempo de espera pasa a cancelado sin intervención de nadie.
- [ ] Un viaje aceptado, en curso o finalizado no se cancela por tiempo.
- [ ] Un viaje cancelado por tiempo ya no aparece en los viajes disponibles ni se puede aceptar (409).s

**Viajes**
- [ ] Solicitar un viaje crea el viaje en estado solicitado con la tarifa activa y el precio calculado (4,5 km con la tarifa Estándar da 8400).
- [ ] Solicitar un viaje sin tarifa activa se rechaza (conflicto); una distancia de 0 o negativa se rechaza (validación).
- [ ] El conductor ve los viajes solicitados y al aceptar uno queda asignado con su vehículo.
- [ ] Aceptar con un vehículo de otro conductor, o aceptar un viaje que no está solicitado, se rechaza.
- [ ] Un viaje aceptado pasa a en_curso y luego a finalizado; saltarse un paso se rechaza (conflicto).
- [ ] Cancelar un viaje finalizado se rechaza; cancelar uno solicitado o aceptado funciona.
- [ ] Calificar con un valor fuera de 1 a 5, un viaje no finalizado, un viaje de otro pasajero o por segunda vez se rechaza.
- [ ] Un pasajero solo ve sus viajes; un conductor, los suyos y los solicitados; el administrador, todos y puede filtrar por usuario.

**Pagos y métricas**
- [ ] Pagar un viaje finalizado crea el pago con el monto igual al precio.
- [ ] Pagar un viaje no finalizado, con un método no permitido o por segunda vez se rechaza.
- [ ] Las métricas devuelven viajes por estado, ingresos totales, calificación promedio y viajes por conductor, y solo el administrador puede verlas.

**General**
- [ ] Todos los errores de negocio tienen el mismo formato JSON: { "error": "mensaje" }.
- [ ] Hay pruebas unitarias de las reglas de cada módulo y todas pasan.

## Supuestos por confirmar
- Siempre hay una sola tarifa activa.
- La distancia la envía el pasajero al solicitar el viaje, y con ella se calcula el precio al instante.
- Al registrar un pago queda en estado pagado, porque no hay pasarela de pago real.
- El agente de IA inicia sesión con un usuario administrador y usa su token en sus peticiones GET.

## Fuera de alcance
- Registro, login y token (módulo de autenticación).
- Envío de correos (specs 003 y 005), frontend, agente de IA y despliegue.
- Recuperación de contraseña, editar o borrar usuarios, borrar vehículos.
- Mapas y cálculo automático de distancia, pasarela de pago real.