package mx.tecnm.knaplab.externo;

import java.util.Arrays;
import java.util.Map;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Adapta {@link SolverExternoILP}, cuya interfaz usa mapas y {@code double}, a {@link Solver}
 * (patrón Adapter).
 *
 * <p>Los enteros se convierten a {@code double} sin pérdida, porque todo {@code int} tiene
 * representación exacta. Se considera seleccionado todo artículo con x >= 0.5, valor y peso se
 * recalculan con aritmética entera, y {@link IllegalStateException} se traduce a
 * {@link KnapLabException}.
 */
public class AdaptadorSolverExterno implements Solver {

    private static final double UMBRAL_SELECCION = 0.5;

    private final SolverExternoILP externo = new SolverExternoILP();

    @Override
    public String nombre() {
        return "externo";
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        double[] x;
        try {
            x = externo.optimize(parametros(instancia));
        } catch (IllegalStateException e) {
            throw new KnapLabException("El solver externo falló: " + e.getMessage(), e);
        }
        int[] seleccion = Arrays.stream(x).mapToInt(xi -> xi >= UMBRAL_SELECCION ? 1 : 0).toArray();
        return Solucion.deSeleccion(instancia, seleccion);
    }

    private static Map<String, Object> parametros(Instancia instancia) {
        double[] pesos = Arrays.stream(instancia.pesos()).asDoubleStream().toArray();
        double[] valores = Arrays.stream(instancia.valores()).asDoubleStream().toArray();
        return Map.of("w", pesos, "v", valores, "cap", (double) instancia.capacidad());
    }
}
