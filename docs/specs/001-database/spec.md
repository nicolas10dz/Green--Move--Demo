# 001 - Base de datos

## Objetivo
Dejar la base de datos green_move (que ya existe) guardada en scripts, para que cualquiera pueda recrearla igual, y dejar los usuarios de prueba listos para iniciar sesión.

## Historias
- Como desarrollador, quiero la base de datos guardada en scripts, para recrearla en otro computador o en la nube.
- Como desarrollador, quiero usuarios de prueba con contraseña cifrada, para iniciar sesión sin registrarlos.
- Como sistema, quiero calcular el precio de un viaje a partir de su tarifa y su distancia.

## Tablas y reglas (ya existen)
- **usuarios:** nombre, correo (único), teléfono, contraseña cifrada, rol (pasajero, conductor o administrador) y fecha de registro.
- **vehiculos:** pertenece a un conductor; placa única, marca, modelo y color.
- **tarifas:** nombre, tarifa base, valor por km, tarifa mínima y si está activa.
- **viajes:** pasajero, conductor y vehículo (vacíos hasta que alguien acepte), tarifa, origen, destino, distancia, precio, estado (solicitado, aceptado, en_curso, finalizado, cancelado), calificación de 1 a 5, comentario y fecha.
- **pagos:** uno por viaje; método (efectivo, tarjeta, nequi, daviplata), monto, estado (pendiente, pagado) y fecha.

## Criterios de aceptación
- [ ] Ejecutar los scripts sobre un servidor MySQL limpio crea la base green_move con las 5 tablas.
- [ ] Un correo o una placa repetidos son rechazados por la base de datos, y un viaje no puede tener dos pagos.
- [ ] Los datos de prueba son: 3 usuarios (pasajero, conductor y administrador), 1 vehículo, 1 tarifa Estándar, 1 viaje finalizado y 1 pago.
- [ ] Los 3 usuarios de prueba tienen contraseña BCrypt y pueden iniciar sesión con la misma contraseña de prueba.
- [ ] Con la tarifa Estándar (base 3000, km 1200, mínima 6000): 4,5 km da 8400.
- [ ] Con esa misma tarifa: 1 km da 6000 (aplica la tarifa mínima).
- [ ] Con esa misma tarifa: 10 km da 15000.

## Fuera de alcance
- Cambiar las tablas o columnas ya definidas, o crear tablas nuevas.
- Migraciones, copias de seguridad y despliegue de MySQL (spec 007).
- Validar estado, rol, método de pago y calificación: lo hace el backend (spec 002).