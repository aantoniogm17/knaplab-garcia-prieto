package mx.tecnm.knaplab;

/**
 * Todo algoritmo de KnapLab implementa esta interfaz.
 *
 * <p>Un {@code Solver} no guarda estado entre llamadas: llamar dos veces a {@link #resolver}
 * con la misma instancia da el mismo resultado.
 */
public interface Solver {

    /** Resuelve la instancia; nunca devuelve {@code null}. */
    Solucion resolver(Instancia instancia);

    /** Nombre del algoritmo: "voraz", "pd", "rp", "fb" o "externo". */
    String nombre();
}
