package mx.tecnm.knaplab.decoradores;

import java.util.Objects;
import java.util.function.LongConsumer;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Mide el tiempo de ejecución de cada llamada, también de las que terminan en excepción, y lo
 * entrega en nanosegundos a un receptor. No guarda la medición, así que puede compartirse entre
 * hilos si el receptor lo permite.
 */
public class DecoradorTiempo extends DecoradorSolver {

    private final LongConsumer receptorNanos;

    public DecoradorTiempo(Solver interno, LongConsumer receptorNanos) {
        super(interno);
        this.receptorNanos = Objects.requireNonNull(receptorNanos, "receptorNanos");
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        long inicio = System.nanoTime();
        try {
            return super.resolver(instancia);
        } finally {
            receptorNanos.accept(System.nanoTime() - inicio);
        }
    }
}
