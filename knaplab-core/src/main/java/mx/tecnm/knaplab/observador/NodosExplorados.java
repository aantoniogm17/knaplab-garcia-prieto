package mx.tecnm.knaplab.observador;

/** Aviso de progreso: la búsqueda completó otro múltiplo de 10 000 nodos explorados. */
public record NodosExplorados(long nodos) implements EventoBusqueda {
}
