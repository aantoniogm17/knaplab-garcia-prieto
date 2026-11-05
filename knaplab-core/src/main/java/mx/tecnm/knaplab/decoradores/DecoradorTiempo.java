package mx.tecnm.knaplab.decoradores;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongConsumer;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Mide el tiempo de ejecución de cada llamada, también de las que terminan en excepción. Lo entrega
 * en nanosegundos a un receptor, si se indicó uno, y conserva la última medición en
 * {@link #ultimaDuracionNanos()}. La medición no afecta el resultado del solver.
 */
public class DecoradorTiempo extends DecoradorSolver {

    private final LongConsumer receptorNanos;
    private final AtomicLong ultimaDuracion = new AtomicLong(-1);

    public DecoradorTiempo(Solver interno) {
        this(interno, nanos -> { });
    }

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
            long duracion = System.nanoTime() - inicio;
            ultimaDuracion.set(duracion);
            receptorNanos.accept(duracion);
        }
    }

    /** Duración en nanosegundos de la última llamada, o -1 si todavía no hay ninguna. */
    public long ultimaDuracionNanos() {
        return ultimaDuracion.get();
    }
}
