package mx.tecnm.knaplab.algoritmos;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/** Programación dinámica con tabla completa de (n+1)×(C+1) y reconstrucción de la selección. */
public class ProgramacionDinamica implements Solver {

    @Override
    public String nombre() {
        return "pd";
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        int[] pesos = instancia.pesos();
        int[] valores = instancia.valores();
        int capacidad = instancia.capacidad();
        int n = pesos.length;
        int[] seleccion = new int[n];
        long[][] dp = new long[n + 1][capacidad + 1];
        for (int i = 1; i <= n; i++)
            for (int w = 0; w <= capacidad; w++) {
                dp[i][w] = dp[i - 1][w];
                if (pesos[i - 1] <= w)
                    dp[i][w] = Math.max(dp[i][w], dp[i - 1][w - pesos[i - 1]] + valores[i - 1]);
            }
        for (int i = n, w = capacidad; i > 0; i--)
            if (dp[i][w] != dp[i - 1][w]) { seleccion[i - 1] = 1; w -= pesos[i - 1]; }
        return Solucion.deSeleccion(instancia, seleccion);
    }
}
