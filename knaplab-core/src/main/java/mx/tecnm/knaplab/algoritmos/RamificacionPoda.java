package mx.tecnm.knaplab.algoritmos;

import java.util.Arrays;

import mx.tecnm.knaplab.Articulo;
import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Ramificación y poda: búsqueda en profundidad sobre los artículos ordenados por razón valor/peso,
 * con la cota superior de la relajación fraccionaria (cota de Dantzig) y la solución voraz como
 * incumbente inicial.
 *
 * <p>Tiempo O(n 2^n) en el peor caso, porque cada nodo calcula la cota en O(n), aunque la poda
 * suele explorar muchos menos nodos; espacio O(n).
 * La clase no guarda estado entre llamadas: cada búsqueda usa sus propias variables.
 */
public class RamificacionPoda implements Solver {

    /** Solución encontrada y número de nodos que visitó la búsqueda. */
    public record Resultado(Solucion solucion, long nodosExplorados) {
    }

    @Override
    public String nombre() {
        return "rp";
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        return explorar(instancia).solucion();
    }

    /** Resuelve la instancia y reporta los nodos explorados. */
    public Resultado explorar(Instancia instancia) {
        Busqueda busqueda = new Busqueda(instancia);
        busqueda.explorar(0, 0, 0);
        return new Resultado(Solucion.deSeleccion(instancia, busqueda.mejorSeleccion), busqueda.nodos);
    }

    /** Estado de una sola búsqueda. */
    private static final class Busqueda {

        private final int capacidad;
        private final Articulo[] articulos;
        private final boolean[] enCurso;
        private final int[] mejorSeleccion;
        private long mejorValor;
        private long nodos;

        Busqueda(Instancia instancia) {
            capacidad = instancia.capacidad();
            articulos = instancia.articulos().toArray(new Articulo[0]);
            // Comparación exacta en long: a/b > c/d equivale a a·d > c·b. El orden es estable.
            Arrays.sort(articulos, (a, b) -> Long.compare(
                    (long) b.valor() * a.peso(), (long) a.valor() * b.peso()));
            enCurso = new boolean[articulos.length];
            mejorSeleccion = new int[articulos.length];
            Solucion voraz = new Voraz().resolver(instancia);
            voraz.seleccionados().forEach(id -> mejorSeleccion[id] = 1);
            mejorValor = voraz.valor();
        }

        void explorar(int i, long peso, long valor) {
            nodos++;
            if (valor > mejorValor) {
                guardarMejor(valor);
            }
            if (i == articulos.length || cotaDantzig(i, peso, valor) <= mejorValor) {
                return;
            }
            if (peso + articulos[i].peso() <= capacidad) {
                enCurso[i] = true;
                explorar(i + 1, peso + articulos[i].peso(), valor + articulos[i].valor());
                enCurso[i] = false;
            }
            explorar(i + 1, peso, valor);
        }

        /**
         * Valor acumulado más el de llenar la capacidad restante con los artículos siguientes,
         * tomando una fracción del primero que no cabe. Se redondea hacia abajo porque todo valor
         * alcanzable es entero, y se calcula con enteros para evitar errores de redondeo.
         */
        private long cotaDantzig(int desde, long peso, long valor) {
            long restante = capacidad - peso;
            long cota = valor;
            for (int j = desde; j < articulos.length; j++) {
                if (articulos[j].peso() > restante) {
                    return cota + articulos[j].valor() * restante / articulos[j].peso();
                }
                restante -= articulos[j].peso();
                cota += articulos[j].valor();
            }
            return cota;
        }

        private void guardarMejor(long valor) {
            mejorValor = valor;
            Arrays.fill(mejorSeleccion, 0);
            for (int i = 0; i < articulos.length; i++) {
                if (enCurso[i]) {
                    mejorSeleccion[articulos[i].id()] = 1;
                }
            }
        }
    }
}
