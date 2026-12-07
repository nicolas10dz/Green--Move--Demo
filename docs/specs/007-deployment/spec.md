# 007 - Despliegue (parte backend)

## Objetivo
Tener MySQL, el backend y el Worker funcionando en internet, desplegados solo con comandos de terminal.

## Historias
- Como equipo, quiero desplegar con comandos, sin usar paneles web.
- Como frontend y agente de IA, quiero una URL pública del backend.
- Como backend, quiero enviar correos reales con el Worker desplegado.

## Criterios de aceptación
- [ ] GET https://<url-del-backend>/api/health responde { "status": "ok" }.
- [ ] La base de datos en la nube tiene las tablas, el procedimiento y los datos de prueba de la spec 001.
- [ ] Iniciar sesión con un usuario de prueba funciona en la nube.
- [ ] Aceptar un viaje en la nube envía un correo real al pasajero.
- [ ] Ninguna clave ni contraseña está escrita en el repositorio.
- [ ] Los comandos usados quedan escritos en plan.md.

## Fuera de alcance
- Frontend y agente de IA (parte del compañero B).
- Dominio propio, despliegue automático e integración continua.