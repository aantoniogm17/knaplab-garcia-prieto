package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.decoradores.DecoradorTiempo;

/** 8 hilos × 1000 llamadas: llamadas() vale 8000. */
class TiempoConcurrenteTest {

    @Test
    @Timeout(60)
    void cuentaTodasLasLlamadas() throws Exception {
        SolverLento lento = new SolverLento(0);
        DecoradorTiempo tiempo = new DecoradorTiempo(lento);
        Instancia instancia = Instancia.builder().capacidad(10).agregar(3, 4).build();

        List<Future<Void>> hilos = Simultaneos.correr(h -> () -> {
            for (int i = 0; i < 1000; i++) {
                tiempo.resolver(instancia);
            }
            return null;
        });
        for (Future<Void> hilo : hilos) {
            hilo.get();
        }

        assertEquals(8000, tiempo.llamadas());
        assertEquals(8000, lento.llamadas.get());
        assertTrue(tiempo.nanosTotales() > 0);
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
