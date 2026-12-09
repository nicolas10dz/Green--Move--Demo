# Tasks 005

Requisito: spec 002 terminada (viajes y pagos). Para la prueba real, el Worker de la spec 003 desplegado.

- [X] T1: Agregar worker.url y worker.api-key a application.yaml
- [X] T2: Crear NotificacionDTO y NotificationService + NotificationServiceTest
- [X] T3: Enviar correo al aceptar viaje e incluir "notificacion" en la respuesta + pruebas
- [X] T4: Enviar correo al finalizar viaje + pruebas
- [X] T5: Enviar correo al registrar pago + pruebas
- [X] T6: Actualizar el contrato de la spec 002 con el campo "notificacion"
- [ ] T7: Probar con el Worker real que llega el correo
- [ ] T8: Verificar los criterios de aceptación y que ./mvnw test pase