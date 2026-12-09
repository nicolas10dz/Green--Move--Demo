-- Verificación de la base green_move (spec 001)
-- Ejecutar con --force para que los INSERT que deben fallar no detengan el script:
--   mysql -u root -p --force < backend/db/04-verify.sql
USE green_move;

-- 1. Precio del viaje con la tarifa Estandar (base 3000, km 1200, mínima 6000)

-- 1 km: esperado 6000 (aplica la tarifa mínima)
CALL calcular_precio_viaje(1, 1);
SELECT id_viaje, distancia_km, precio, 6000 AS esperado FROM viajes WHERE id_viaje = 1;

-- 10 km: esperado 15000
CALL calcular_precio_viaje(1, 10);
SELECT id_viaje, distancia_km, precio, 15000 AS esperado FROM viajes WHERE id_viaje = 1;

-- 4.5 km: esperado 8400 (va de último para dejar el viaje 1 como estaba: 4.5 km y 8400)
CALL calcular_precio_viaje(1, 4.5);
SELECT id_viaje, distancia_km, precio, 8400 AS esperado FROM viajes WHERE id_viaje = 1;

-- 2. Restricciones: cada INSERT debe fallar con "Duplicate entry" (ERROR 1062)

-- Correo repetido
INSERT INTO usuarios (nombre, correo, telefono, contrasena, rol) VALUES
('Laura Repetida', 'laura@correo.com', '3009998877', 'x', 'pasajero');

-- Placa repetida
INSERT INTO vehiculos (id_conductor, placa, marca, modelo, color) VALUES
(2, 'ABC123', 'Renault', 'Kwid', 'Rojo');

-- Segundo pago para el mismo viaje
INSERT INTO pagos (id_viaje, metodo, monto, estado) VALUES
(1, 'efectivo', 8400, 'pagado');

-- 3. Estado final: 3 usuarios, 1 vehículo, 1 pago y el viaje 1 con 4.5 km y 8400
SELECT
    (SELECT COUNT(*) FROM usuarios)  AS usuarios,
    (SELECT COUNT(*) FROM vehiculos) AS vehiculos,
    (SELECT COUNT(*) FROM pagos)     AS pagos;
SELECT id_viaje, distancia_km, precio FROM viajes WHERE id_viaje = 1;

SELECT * FROM  usuarios;