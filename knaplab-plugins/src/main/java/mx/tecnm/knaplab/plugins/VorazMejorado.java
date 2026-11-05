package mx.tecnm.knaplab.plugins;

import java.util.List;

import mx.tecnm.knaplab.Articulo;
import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.Voraz;

/**
 * Voraz con garantía de aproximación: devuelve la mejor entre la solución del voraz por razón y el
 * artículo de mayor valor que quepa solo en la mochila; si empatan, la del voraz. Obtiene siempre al
 * menos la mitad del valor óptimo.
 *
 * <p>El núcleo no conoce esta clase: se descubre con {@code ServiceLoader} si este módulo está en el
 * classpath.
 */
public class VorazMejorado implements Solver {

    private final Solver voraz = new Voraz();

    @Override
    public String nombre() {
        return "voraz-mejorado";
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        Solucion solucionVoraz = voraz.resolver(instancia);
        Articulo mejor = null;
        for (Articulo articulo : instancia.articulos()) {
            boolean cabe = articulo.peso() <= instancia.capacidad();
            if (cabe && (mejor == null || articulo.valor() > mejor.valor())) {
                mejor = articulo;
            }
        }
        if (mejor != null && mejor.valor() > solucionVoraz.valor()) {
            return new Solucion(List.of(mejor.id()), mejor.valor(), mejor.peso());
        }
        return solucionVoraz;
    }
}
