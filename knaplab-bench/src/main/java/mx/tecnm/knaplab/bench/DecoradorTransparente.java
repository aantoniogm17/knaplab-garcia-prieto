package mx.tecnm.knaplab.bench;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Solo delega en el solver que envuelve. Sirve para medir el costo puro de una capa de indirección,
 * sin el trabajo propio de los decoradores reales.
 */
final class DecoradorTransparente implements Solver {

    private final Solver interno;

    DecoradorTransparente(Solver interno) {
        this.interno = interno;
    }

    /** Envuelve {@code solver} en {@code capas} decoradores transparentes. */
    static Solver envolver(Solver solver, int capas) {
        Solver resultado = solver;
        for (int i = 0; i < capas; i++) {
            resultado = new DecoradorTransparente(resultado);
        }
        return resultado;
    }

    /** Traduce "directo", "t1", "t2" o "t3" al solver correspondiente. */
    static Solver paraVariante(Solver solver, String variante) {
        return switch (variante) {
            case "directo" -> solver;
            case "t1" -> envolver(solver, 1);
            case "t2" -> envolver(solver, 2);
            case "t3" -> envolver(solver, 3);
            default -> throw new IllegalArgumentException("Variante desconocida: " + variante);
        };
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
