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
import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;
import mx.tecnm.knaplab.instancias.ArchivoInstancias.Parametros;
import mx.tecnm.knaplab.instancias.ClaseInstancia;

/**
 * "pd-par" da el mismo valor que "pd" en las 20 instancias del conjunto fijo con n = 200,
 * R = 1000, clases NC y FC y semillas 1 a 10, con pools de 1, 2 y 8 hilos. Las instancias se
 * regeneran con el generador, que produce exactamente los archivos de {@code instancias/}.
 */
class PDParalelaEquivalenciaTest {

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
        for (ClaseInstancia clase : new ClaseInstancia[] {ClaseInstancia.NC, ClaseInstancia.FC}) {
            for (long semilla = 1; semilla <= 10; semilla++) {
                casos.add(Arguments.of(new Parametros(clase, 200, 1000, semilla)));
            }
        }
        return casos.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("instancias")
    void coincideConLaProgramacionDinamicaSecuencial(Parametros parametros) {
        Instancia instancia = parametros.generar();
        long esperado = new ProgramacionDinamica().resolver(instancia).valor();
        for (ForkJoinPool pool : POOLS) {
            assertEquals(esperado, new PDParalela(pool, 16).resolverValidado(instancia).valor(),
                    parametros.nombreArchivo() + " con " + pool.getParallelism() + " hilos");
        }
    }
}
