package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.decoradores.DecoradorCache;

/**
 * Si el solver falla la primera vez, los 8 hilos que esperaban reciben la excepción, la caché vuelve
 * a quedar vacía y la siguiente petición calcula de nuevo.
 */
class CacheFallaTest {

    /** Solver de prueba: espera un tiempo fijo, cuenta sus llamadas y falla solo la primera vez. */
    static final class SolverLento implements Solver {

        final AtomicInteger llamadas = new AtomicInteger();

        @Override
        public Solucion resolver(Instancia instancia) {
            int llamada = llamadas.incrementAndGet();
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
            if (llamada == 1) {
                throw new KnapLabException("falla la primera vez");
            }
            return new Solucion(List.of(), 0, 0);
        }

        @Override
        public String nombre() {
            return "lento";
        }
    }

    @Test
    @Timeout(60)
    void todosRecibenLaExcepcionYLaSiguientePeticionCalculaDeNuevo() throws Exception {
        SolverLento lento = new SolverLento();
        DecoradorCache cache = new DecoradorCache(lento);
        Instancia instancia = Instancia.builder().capacidad(10).agregar(3, 4).build();

        List<Future<Solucion>> resultados = Simultaneos.correr(h -> () -> cache.resolver(instancia));

        for (Future<Solucion> resultado : resultados) {
            ExecutionException falla = assertThrows(ExecutionException.class, resultado::get);
            assertInstanceOf(KnapLabException.class, falla.getCause());
        }
        assertEquals(1, lento.llamadas.get());
        assertEquals(0, cache.tamano());

        assertEquals(new Solucion(List.of(), 0, 0), cache.resolver(instancia));
        assertEquals(2, lento.llamadas.get());
        assertEquals(1, cache.tamano());
    }
}
