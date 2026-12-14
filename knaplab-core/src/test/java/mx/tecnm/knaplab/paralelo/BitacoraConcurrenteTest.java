package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.decoradores.DecoradorBitacora;

/** 8 hilos × 1000 llamadas producen exactamente 8000 registros, cada uno con 3 campos. */
class BitacoraConcurrenteTest {

    @Test
    @Timeout(60)
    void noSePierdeNingunRegistro() throws Exception {
        DecoradorBitacora bitacora = new DecoradorBitacora(new SolverLento(0));
        Instancia instancia = Instancia.builder().capacidad(10).agregar(3, 4).build();

        List<Future<Void>> hilos = Simultaneos.correr(h -> () -> {
            for (int i = 0; i < 1000; i++) {
                bitacora.resolver(instancia);
            }
            return null;
        });
        for (Future<Void> hilo : hilos) {
            hilo.get();
        }

        List<String> registros = bitacora.registros();
        assertEquals(8000, registros.size());
        for (String registro : registros) {
            assertEquals(List.of("lento", "0", "0"), List.of(registro.split(";", -1)));
        }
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
