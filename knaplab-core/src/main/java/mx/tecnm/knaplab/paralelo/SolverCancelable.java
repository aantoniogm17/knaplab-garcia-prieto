package mx.tecnm.knaplab.paralelo;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/** Un solver que revisa la señal de cancelación mientras calcula. */
public interface SolverCancelable extends Solver {

    /**
     * Resuelve la instancia revisando {@code cancelacion} en puntos seguros.
     *
     * @throws CanceladoException si se solicitó la cancelación antes de terminar
     */
    Solucion resolver(Instancia instancia, Cancelacion cancelacion);

    /** Equivale a {@code resolver(instancia, new Cancelacion())}. */
    @Override
    default Solucion resolver(Instancia instancia) {
        return resolver(instancia, new Cancelacion());
    }

    /** Lanza {@link CanceladoException} si {@code cancelacion} ya se solicitó. */
    static void revisar(Cancelacion cancelacion, String nombre) {
        if (cancelacion.solicitada()) {
            throw new CanceladoException(nombre + ": el cálculo se canceló");
        }
    }
}
