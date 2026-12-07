package com.greenmove.api.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.greenmove.api.entity.Pago;
import com.greenmove.api.enums.EstadoPago;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {
    boolean existsByIdViaje(Integer idViaje);

    Optional<Pago> findByIdViaje(Integer idViaje);

    /** Métricas: suma de los montos de los pagos en un estado (0 si no hay). */
    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.estado = :estado")
    BigDecimal sumarMontos(@Param("estado") EstadoPago estado);
}
