package mx.tecnm.knaplab.paralelo;

import mx.tecnm.knaplab.Solucion;

/** Solución de una ramificación y poda y número de nodos que exploró. */
public record ResultadoRyP(Solucion solucion, long nodos) { }
