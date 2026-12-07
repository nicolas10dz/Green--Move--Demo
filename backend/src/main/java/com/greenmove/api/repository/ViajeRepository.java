package com.greenmove.api.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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
     * Cancela los viajes que siguen en estado solicitado y se crearon hace más de "minutos" minutos.
     * Usa el reloj de la base (NOW()), el mismo que llenó la columna fecha; funciona en MariaDB y MySQL 8.
     * Si un conductor está aceptando el viaje (FOR UPDATE), este UPDATE espera y luego ya no lo ve
     * como solicitado.
     *
     * @return cantidad de viajes cancelados
     */
    @Modifying
    @Query(value = "UPDATE viajes SET estado = 'cancelado' "
            + "WHERE estado = 'solicitado' AND fecha < NOW() - INTERVAL :minutos MINUTE", nativeQuery = true)
    int cancelarSolicitadosVencidos(@Param("minutos") int minutos);

    /** Métricas: cantidad de viajes por estado. Cada fila es [EstadoViaje, Long]. */
    @Query("SELECT v.estado, COUNT(v) FROM Viaje v GROUP BY v.estado")
    List<Object[]> contarPorEstado();

    /** Métricas: promedio de las calificaciones puestas (null si no hay ninguna). */
    @Query("SELECT AVG(v.calificacion) FROM Viaje v WHERE v.calificacion IS NOT NULL")
    Double promedioCalificacion();

    /**
     * Métricas: viajes asignados a cada conductor, con su nombre, de mayor a menor.
     * Cada fila es [Integer idConductor, String nombre, Long viajes].
     */
    @Query("SELECT v.idConductor, u.nombre, COUNT(v) FROM Viaje v JOIN Usuario u ON u.idUsuario = v.idConductor "
            + "GROUP BY v.idConductor, u.nombre ORDER BY COUNT(v) DESC, v.idConductor")
    List<Object[]> contarPorConductor();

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
