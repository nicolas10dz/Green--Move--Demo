package com.greenmove.api.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Comprueba, sin base de datos, que cada entidad mapea exactamente las columnas
 * de su tabla en backend/db/01-schema.sql (ni inventa columnas ni deja alguna fuera)
 * y que los ids son Integer (las columnas son INT).
 */
class EntityColumnsTest {

    private static final Path SCHEMA = Path.of("db", "01-schema.sql");
    private static Map<String, Set<String>> columnasPorTabla;

    @BeforeAll
    static void leerSchema() throws IOException {
        String sql = Files.readString(SCHEMA);
        columnasPorTabla = new LinkedHashMap<>();
        Matcher tabla = Pattern.compile("CREATE TABLE (\\w+) \\((.*?)\\n\\);", Pattern.DOTALL).matcher(sql);
        while (tabla.find()) {
            Set<String> columnas = new TreeSet<>();
            for (String linea : tabla.group(2).split("\\n")) {
                String limpia = linea.replaceAll("--.*", "").trim();
                if (limpia.isEmpty() || limpia.startsWith("FOREIGN KEY")) {
                    continue;
                }
                columnas.add(limpia.split("\\s+")[0]);
            }
            columnasPorTabla.put(tabla.group(1), columnas);
        }
    }

    @Test
    void elSchemaTieneLasCincoTablas() {
        assertEquals(Set.of("usuarios", "vehiculos", "tarifas", "viajes", "pagos"), columnasPorTabla.keySet());
    }

    @Test
    void usuarioCoincideConSuTabla() {
        comprobar(Usuario.class);
    }

    @Test
    void vehiculoCoincideConSuTabla() {
        comprobar(Vehiculo.class);
    }

    @Test
    void tarifaCoincideConSuTabla() {
        comprobar(Tarifa.class);
    }

    @Test
    void viajeCoincideConSuTabla() {
        comprobar(Viaje.class);
    }

    @Test
    void pagoCoincideConSuTabla() {
        comprobar(Pago.class);
    }

    private void comprobar(Class<?> entidad) {
        String tabla = entidad.getAnnotation(Table.class).name();
        assertTrue(columnasPorTabla.containsKey(tabla), "No existe la tabla " + tabla + " en 01-schema.sql");

        Set<String> columnasEntidad = Arrays.stream(entidad.getDeclaredFields())
                .map(campo -> campo.getAnnotation(Column.class))
                .filter(columna -> columna != null)
                .map(Column::name)
                .collect(Collectors.toCollection(TreeSet::new));
        assertEquals(columnasPorTabla.get(tabla), columnasEntidad, "Columnas de " + entidad.getSimpleName());

        Field id = Arrays.stream(entidad.getDeclaredFields())
                .filter(campo -> campo.isAnnotationPresent(Id.class))
                .findFirst()
                .orElseThrow();
        assertEquals(Integer.class, id.getType(), "El id de " + entidad.getSimpleName() + " debe ser Integer");
    }
}
