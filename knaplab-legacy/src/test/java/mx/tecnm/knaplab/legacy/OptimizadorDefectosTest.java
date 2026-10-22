package mx.tecnm.knaplab.legacy;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

/**
 * Pruebas de los defectos funcionales de {@link Optimizador} (Parte B2).
 *
 * <p>Cada prueba se agregó en un commit propio fallando con el código original, y la
 * corrección correspondiente llegó en el commit siguiente.
 */
class OptimizadorDefectosTest {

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
}
