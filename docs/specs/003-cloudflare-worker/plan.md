# Plan 003

## Archivos (cloudflare-worker/)
- src/index.ts: lógica del Worker.
- wrangler.toml: nombre, archivo principal, fecha de compatibilidad y la variable FROM_EMAIL.
- package.json y tsconfig.json: hoy están vacíos.

## Contrato
- POST a la URL del Worker, con el header X-API-Key y el cuerpo:
  { "destinatario": "correo@ejemplo.com", "asunto": "...", "mensaje": "..." }
- Respuestas:
  - 200 { "enviado": true, "mensaje": "Correo enviado a correo@ejemplo.com" }
  - 400 / 401 / 502 { "enviado": false, "error": "..." }

## Lógica
1. Verificar que el header X-API-Key sea igual al secreto WORKER_API_KEY.
2. Validar que destinatario, asunto y mensaje existan y que el destinatario parezca un correo.
3. Llamar por POST a https://api.sendgrid.com/v3/mail/send con el header Authorization: Bearer <SENDGRID_API_KEY> y el cuerpo de SendGrid (personalizations, from, subject, content en texto plano).
4. SendGrid responde 202 si aceptó el envío: devolver 200 { "enviado": true }. Cualquier otro código: devolver 502.

## Configuración
- Secretos (no van en el código): SENDGRID_API_KEY y WORKER_API_KEY.
- Variable: FROM_EMAIL, un remitente verificado en SendGrid.
- Para desarrollo local, los secretos van en un archivo .dev.vars que se agrega al .gitignore del Worker.

## Pruebas
- Dependencia nueva (pedir aprobación): Vitest.
- Pruebas con la función fetch simulada: envío correcto, campos faltantes, clave incorrecta y fallo de SendGrid.