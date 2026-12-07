package com.greenmove.api.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.greenmove.api.entity.Viaje;
import com.greenmove.api.enums.EstadoViaje;

@Repository
public interface ViajeRepository extends JpaRepository<Viaje, Integer> {

    /**
     * Llama al procedimiento almacenado calcular_precio_viaje (backend/db/02-procedure.sql).
     * Guarda la distancia del viaje y su precio = GREATEST(tarifa_base + distancia x valor_km, tarifa_minima).
     * El procedimiento no devuelve nada: después hay que volver a leer el viaje para ver el precio.
     * Hace un UPDATE, así que debe llamarse dentro de una transacción de escritura.
     *
     * @param idViaje     id del viaje (p_id_viaje)
     * @param distanciaKm distancia en km (p_distancia)
     */
    @Procedure(procedureName = "calcular_precio_viaje")
    void calcularPrecioViaje(@Param("p_id_viaje") Integer idViaje, @Param("p_distancia") BigDecimal distanciaKm);

    List<Viaje> findByIdPasajeroOrderByIdViajeDesc(Integer idPasajero);

    List<Viaje> findByIdConductorOrderByIdViajeDesc(Integer idConductor);

    List<Viaje> findByIdPasajeroOrIdConductorOrderByIdViajeDesc(Integer idPasajero, Integer idConductor);

    List<Viaje> findAllByOrderByIdViajeDesc();

    List<Viaje> findByEstadoOrderByIdViajeAsc(EstadoViaje estado);

    /**
     * Lee el viaje bloqueando su fila (SELECT ... FOR UPDATE) hasta que termine la transacción,
     * para que dos conductores no acepten el mismo viaje a la vez.
     * Es SQL nativo y no @Lock: con @Lock, Hibernate genera "FOR UPDATE OF v1_0",
     * que MariaDB no acepta (error 1064). Este FOR UPDATE simple funciona en MariaDB y en MySQL 8.
     * Debe llamarse dentro de una transacción (ViajeService.aceptar es @Transactional).
     */
    @Query(value = "SELECT * FROM viajes WHERE id_viaje = :id FOR UPDATE", nativeQuery = true)
    Optional<Viaje> findByIdParaActualizar(@Param("id") Integer idViaje);
}
