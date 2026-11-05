package mx.tecnm.knaplab;

/**
 * Eventos de la búsqueda: conjunto cerrado.
 *
 * <p>Es {@code sealed} porque los eventos los define el propio algoritmo: un {@code switch} del
 * observador puede cubrirlos todos y el compilador avisa si falta alguno.
 */
public sealed interface EventoBusqueda permits NuevaIncumbente, Progreso { }
