package mx.tecnm.knaplab.decoradores;

import java.util.Objects;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Base del patrón Decorator: implementa {@link Solver} y delega en otro {@link Solver}, que puede
 * ser un algoritmo u otro decorador. Por eso los decoradores se anidan en cualquier orden.
 */
public abstract class DecoradorSolver implements Solver {

    protected final Solver interno;

    protected DecoradorSolver(Solver interno) {
        this.interno = Objects.requireNonNull(interno, "interno");
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        return interno.resolver(instancia);
    }

    @Override
    public String nombre() {
        return interno.nombre();
    }
}
