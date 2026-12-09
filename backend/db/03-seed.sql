USE green_move;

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
