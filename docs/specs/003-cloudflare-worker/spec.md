# 003 - Worker de correos

## Objetivo
Enviar correos de notificación cuando el backend lo pida y confirmar si se enviaron.

## Historias
- Como backend, quiero pedir el envío de un correo con destinatario, asunto y mensaje.
- Como backend, quiero recibir una confirmación que indique si el correo se envió.
- Como equipo, quiero que solo el backend pueda usar el Worker.

## Criterios de aceptación
- [ ] Una petición válida envía el correo al destinatario y responde { "enviado": true }.
- [ ] Si falta destinatario, asunto o mensaje, responde error de validación (400) con { "enviado": false, "error": "..." }.
- [ ] Sin la clave del backend, o con una incorrecta, se rechaza (401).
- [ ] Si el servicio de correo rechaza el envío, responde 502 con { "enviado": false, "error": "..." }.
- [ ] Ninguna clave aparece escrita en el repositorio.
- [ ] Hay pruebas unitarias de los casos anteriores y pasan.

## Fuera de alcance
- Plantillas HTML, adjuntos, varios destinatarios y reintentos.
- Historial de correos enviados.