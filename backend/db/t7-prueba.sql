-- ARCHIVO TEMPORAL (T7, spec 001): prueba 01, 02 y 03 sobre la base vacía green_move_test.
-- No toca green_move. Borrar este archivo y la base green_move_test después de probar.
--   mysql -u root -p < backend/db/t7-prueba.sql

DROP DATABASE IF EXISTS green_move_test;

-- ===== 01-schema.sql =====
CREATE DATABASE green_move_test;
USE green_move_test;

-- 1. Usuarios (pasajeros, conductores y administradores)
CREATE TABLE usuarios (
    id_usuario   INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    correo       VARCHAR(100) NOT NULL UNIQUE,
    telefono     VARCHAR(20)  NOT NULL,
    contrasena   VARCHAR(255) NOT NULL,          -- se guarda cifrada
    rol          VARCHAR(20)  NOT NULL,          -- pasajero, conductor, administrador
    fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 2. Vehiculos (cada vehiculo pertenece a un conductor)
CREATE TABLE vehiculos (
    id_vehiculo  INT AUTO_INCREMENT PRIMARY KEY,
    id_conductor INT NOT NULL,
    placa        VARCHAR(10) NOT NULL UNIQUE,
    marca        VARCHAR(50) NOT NULL,
    modelo       VARCHAR(50) NOT NULL,
    color        VARCHAR(30) NOT NULL,
    FOREIGN KEY (id_conductor) REFERENCES usuarios(id_usuario)
);

-- 3. Tarifas (valores para calcular el precio del viaje)
CREATE TABLE tarifas (
    id_tarifa     INT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(50)   NOT NULL,
    tarifa_base   DECIMAL(10,2) NOT NULL,
    valor_km      DECIMAL(10,2) NOT NULL,
    tarifa_minima DECIMAL(10,2) NOT NULL,
    activa        BOOLEAN DEFAULT TRUE
);

-- 4. Viajes (la tabla principal del sistema)
CREATE TABLE viajes (
    id_viaje      INT AUTO_INCREMENT PRIMARY KEY,
    id_pasajero   INT NOT NULL,
    id_conductor  INT,                           -- vacio hasta que un conductor acepte
    id_vehiculo   INT,
    id_tarifa     INT NOT NULL,
    origen        VARCHAR(255) NOT NULL,
    destino       VARCHAR(255) NOT NULL,
    distancia_km  DECIMAL(6,2),
    precio        DECIMAL(10,2) NOT NULL,
    estado        VARCHAR(20) DEFAULT 'solicitado', -- solicitado, aceptado, en_curso, finalizado, cancelado
    calificacion  INT,                           -- de 1 a 5, la pone el pasajero
    comentario    VARCHAR(255),
    fecha         DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_pasajero)  REFERENCES usuarios(id_usuario),
    FOREIGN KEY (id_conductor) REFERENCES usuarios(id_usuario),
    FOREIGN KEY (id_vehiculo)  REFERENCES vehiculos(id_vehiculo),
    FOREIGN KEY (id_tarifa)    REFERENCES tarifas(id_tarifa)
);

-- 5. Pagos (un pago por cada viaje)
CREATE TABLE pagos (
    id_pago     INT AUTO_INCREMENT PRIMARY KEY,
    id_viaje    INT NOT NULL UNIQUE,
    metodo      VARCHAR(20)   NOT NULL,          -- efectivo, tarjeta, nequi, daviplata
    monto       DECIMAL(10,2) NOT NULL,
    estado      VARCHAR(20) DEFAULT 'pendiente', -- pendiente, pagado
    fecha_pago  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_viaje) REFERENCES viajes(id_viaje)
);

-- ===== 02-procedure.sql =====
USE green_move_test;

DELIMITER //
CREATE PROCEDURE calcular_precio_viaje(IN p_id_viaje INT, IN p_distancia DECIMAL(6,2))
BEGIN
    UPDATE viajes v
    JOIN tarifas t ON t.id_tarifa = v.id_tarifa
    SET v.distancia_km = p_distancia,
        v.precio = GREATEST(t.tarifa_base + (p_distancia * t.valor_km), t.tarifa_minima)
    WHERE v.id_viaje = p_id_viaje;
END //
DELIMITER ;

-- ===== 03-seed.sql =====
USE green_move_test;

-- Datos de prueba
-- Contraseña de prueba de los 3 usuarios: Prueba123 (guardada como hash BCrypt)
INSERT INTO usuarios (nombre, correo, telefono, contrasena, rol) VALUES
('Laura Gomez',  'laura@correo.com',  '3001112233', '$2a$10$rA7mCbP7FaL1r9/yDi6J7.9kYv.YsYsNFG28WHHXi8BBpWP.ikb/2', 'pasajero'),
('Carlos Rojas', 'carlos@correo.com', '3104445566', '$2a$10$rA7mCbP7FaL1r9/yDi6J7.9kYv.YsYsNFG28WHHXi8BBpWP.ikb/2', 'conductor'),
('Admin',        'admin@greenmove.com','3200000000', '$2a$10$rA7mCbP7FaL1r9/yDi6J7.9kYv.YsYsNFG28WHHXi8BBpWP.ikb/2', 'administrador');

INSERT INTO vehiculos (id_conductor, placa, marca, modelo, color) VALUES
(2, 'ABC123', 'Chevrolet', 'Spark', 'Blanco');

INSERT INTO tarifas (nombre, tarifa_base, valor_km, tarifa_minima) VALUES
('Estandar', 3000, 1200, 6000);

INSERT INTO viajes (id_pasajero, id_conductor, id_vehiculo, id_tarifa, origen, destino, distancia_km, precio, estado, calificacion) VALUES
(1, 2, 1, 1, 'Centro Comercial Unicentro', 'Parque de la Vida', 4.5, 8400, 'finalizado', 5);

INSERT INTO pagos (id_viaje, metodo, monto, estado) VALUES
(1, 'nequi', 8400, 'pagado');

-- ===== Verificación (de 04-verify.sql, sin los INSERT duplicados) =====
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

-- Conteos finales: esperado 3 usuarios, 1 vehículo y 1 pago
SELECT
    (SELECT COUNT(*) FROM usuarios)  AS usuarios,
    (SELECT COUNT(*) FROM vehiculos) AS vehiculos,
    (SELECT COUNT(*) FROM pagos)     AS pagos;
