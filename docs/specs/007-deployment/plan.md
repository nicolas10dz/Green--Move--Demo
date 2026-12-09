# Plan 007 (backend)

## Herramientas
- Railway CLI: MySQL y backend (el backend se construye con su Dockerfile).
- Wrangler CLI: Worker de Cloudflare.
- SendGrid: se configura una sola vez en su página web (cuenta, remitente y clave). No es despliegue.

## Cambios en application.yaml (antes de desplegar)
```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/green_move}
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD}
  jpa:
    show-sql: ${SHOW_SQL:false}

server:
  port: ${PORT:8080}
```

## Variables del backend en la nube
| Variable | Valor |
|---|---|
| DB_URL | jdbc:mysql://HOST:PUERTO/green_move (los datos del MySQL de Railway) |
| DB_USERNAME | usuario del MySQL de Railway |
| DB_PASSWORD | contraseña del MySQL de Railway |
| JWT_SECRET | clave Base64 (openssl rand -base64 32) |
| WORKER_URL | URL del Worker (termina en workers.dev) |
| WORKER_API_KEY | la misma clave que se guardó en el Worker |
| FRONTEND_URL | URL del frontend (se agrega cuando B lo despliegue) |

## Paso a paso

### A. SendGrid (en su página web)
1. Crea una cuenta en sendgrid.com.
2. Settings > Sender Authentication > Single Sender Verification > Create New Sender. Usa tu correo real y confirma el correo que te llega.
3. Settings > API Keys > Create API Key > Restricted Access, y activa solo "Mail Send". Copia la clave (solo se muestra una vez).

### B. Worker de Cloudflare (requiere la spec 003 terminada)
1. Crea una cuenta en cloudflare.com.
2. En wrangler.toml pon tu correo verificado en FROM_EMAIL.
```bash
cd cloudflare-worker
npx wrangler login
npx wrangler secret put SENDGRID_API_KEY     # pega la clave de SendGrid
npx wrangler secret put WORKER_API_KEY       # pega una clave inventada (openssl rand -hex 24)
npx wrangler deploy
```
3. Copia la URL que termina en workers.dev: es tu WORKER_URL.
4. Prueba que llega un correo:
```bash
curl -X POST "TU_WORKER_URL" \
  -H "Content-Type: application/json" \
  -H "X-API-Key: TU_WORKER_API_KEY" \
  -d '{"destinatario":"tucorreo@gmail.com","asunto":"Prueba","mensaje":"Hola desde Green Move"}'
```
   Debe responder { "enviado": true } y llegar el correo (mira también spam).

### C. MySQL y backend en Railway
```bash
npm i -g @railway/cli
railway login
cd backend
railway init                       # nombre del proyecto: green-move
railway add --database mysql
```
1. Carga los scripts de la spec 001 en el MySQL de Railway (el 03-seed.sql ya lleva las contraseñas BCrypt):
```bash
railway connect                    # elige MySQL; abre la consola de MySQL
```
   Dentro de la consola:
```sql
source db/01-schema.sql;
source db/02-procedure.sql;
source db/03-seed.sql;
```
   Requiere tener el cliente de MySQL instalado en tu computador.
2. Crea el servicio del backend y selecciónalo:
```bash
railway add --service backend
railway service                    # elige backend
```
3. Define las variables (cambia MySQL por el nombre exacto del servicio de base de datos, lo ves con railway status):
```bash
railway variable set 'DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/green_move'
railway variable set 'DB_USERNAME=${{MySQL.MYSQLUSER}}'
railway variable set 'DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}'
railway variable set 'JWT_SECRET=PEGA_TU_CLAVE_BASE64'
railway variable set 'WORKER_URL=PEGA_LA_URL_DEL_WORKER'
railway variable set 'WORKER_API_KEY=PEGA_LA_CLAVE_DEL_WORKER'
```
4. Despliega y genera la URL pública:
```bash
railway up
railway domain
railway logs
```

### D. Comprobar
```bash
curl https://TU_URL/api/health
curl -X POST https://TU_URL/api/auth/login -H "Content-Type: application/json" \
  -d '{"correo":"laura@correo.com","contrasena":"LA_CONTRASENA_DE_PRUEBA"}'
```
Debe responder { "status": "ok" } y un token. Luego acepta un viaje y comprueba que llega el correo.

Si algún comando no coincide con tu versión del CLI, usa `railway <comando> --help` o `npx wrangler <comando> --help`.