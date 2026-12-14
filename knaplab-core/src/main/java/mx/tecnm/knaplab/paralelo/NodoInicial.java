package mx.tecnm.knaplab.paralelo;

import java.util.List;

/**
 * Un nodo del árbol: cuántos artículos se han decidido y con qué resultado.
 *
 * <p>{@code nivel} es la posición, en la lista ordenada, del primer artículo aún no decidido;
 * {@code seleccionados} contiene los {@code id} de los artículos tomados, en orden ascendente.
 */
public record NodoInicial(int nivel, long peso, long valor, List<Integer> seleccionados) {

    public NodoInicial {
        seleccionados = List.copyOf(seleccionados);
    }
}
