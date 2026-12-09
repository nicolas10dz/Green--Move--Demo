CREATE DATABASE green_move;
USE green_move;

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
