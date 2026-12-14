package mx.tecnm.knaplab.paralelo;

import mx.tecnm.knaplab.Solucion;

/**
 * Resultado del {@link Portafolio}: la solución, el nombre del algoritmo que la dio y si es óptima
 * (la dio un exacto antes del límite de tiempo).
 */
public record ResultadoPortafolio(Solucion solucion, String ganador, boolean optima) { }
