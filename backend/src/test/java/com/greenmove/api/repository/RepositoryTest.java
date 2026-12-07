package com.greenmove.api.repository;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

import com.greenmove.api.entity.Pago;
import com.greenmove.api.entity.Tarifa;
import com.greenmove.api.entity.Vehiculo;
import com.greenmove.api.entity.Viaje;

/**
 * Comprueba, sin base de datos, que los repositorios usan su entidad con id Integer
 * y que el método del procedimiento coincide con backend/db/02-procedure.sql.
 * El cálculo real del precio se comprueba con MySQL en la task T18.
 */
class RepositoryTest {

    @Test
    void cadaRepositorioUsaSuEntidadConIdInteger() {
        comprobarTipos(VehiculoRepository.class, Vehiculo.class);
        comprobarTipos(TarifaRepository.class, Tarifa.class);
        comprobarTipos(ViajeRepository.class, Viaje.class);
        comprobarTipos(PagoRepository.class, Pago.class);
    }

    @Test
    void elProcedimientoCoincideConElScript() throws Exception {
        String sql = Files.readString(Path.of("db", "02-procedure.sql"));
        Matcher firma = Pattern.compile("CREATE PROCEDURE (\\w+)\\(IN (\\w+) INT, IN (\\w+) DECIMAL").matcher(sql);
        assertTrue(firma.find(), "No se encontró el procedimiento en 02-procedure.sql");

        Method metodo = ViajeRepository.class.getMethod("calcularPrecioViaje", Integer.class, BigDecimal.class);
        Procedure procedure = metodo.getAnnotation(Procedure.class);
        assertNotNull(procedure);
        assertEquals(firma.group(1), procedure.procedureName());

        String[] nombres = Arrays.stream(metodo.getParameters())
                .map(parametro -> parametro.getAnnotation(Param.class).value())
                .toArray(String[]::new);
        assertArrayEquals(new String[] { firma.group(2), firma.group(3) }, nombres);
    }

    @Test
    void elBloqueoDelViajeEsUnForUpdateNativoCompatibleConMariaDb() throws Exception {
        Method metodo = ViajeRepository.class.getMethod("findByIdParaActualizar", Integer.class);

        // Con @Lock, Hibernate genera "FOR UPDATE OF v1_0", que MariaDB rechaza (error 1064)
        assertNull(metodo.getAnnotation(Lock.class));

        Query query = metodo.getAnnotation(Query.class);
        assertNotNull(query);
        assertTrue(query.nativeQuery());
        assertEquals("SELECT * FROM viajes WHERE id_viaje = :id FOR UPDATE", query.value());
        assertEquals("id", metodo.getParameters()[0].getAnnotation(Param.class).value());
    }

    @Test
    void laExpiracionEsUnUpdateNativoQueSoloTocaViajesSolicitados() throws Exception {
        Method metodo = ViajeRepository.class.getMethod("cancelarSolicitadosVencidos", int.class);

        assertNotNull(metodo.getAnnotation(Modifying.class));
        Query query = metodo.getAnnotation(Query.class);
        assertTrue(query.nativeQuery());
        assertEquals("UPDATE viajes SET estado = 'cancelado' "
                + "WHERE estado = 'solicitado' AND fecha < NOW() - INTERVAL :minutos MINUTE", query.value());
        assertEquals("minutos", metodo.getParameters()[0].getAnnotation(Param.class).value());
    }

    private void comprobarTipos(Class<?> repositorio, Class<?> entidad) {
        Type tipo = Arrays.stream(repositorio.getGenericInterfaces())
                .filter(t -> t instanceof ParameterizedType p && p.getRawType() == JpaRepository.class)
                .findFirst()
                .orElseThrow();
        Type[] argumentos = ((ParameterizedType) tipo).getActualTypeArguments();
        assertEquals(entidad, argumentos[0]);
        assertEquals(Integer.class, argumentos[1]);
    }
}
