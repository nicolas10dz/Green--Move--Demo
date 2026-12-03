# AGENTS.md

Green Move: aplicación de movilidad sostenible (viajes, tarifas, pagos y métricas).
Módulos: backend (Spring Boot + MySQL), frontend (Angular), cloudflare-worker y ai-agent.
Entrega: miércoles 9 de diciembre de 2026.

## Documentación
- Producto y reglas de negocio: docs/product.md
- Stack: docs/tech-stack.md
- Arquitectura: docs/architecture.md
- Specs: docs/specs/NNN-nombre/ (spec.md, plan.md, tasks.md)

## Flujo de trabajo
1. No escribas código sin una spec aprobada.
2. Antes de programar, lee spec.md y escribe plan.md (con su sección de Pruebas) y tasks.md en la carpeta de la spec.
3. Haz una task a la vez, con sus pruebas, y márcala con [x] solo si las pruebas pasan.
4. Si algo cambia a mitad de camino, corrige primero la spec y después el código.

## Comandos
- Base de datos: mysql -u root -p < backend/db/<archivo>.sql (ver spec 001)
- Backend: cd backend && ./mvnw spring-boot:run (puerto 8080)
- Pruebas backend: cd backend && ./mvnw test
- Variables de entorno del backend: JWT_SECRET (Base64, se genera con: openssl rand -base64 32) y DB_PASSWORD (opcional si MySQL no tiene clave)
- Frontend, Worker y agente de IA: pendientes (specs 006, 003 y 004)

## Reglas
- Toda spec debe tener pruebas unitarias.
- No agregues dependencias sin preguntar.
- No inventes tablas, columnas, datos ni flujos que no estén en la base de datos o en docs/.
- Nunca escribas claves, contraseñas ni archivos .env en el repositorio. Los secretos van en variables de entorno.
- Docs en español. Clases de dominio con el nombre de su tabla (Usuario, Viaje, Tarifa); sufijos técnicos en inglés (Service, Controller, Repository, Dto).