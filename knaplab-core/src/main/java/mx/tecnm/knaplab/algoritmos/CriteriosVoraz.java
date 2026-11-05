package mx.tecnm.knaplab.algoritmos;

import java.util.Comparator;

import mx.tecnm.knaplab.Articulo;

/** Criterios de orden del voraz. Todos desempatan por {@code id} ascendente. */
public final class CriteriosVoraz {

    /**
     * Valor/peso de mayor a menor, con aritmética {@code long} y sin {@code double}. Como los pesos
     * son positivos, a/b &gt; c/d equivale a a·d &gt; c·b, y esos productos caben en un {@code long}
     * porque cada factor es un {@code int}.
     */
    public static final Comparator<Articulo> POR_RAZON =
            ((Comparator<Articulo>) (a, b) -> Long.compare(
                    (long) b.valor() * a.peso(), (long) a.valor() * b.peso()))
                    .thenComparingInt(Articulo::id);

    /** Valor de mayor a menor. */
    public static final Comparator<Articulo> POR_VALOR =
            Comparator.comparingInt(Articulo::valor).reversed().thenComparingInt(Articulo::id);

    /** Peso de menor a mayor. */
    public static final Comparator<Articulo> POR_PESO =
            Comparator.comparingInt(Articulo::peso).thenComparingInt(Articulo::id);

    private CriteriosVoraz() {
    }
}
