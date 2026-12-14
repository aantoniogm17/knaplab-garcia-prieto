package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.decoradores.DecoradorCache;

/**
 * Con la instancia A calculándose (2 s) y la instancia B ya en caché, pedir B tarda menos de 100 ms.
 * Los hilos 0 a 3 piden A; los hilos 4 a 7 esperan 100 ms, para que A ya esté en cálculo, y piden B.
 */
class CacheNoBloqueaTest {

    @Test
    @Timeout(60)
    void pedirUnaInstanciaGuardadaNoEsperaAOtraEnCalculo() throws Exception {
        SolverLento lento = new SolverLento(2000);
        DecoradorCache cache = new DecoradorCache(lento);
        Instancia a = Instancia.builder().capacidad(10).agregar(3, 4).build();
        Instancia b = Instancia.builder().capacidad(20).agregar(5, 6).build();
        cache.resolver(b);

        List<Future<Long>> milisegundos = Simultaneos.correr(h -> () -> {
            if (h < 4) {
                cache.resolver(a);
                return -1L;
            }
            Thread.sleep(100);
            long inicio = System.nanoTime();
            cache.resolver(b);
            return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicio);
        });

        for (int h = 4; h < 8; h++) {
            long ms = milisegundos.get(h).get();
            assertTrue(ms < 100, "pedir B tardó " + ms + " ms en el hilo " + h);
        }
        assertEquals(2, lento.llamadas.get());
    }

    /** Solver de prueba: espera un tiempo fijo, cuenta sus llamadas y devuelve una solución vacía. */
    static final class SolverLento implements Solver {

        private final long milisegundos;
        final AtomicInteger llamadas = new AtomicInteger();

        SolverLento(long milisegundos) {
            this.milisegundos = milisegundos;
        }

        @Override
        public Solucion resolver(Instancia instancia) {
            llamadas.incrementAndGet();
            try {
                Thread.sleep(milisegundos);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
            return new Solucion(List.of(), 0, 0);
        }

        @Override
        public String nombre() {
            return "lento";
        }
    }
}
