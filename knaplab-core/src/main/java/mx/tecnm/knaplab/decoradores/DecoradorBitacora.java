package mx.tecnm.knaplab.decoradores;

import java.util.Objects;
import java.util.function.Consumer;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Registra en una bitácora una línea por cada llamada: el resultado o la excepción, que vuelve a
 * lanzar sin cambios. La bitácora se recibe como dependencia, en lugar de ser un estado global.
 */
public class DecoradorBitacora extends DecoradorSolver {

    private final Consumer<String> bitacora;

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
            return solucion;
        } catch (RuntimeException e) {
            bitacora.accept(prefijo + " error=" + e);
            throw e;
        }
    }
}
