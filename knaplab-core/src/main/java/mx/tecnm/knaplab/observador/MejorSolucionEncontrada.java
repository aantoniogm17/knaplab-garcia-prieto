package mx.tecnm.knaplab.observador;

/** La búsqueda encontró una solución de mayor valor que la mejor conocida. */
public record MejorSolucionEncontrada(long valor, long nodos) implements EventoBusqueda {
}
