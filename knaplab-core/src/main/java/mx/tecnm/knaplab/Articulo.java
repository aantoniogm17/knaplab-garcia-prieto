package mx.tecnm.knaplab;

/**
 * Artículo de una instancia de la mochila 0/1.
 *
 * <p>Peso &gt; 0 y valor &gt;= 0; si no, lanza {@link IllegalArgumentException}.
 */
public record Articulo(int id, int peso, int valor) {

    public Articulo {
        if (peso <= 0) {
            throw new IllegalArgumentException("El peso debe ser mayor que 0: " + peso);
        }
        if (valor < 0) {
            throw new IllegalArgumentException("El valor no puede ser negativo: " + valor);
        }
    }
}
