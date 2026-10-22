package mx.tecnm.knaplab.legacy;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de los defectos funcionales de {@link Optimizador} (Parte B2).
 *
 * <p>Cada prueba se agregó en un commit propio fallando con el código original, y la
 * corrección correspondiente llegó en el commit siguiente.
 */
class OptimizadorDefectosTest {

    /** Archivo que escribe Optimizador en el directorio de trabajo (el del módulo al probar). */
    private static final Path CSV = Path.of("resultados.csv");

    @BeforeEach
    void borrarCsvAntes() throws IOException {
        Files.deleteIfExists(CSV);
    }

    @AfterEach
    void borrarCsvDespues() throws IOException {
        Files.deleteIfExists(CSV);
    }

    private static int[] resolver(String algoritmo, int[] pesos, int[] valores, int capacidad) {
        return new Optimizador().resolver(algoritmo, pesos, valores, capacidad, false, false);
    }

    /** Defecto 1: la suma de pesos en int se desborda y la fuerza bruta acepta una selección que no cabe. */
    @Test
    void fuerzaBrutaNoAceptaSeleccionInfactiblePorDesbordamientoDePeso() {
        int[] pesos = {2_000_000_000, 2_000_000_000};
        int[] valores = {1, 1};
        assertArrayEquals(new int[] {0, 0}, resolver("FUERZA_BRUTA", pesos, valores, 1_000_000_000));
    }

    /** Defecto 2: la tabla int de la programación dinámica se desborda y pierde el óptimo. */
    @Test
    void dinamicaEncuentraElOptimoConValoresGrandes() {
        int[] pesos = {1, 1};
        int[] valores = {2_000_000_000, 2_000_000_000};
        assertArrayEquals(new int[] {1, 1}, resolver("DINAMICA", pesos, valores, 2));
    }

    /**
     * Defecto 3: la fuerza bruta no limita n. Con n = 64 el desplazamiento 1L << 64 vale 1 y
     * devuelve una selección vacía; entre 21 y 62 el tiempo crece como 2^n.
     */
    @Test
    void fuerzaBrutaRechazaMasDeVeinteArticulos() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> resolver("FUERZA_BRUTA", unos(64), unos(64), 64)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> resolver("FUERZA_BRUTA", unos(21), unos(21), 21)),
                () -> assertDoesNotThrow(() -> resolver("FUERZA_BRUTA", unos(20), unos(20), 20)));
    }

    /**
     * Defecto 4: las entradas no se validan. Según el caso, falla con NullPointerException o
     * ArrayIndexOutOfBoundsException, o devuelve una selección sin sentido sin avisar.
     */
    @Test
    void rechazaEntradasInvalidasConIllegalArgumentException() {
        int[] uno = {1};
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> resolver(null, uno, uno, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> resolver("VORAZ", null, uno, 1)),
                () -> assertThrows(IllegalArgumentException.class, () -> resolver("DINAMICA", uno, null, 1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> resolver("DINAMICA", new int[] {1}, new int[] {1, 2}, 3)),
                () -> assertThrows(IllegalArgumentException.class, () -> resolver("VORAZ", uno, uno, -1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> resolver("VORAZ", new int[] {0, 5}, new int[] {3, 4}, 5)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> resolver("VORAZ", new int[] {-5, 10}, new int[] {1, 10}, 5)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> resolver("VORAZ", new int[] {1, 1}, new int[] {-3, 2}, 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> resolver("Voraz", uno, uno, 1)));
    }

    /** Defecto 5: el CSV queda corrupto porque la selección se escribe con comas internas. */
    @Test
    void csvEscribeDosCamposPorLinea() throws IOException {
        new Optimizador().resolver("VORAZ", new int[] {10, 20, 30}, new int[] {60, 100, 120}, 50, true, false);
        assertEquals(List.of("VORAZ,1;1;0"), Files.readAllLines(CSV));
    }

    /**
     * Defecto 6: un error al escribir el CSV se imprime y se ignora, así que el llamador cree que
     * el resultado se guardó. Se provoca creando un directorio con el nombre del archivo.
     */
    @Test
    void errorAlEscribirCsvSePropaga() throws IOException {
        Files.createDirectory(CSV);
        assertThrows(UncheckedIOException.class, () -> new Optimizador()
                .resolver("VORAZ", new int[] {1}, new int[] {1}, 1, true, false));
    }

    /**
     * Defecto 7: la bitácora es un ArrayList público y estático; con varios hilos se pierden
     * registros o se lanza una excepción. Se lee por reflexión porque la corrección la hace privada.
     */
    @Test
    void bitacoraNoPierdeRegistrosConVariosHilos() throws Exception {
        List<String> bitacora = bitacora();
        bitacora.clear();
        int hilos = 8;
        int llamadasPorHilo = 2_000;
        ExecutorService ejecutor = Executors.newFixedThreadPool(hilos);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<?>> tareas = new ArrayList<>();
        for (int h = 0; h < hilos; h++) {
            tareas.add(ejecutor.submit(() -> {
                salida.await();
                for (int i = 0; i < llamadasPorHilo; i++) {
                    new Optimizador().resolver("VORAZ", new int[] {1}, new int[] {1}, 1, false, true);
                }
                return null;
            }));
        }
        salida.countDown();
        try {
            for (Future<?> tarea : tareas) {
                tarea.get();
            }
        } finally {
            ejecutor.shutdown();
        }
        assertEquals(hilos * llamadasPorHilo, bitacora.size());
    }

    @SuppressWarnings("unchecked")
    private static List<String> bitacora() throws ReflectiveOperationException {
        Field campo = Optimizador.class.getDeclaredField("bitacora");
        campo.setAccessible(true);
        return (List<String>) campo.get(null);
    }

    private static int[] unos(int n) {
        int[] arreglo = new int[n];
        Arrays.fill(arreglo, 1);
        return arreglo;
    }
}
