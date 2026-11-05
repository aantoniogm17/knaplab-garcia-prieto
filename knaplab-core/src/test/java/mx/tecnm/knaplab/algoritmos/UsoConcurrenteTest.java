package mx.tecnm.knaplab.algoritmos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.LongStream;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

/** Dos hilos usan el mismo objeto RamificacionPoda al mismo tiempo. */
class UsoConcurrenteTest {

    private static final int N = 20;
    private static final int R = 100;

    @Test
    void dosHilosConElMismoObjetoCoincidenConLaFuerzaBruta() throws Exception {
        RamificacionPoda compartido = new RamificacionPoda();
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService hilos = Executors.newFixedThreadPool(2);
        try {
            Future<List<Long>> primero = hilos.submit(() -> resolver(compartido, 1, 200, salida));
            Future<List<Long>> segundo = hilos.submit(() -> resolver(compartido, 201, 400, salida));
            salida.countDown();

            assertEquals(optimos(1, 200), primero.get());
            assertEquals(optimos(201, 400), segundo.get());
        } finally {
            hilos.shutdown();
        }
    }

    private static List<Long> resolver(RamificacionPoda rp, long desde, long hasta, CountDownLatch salida)
            throws InterruptedException {
        salida.await();
        List<Long> valores = new ArrayList<>();
        for (long semilla = desde; semilla <= hasta; semilla++) {
            valores.add(rp.resolver(Generador.generar(N, R, ClaseInstancia.NC, semilla)).valor());
        }
        return valores;
    }

    /** La fuerza bruta se calcula en paralelo solo para acortar la prueba. */
    private static List<Long> optimos(long desde, long hasta) {
        return LongStream.rangeClosed(desde, hasta).parallel()
                .mapToObj(semilla -> new FuerzaBruta()
                        .resolver(Generador.generar(N, R, ClaseInstancia.NC, semilla)).valor())
                .toList();
    }
}
