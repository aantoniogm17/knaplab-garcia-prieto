package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;
import mx.tecnm.knaplab.instancias.ArchivoInstancias.Parametros;
import mx.tecnm.knaplab.instancias.ClaseInstancia;

/**
 * "rp-par" da el mismo valor que "rp" en DC_n50_r1000 y FC_n50_r1000 con semillas 1 a 5, para cada
 * combinación de pool (1, 2 y 8 hilos) y profundidad de corte (0, 3 y 6).
 */
class RyPParalelaEquivalenciaTest {

    private static final List<ForkJoinPool> POOLS = new ArrayList<>();

    @BeforeAll
    static void crearPools() {
        for (int hilos : new int[] {1, 2, 8}) {
            POOLS.add(new ForkJoinPool(hilos));
        }
    }

    @AfterAll
    static void cerrarPools() {
        POOLS.forEach(ForkJoinPool::close);
        POOLS.clear();
    }

    static Stream<Arguments> instancias() {
        List<Arguments> casos = new ArrayList<>();
        for (ClaseInstancia clase : new ClaseInstancia[] {ClaseInstancia.DC, ClaseInstancia.FC}) {
            for (long semilla = 1; semilla <= 5; semilla++) {
                casos.add(Arguments.of(new Parametros(clase, 50, 1000, semilla)));
            }
        }
        return casos.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("instancias")
    void coincideConLaRamificacionYPodaSecuencial(Parametros parametros) {
        Instancia instancia = parametros.generar();
        long esperado = new RamificacionPoda().resolver(instancia).valor();
        for (ForkJoinPool pool : POOLS) {
            for (int profundidad : new int[] {0, 3, 6}) {
                assertEquals(esperado, new RyPParalela(pool, profundidad).resolverValidado(instancia).valor(),
                        parametros.nombreArchivo() + " con " + pool.getParallelism() + " hilos y profundidad " + profundidad);
            }
        }
    }
}
