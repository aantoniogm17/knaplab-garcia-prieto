package mx.tecnm.knaplab.algoritmos;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

import mx.tecnm.knaplab.Articulo;
import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Algoritmo voraz: ordena los artículos con su criterio y toma cada uno que quepa. El criterio es
 * un parámetro (patrón Strategy en una interfaz funcional); por omisión, {@link CriteriosVoraz#POR_RAZON}.
 *
 * <p>Tiempo O(n log n) por el ordenamiento; espacio O(n).
 *
 * <p>No siempre es óptimo. Contraejemplo de 3 artículos, con capacidad 50 y artículos
 * (peso, valor) = (10, 60), (20, 100) y (30, 120): las razones son 6, 5 y 4, así que toma los dos
 * primeros y obtiene valor 160; el tercero ya no cabe. El óptimo son los dos últimos, con valor 220.
 */
public class Voraz implements Solver {

    private final String nombre;
    private final Comparator<Articulo> criterio;

    public Voraz() {
        this("voraz", CriteriosVoraz.POR_RAZON);
    }

    public Voraz(String nombre, Comparator<Articulo> criterio) {
        this.nombre = Objects.requireNonNull(nombre, "nombre");
        this.criterio = Objects.requireNonNull(criterio, "criterio");
    }

    @Override
    public String nombre() {
        return nombre;
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        Articulo[] ordenados = instancia.articulos().toArray(new Articulo[0]);
        Arrays.sort(ordenados, criterio);
        int[] seleccion = new int[ordenados.length];
        int restante = instancia.capacidad();
        for (Articulo articulo : ordenados) {
            if (articulo.peso() <= restante) {
                seleccion[articulo.id()] = 1;
                restante -= articulo.peso();
            }
        }
        return Solucion.deSeleccion(instancia, seleccion);
    }
}
