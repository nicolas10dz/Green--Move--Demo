# 000 - Setup del backend

## Objetivo
Tener el backend arrancando, conectado a la base de datos y con pruebas que se pueden ejecutar.

## Historias
- Como desarrollador, quiero levantar el backend con un solo comando.
- Como desarrollador, quiero ejecutar las pruebas del backend con un solo comando.
- Como desarrollador, quiero comprobar que el backend está vivo con una URL.
- Como desarrollador, quiero que la clave de la base de datos no esté escrita en el repositorio.

## Criterios de aceptación
- [ ] El backend arranca en el puerto 8080 sin errores de conexión a la base de datos green_move.
- [ ] GET http://localhost:8080/api/health responde { "status": "ok" }.
- [ ] La clave de la base de datos se lee de la variable de entorno DB_PASSWORD y no aparece en ningún archivo del repositorio.
- [ ] Existe al menos una prueba unitaria del backend y pasa con un solo comando.

## Fuera de alcance
- Tablas, datos y endpoints de negocio (specs 001 y 002).
- Frontend, Worker, agente de IA y despliegue.