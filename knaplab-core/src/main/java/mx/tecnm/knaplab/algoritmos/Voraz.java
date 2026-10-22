package mx.tecnm.knaplab.algoritmos;

import java.util.Arrays;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/** Algoritmo voraz: toma los artículos por razón valor/peso descendente mientras quepan. */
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
        Arrays.sort(idx, (a, b) -> Double.compare(
                (double) valores[b] / pesos[b], (double) valores[a] / pesos[a]));
        int restante = instancia.capacidad();
        for (int i : idx) {
            if (pesos[i] <= restante) { seleccion[i] = 1; restante -= pesos[i]; }
        }
        return Solucion.deSeleccion(instancia, seleccion);
    }
}
