package mx.tecnm.knaplab.decoradores;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Guarda la solución de cada instancia para no volver a calcularla. Es correcto porque
 * {@link Instancia} y {@link Solucion} son inmutables, se comparan por valor y un {@link Solver}
 * da siempre el mismo resultado para la misma instancia. Las excepciones no se guardan.
 *
 * <p>La caché no tiene límite de tamaño: vive tanto como el decorador.
 */
public class DecoradorCache extends DecoradorSolver {

    private final Map<Instancia, Solucion> soluciones = new ConcurrentHashMap<>();

    public DecoradorCache(Solver interno) {
        super(interno);
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        return soluciones.computeIfAbsent(instancia, super::resolver);
    }
}
