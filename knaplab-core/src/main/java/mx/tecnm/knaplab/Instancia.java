package mx.tecnm.knaplab;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Instancia inmutable del problema de la mochila 0/1.
 *
 * <p>Se crea con {@code Instancia.builder()...build()}. Los artículos se guardan con
 * {@link List#copyOf} y sus {@code id} van de 0 a n−1 en orden.
 */
public record Instancia(int capacidad, List<Articulo> articulos) {

    public Instancia {
        if (capacidad < 0) {
            throw new IllegalArgumentException("La capacidad no puede ser negativa: " + capacidad);
        }
        articulos = List.copyOf(Objects.requireNonNull(articulos, "articulos"));
        if (articulos.isEmpty()) {
            throw new IllegalArgumentException("La instancia debe tener al menos un artículo");
        }
        for (int i = 0; i < articulos.size(); i++) {
            if (articulos.get(i).id() != i) {
                throw new IllegalArgumentException(
                        "Los id deben ir de 0 a n-1 en orden; en la posición " + i
                                + " se encontró el id " + articulos.get(i).id());
            }
        }
    }

    /** Número de artículos de la instancia. */
    public int n() {
        return articulos.size();
    }

    /** Pesos de los artículos indexados por {@code id}; cada llamada devuelve un arreglo nuevo. */
    public int[] pesos() {
        return articulos.stream().mapToInt(Articulo::peso).toArray();
    }

    /** Valores de los artículos indexados por {@code id}; cada llamada devuelve un arreglo nuevo. */
    public int[] valores() {
        return articulos.stream().mapToInt(Articulo::valor).toArray();
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Construye una {@link Instancia} asignando los {@code id} en orden de inserción. */
    public static final class Builder {

        private Integer capacidad;
        private final List<Articulo> articulos = new ArrayList<>();

        private Builder() {
        }

        public Builder capacidad(int capacidad) {
            this.capacidad = capacidad;
            return this;
        }

        /** Agrega un artículo; su {@code id} es el número de artículos agregados antes. */
        public Builder agregar(int peso, int valor) {
            articulos.add(new Articulo(articulos.size(), peso, valor));
            return this;
        }

        public Instancia build() {
            if (capacidad == null) {
                throw new IllegalArgumentException("No se definió la capacidad");
            }
            if (capacidad < 0) {
                throw new IllegalArgumentException("La capacidad no puede ser negativa: " + capacidad);
            }
            if (articulos.isEmpty()) {
                throw new IllegalArgumentException("La instancia debe tener al menos un artículo");
            }
            return new Instancia(capacidad, articulos);
        }
    }
}
