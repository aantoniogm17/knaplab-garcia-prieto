package mx.tecnm.knaplab.observador;

/**
 * Evento de la búsqueda de ramificación y poda.
 *
 * <p>Es {@code sealed} porque los eventos forman un conjunto cerrado que define el propio algoritmo:
 * un {@code switch} del observador puede cubrirlos todos y el compilador avisa si falta alguno.
 */
public sealed interface EventoBusqueda permits MejorSolucionEncontrada, NodosExplorados {

    /** Nodos explorados hasta el momento del evento. */
    long nodos();
}
