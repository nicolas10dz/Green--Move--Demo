# Plan 005

## Sin dependencias nuevas
Se usa el cliente HTTP que ya trae Spring (RestClient).

## Configuración (application.yaml)
- worker.url: ${WORKER_URL:}
- worker.api-key: ${WORKER_API_KEY:}
- Si WORKER_URL está vacía, no se llama al Worker y la notificación queda con enviado: false.

## Backend (com.greenmove.api)
- dto: NotificacionDTO { enviado, mensaje }.
- service: NotificationService con el método enviar(destinatario, asunto, mensaje), que devuelve NotificacionDTO.
  - Hace POST a worker.url con el header X-API-Key y el cuerpo { destinatario, asunto, mensaje }.
  - Timeout de 5 segundos.
  - Si hay cualquier error, lo captura y devuelve enviado: false (nunca lanza error).
- ViajeService: llama a NotificationService al aceptar y al finalizar, después de guardar el cambio.
- PagoService: llama a NotificationService después de guardar el pago.
- El correo del destinatario es el del pasajero del viaje.

## Cambio al contrato de la spec 002
Se agrega el campo "notificacion" a la respuesta de PATCH /api/viajes/{id}/aceptar, PATCH /api/viajes/{id}/finalizar y POST /api/pagos.

## Textos de los correos
- Aceptado: "Tu viaje de {origen} a {destino} fue aceptado por {conductor}."
- Finalizado: "Tu viaje de {origen} a {destino} finalizó. Precio: {precio}."
- Pagado: "Recibimos tu pago de {monto} con {metodo}."

## Pruebas
- NotificationServiceTest con el servidor HTTP simulado: respuesta correcta, error del Worker, tiempo agotado y URL vacía.
- ViajeServiceTest y PagoServiceTest: se llama al envío en cada acción y, si el envío falla, la acción igual se guarda.