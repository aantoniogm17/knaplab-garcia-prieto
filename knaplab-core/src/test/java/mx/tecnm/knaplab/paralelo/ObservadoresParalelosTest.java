package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ForkJoinPool;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import mx.tecnm.knaplab.ExportadorIncumbentesCsv;
import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

/**
 * Un {@link ExportadorIncumbentesCsv} suscrito a "rp-par" con 8 hilos produce un CSV en el que cada
 * línea tiene exactamente 3 campos y el mayor valor es el de la solución. FC_n50_r1000_s5 mejora la
 * incumbente voraz varias veces, así que el CSV no queda vacío.
 */
class ObservadoresParalelosTest {

    private static ForkJoinPool POOL;

    @BeforeAll
    static void crearPool() {
        POOL = new ForkJoinPool(8);
    }

    @AfterAll
    static void cerrarPool() {
        POOL.close();
    }

    @Test
    void elCsvTieneLineasCompletasYSuMayorValorEsElDeLaSolucion(@TempDir Path carpeta) throws IOException {
        Instancia instancia = Generador.generar(50, 1000, ClaseInstancia.FC, 5);
        Path archivo = carpeta.resolve("incumbentes.csv");
        RyPParalela solver = new RyPParalela(POOL, 6);
        Solucion solucion;
        try (ExportadorIncumbentesCsv exportador = new ExportadorIncumbentesCsv(archivo)) {
            solver.suscribir(exportador);
            solucion = solver.resolver(instancia);
        }

        List<String> lineas = Files.readAllLines(archivo);
        assertEquals("nanos,valor,seleccionados", lineas.get(0));
        List<String> datos = lineas.subList(1, lineas.size());
        assertFalse(datos.isEmpty(), "no se registró ninguna incumbente");
        long mayor = 0;
        for (String linea : datos) {
            String[] campos = linea.split(",", -1);
            assertEquals(3, campos.length, "línea con campos de más o de menos: " + linea);
            mayor = Math.max(mayor, Long.parseLong(campos[1]));
        }
        assertEquals(solucion.valor(), mayor);
    }
}
