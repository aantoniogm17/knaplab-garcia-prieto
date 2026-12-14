package mx.tecnm.knaplab.decoradores;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Registra en una bitácora una línea por cada llamada: el resultado o la excepción, que vuelve a
 * lanzar sin cambios. La bitácora se recibe como dependencia, en lugar de ser un estado global.
 *
 * <p>Además guarda un registro {@code nombre;valor;peso} por cada llamada que termina bien, en una
 * {@link ConcurrentLinkedQueue}, para que varios hilos puedan registrar a la vez sin perder líneas;
 * {@link #registros()} devuelve una copia. El receptor de la bitácora debe ser seguro entre hilos si
 * el decorador se usa desde varios.
 */
public class DecoradorBitacora extends DecoradorSolver {

    private final Consumer<String> bitacora;
    private final ConcurrentLinkedQueue<String> registros = new ConcurrentLinkedQueue<>();

    /** Solo guarda los registros consultables con {@link #registros()}. */
    public DecoradorBitacora(Solver interno) {
        this(interno, linea -> { });
    }

    public DecoradorBitacora(Solver interno, Consumer<String> bitacora) {
        super(interno);
        this.bitacora = Objects.requireNonNull(bitacora, "bitacora");
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        String prefijo = nombre() + " n=" + instancia.n() + " C=" + instancia.capacidad();
        try {
            Solucion solucion = super.resolver(instancia);
            bitacora.accept(prefijo + " valor=" + solucion.valor() + " peso=" + solucion.peso());
            registros.add(nombre() + ";" + solucion.valor() + ";" + solucion.peso());
            return solucion;
        } catch (RuntimeException e) {
            bitacora.accept(prefijo + " error=" + e);
            throw e;
        }
    }

    /** Copia de los registros {@code nombre;valor;peso}, en el orden en que se agregaron. */
    public List<String> registros() {
        return List.copyOf(registros);
    }
}
