package mx.tecnm.knaplab;

import java.util.List;

/** La búsqueda mejoró la incumbente: su valor y los {@code id} elegidos en orden ascendente. */
public record NuevaIncumbente(long valor, List<Integer> seleccionados) implements EventoBusqueda { }
