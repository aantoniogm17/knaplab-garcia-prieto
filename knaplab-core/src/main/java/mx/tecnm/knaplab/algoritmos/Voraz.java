package mx.tecnm.knaplab.algoritmos;

import java.util.Arrays;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Algoritmo voraz: ordena por razón valor/peso descendente, con empates resueltos por menor
 * índice, y toma cada artículo que quepa.
 *
 * <p>Tiempo O(n log n) por el ordenamiento; espacio O(n).
 *
 * <p>No siempre es óptimo. Contraejemplo de 3 artículos, con capacidad 50 y artículos
 * (peso, valor) = (10, 60), (20, 100) y (30, 120): las razones son 6, 5 y 4, así que toma los dos
 * primeros y obtiene valor 160; el tercero ya no cabe. El óptimo son los dos últimos, con valor 220.
 */
public class Voraz implements Solver {

    @Override
    public String nombre() {
        return "voraz";
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        int[] pesos = instancia.pesos();
        int[] valores = instancia.valores();
        int n = pesos.length;
        int[] seleccion = new int[n];
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        // Arrays.sort con objetos es estable: los empates conservan el menor índice primero.
        Arrays.sort(idx, (a, b) -> Double.compare(
                (double) valores[b] / pesos[b], (double) valores[a] / pesos[a]));
        int restante = instancia.capacidad();
        for (int i : idx) {
            if (pesos[i] <= restante) { seleccion[i] = 1; restante -= pesos[i]; }
        }
        return Solucion.deSeleccion(instancia, seleccion);
    }
}
