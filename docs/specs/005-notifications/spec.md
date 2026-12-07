# 005 - Notificaciones (parte backend)

## Objetivo
Avisar por correo al pasajero en los momentos clave de su viaje, y mostrar en la app si el correo se envió.

## Historias
- Como pasajero, quiero recibir un correo cuando un conductor acepta mi viaje.
- Como pasajero, quiero recibir un correo cuando mi viaje finaliza.
- Como pasajero, quiero recibir un correo cuando se registra el pago de mi viaje.
- Como usuario de la app, quiero ver la confirmación del envío en la misma respuesta de la acción.

## Criterios de aceptación
- [ ] Al aceptar un viaje se envía un correo al pasajero con origen, destino y nombre del conductor.
- [ ] Al finalizar un viaje se envía un correo al pasajero con origen, destino y precio.
- [ ] Al registrar un pago se envía un correo al pasajero con el monto y el método.
- [ ] La respuesta de esas tres acciones incluye "notificacion": { "enviado": true, "mensaje": "..." }.
- [ ] Si el Worker falla o no responde, la acción igual se guarda y la respuesta trae "notificacion": { "enviado": false, "mensaje": "..." }.
- [ ] El backend no espera más de 5 segundos al Worker.
- [ ] Hay pruebas unitarias del envío y de la falla, y pasan.

## Fuera de alcance
- Correos al conductor o al administrador, SMS y otros eventos.
- Guardar un historial de notificaciones (no hay tabla para eso).
- El Worker en sí (spec 003) y la pantalla de la app (spec 006).