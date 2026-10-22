package mx.tecnm.knaplab;

import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de cualquier algoritmo.
 *
 * <p>{@code seleccionados} contiene los {@code id} elegidos en orden ascendente (lista vacía si
 * no se elige ninguno, nunca {@code null}); {@code valor} y {@code peso} son las sumas exactas
 * de los artículos seleccionados.
 */
public record Solucion(List<Integer> seleccionados, long valor, long peso) {

    public Solucion {
        seleccionados = List.copyOf(seleccionados);
    }

    /**
     * Crea la solución a partir de un arreglo de ceros y unos indexado por {@code id}; calcula
     * valor y peso con aritmética {@code long}.
     */
    public static Solucion deSeleccion(Instancia instancia, int[] seleccion) {
        List<Integer> ids = new ArrayList<>();
        long valor = 0;
        long peso = 0;
        for (Articulo articulo : instancia.articulos()) {
            if (seleccion[articulo.id()] == 1) {
                ids.add(articulo.id());
                valor += articulo.valor();
                peso += articulo.peso();
            }
        }
        return new Solucion(ids, valor, peso);
    }
}
