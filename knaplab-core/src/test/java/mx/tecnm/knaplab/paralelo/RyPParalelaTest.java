package mx.tecnm.knaplab.paralelo;

import java.util.concurrent.ForkJoinPool;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.calidad.ContratoSolverTest;

/**
 * Contrato de la U1 para "rp-par" con 8 hilos y profundidad de corte 3. Con empates, el orden en
 * que los hilos encuentran las incumbentes decide cuál selección óptima queda, así que dos llamadas
 * solo deben coincidir en el valor.
 */
class RyPParalelaTest extends ContratoSolverTest {

    private static ForkJoinPool POOL;

    @BeforeAll
    static void crearPool() {
        POOL = new ForkJoinPool(8);
    }

    @AfterAll
    static void cerrarPool() {
        POOL.close();
    }

    @Override
    protected boolean mismaSeleccionEnCadaLlamada() {
        return false;
    }

    @Override
    public Solver crear() {
        return new RyPParalela(POOL, 3);
    }
}
