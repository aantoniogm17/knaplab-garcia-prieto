package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.decoradores.DecoradorCache;

/** 8 hilos piden la misma instancia: el solver se ejecuta una sola vez y todos reciben la misma solución. */
class CacheUnaSolaVezTest {

    @Test
    @Timeout(60)
    void elSolverSeEjecutaUnaSolaVez() throws Exception {
        SolverLento lento = new SolverLento(500);
        DecoradorCache cache = new DecoradorCache(lento);
        Instancia instancia = Instancia.builder().capacidad(10).agregar(3, 4).build();

        List<Future<Solucion>> resultados = Simultaneos.correr(h -> () -> cache.resolver(instancia));

        assertEquals(1, lento.llamadas.get());
        Solucion primera = resultados.get(0).get();
        for (Future<Solucion> resultado : resultados) {
            assertSame(primera, resultado.get());
        }
        assertEquals(1, cache.tamano());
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
