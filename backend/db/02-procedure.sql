USE green_move;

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
