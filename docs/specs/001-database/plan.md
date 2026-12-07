# Plan 001

## Punto de partida
La base green_move ya existe en mi MySQL local. No se vuelve a crear ahí: los scripts sirven para recrearla en otro lugar (por ejemplo, la nube en la spec 007).

## Archivos (backend/db/)
- 01-schema.sql: CREATE DATABASE green_move, USE y las 5 tablas, tal como ya están definidas.
- 02-procedure.sql: procedimiento calcular_precio_viaje (con DELIMITER).
- 03-seed.sql: datos de prueba.
- 04-verify.sql: consultas de verificación.

## Procedimiento
- calcular_precio_viaje(IN p_id_viaje INT, IN p_distancia DECIMAL(6,2)).
- Actualiza distancia_km y precio = GREATEST(tarifa_base + distancia x valor_km, tarifa_minima).

## Datos de prueba
- Los mismos que ya tengo (3 usuarios, 1 vehículo, 1 tarifa, 1 viaje, 1 pago).
- Solo cambia el valor de contrasena: en lugar de 'hash_ejemplo', un hash BCrypt real de una misma contraseña de prueba, anotada en 03-seed.sql como comentario.
- Cómo obtener el hash: registrar un usuario por POST /api/auth/register y copiar su contrasena desde la tabla usuarios.
- En mi base local ya existente, aplicar el hash con:
  UPDATE usuarios SET contrasena = '<hash>' WHERE correo IN ('laura@correo.com','carlos@correo.com','admin@greenmove.com');

## Cómo se ejecuta (solo en un MySQL nuevo)
- mysql -u root -p < backend/db/01-schema.sql, y luego 02, 03 y 04 en orden.

## Conexión con el backend
- application.yaml ya usa ddl-auto: validate: las entidades deben coincidir con estas tablas. Como las columnas de id son INT, las entidades usan Integer (la entidad Usuario ya lo hace).

## Pruebas
- No hay código nuevo, así que no hay pruebas unitarias. La verificación es con 04-verify.sql:
  - Llamar al procedimiento con 4,5, 1 y 10 km sobre un viaje de prueba y comparar con 8400, 6000 y 15000.
  - Intentar insertar un correo repetido, una placa repetida y un segundo pago para el mismo viaje: deben fallar.
- Iniciar sesión por POST /api/auth/login con cada usuario de prueba.