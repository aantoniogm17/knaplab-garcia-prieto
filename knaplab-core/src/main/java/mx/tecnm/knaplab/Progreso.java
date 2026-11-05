package mx.tecnm.knaplab;

/** Aviso periódico de la búsqueda, con el total acumulado de nodos explorados. */
public record Progreso(long nodos) implements EventoBusqueda { }
