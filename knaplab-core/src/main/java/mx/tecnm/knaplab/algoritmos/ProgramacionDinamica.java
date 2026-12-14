package mx.tecnm.knaplab.algoritmos;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.paralelo.Cancelacion;
import mx.tecnm.knaplab.paralelo.SolverCancelable;

/**
 * Programación dinámica con tabla completa de (n+1)×(C+1) y reconstrucción de la selección.
 *
 * <p>Tiempo y espacio O(nC). Es pseudopolinomial: es polinomial en el valor numérico de C, pero no
 * en su tamaño en bits; agregar un bit a C duplica el trabajo. Lanza {@link KnapLabException} si
 * la tabla supera {@link #MAX_CELDAS} celdas.
 *
 * <p>Revisa la cancelación al inicio de cada fila de la tabla.
 */
public class ProgramacionDinamica implements SolverCancelable {

    /** Número máximo de celdas de la tabla. */
    public static final long MAX_CELDAS = 100_000_000L;

    @Override
    public String nombre() {
        return "pd";
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        return resolver(instancia, new Cancelacion());
    }

    @Override
    public Solucion resolver(Instancia instancia, Cancelacion cancelacion) {
        int[] pesos = instancia.pesos();
        int[] valores = instancia.valores();
        int capacidad = instancia.capacidad();
        int n = pesos.length;
        validarTamano(n, capacidad);
        int[] seleccion = new int[n];
        long[][] dp = new long[n + 1][capacidad + 1];
        for (int i = 1; i <= n; i++) {
            SolverCancelable.revisar(cancelacion, nombre());
            for (int w = 0; w <= capacidad; w++) {
                dp[i][w] = dp[i - 1][w];
                if (pesos[i - 1] <= w)
                    dp[i][w] = Math.max(dp[i][w], dp[i - 1][w - pesos[i - 1]] + valores[i - 1]);
            }
        }
        for (int i = n, w = capacidad; i > 0; i--)
            if (dp[i][w] != dp[i - 1][w]) { seleccion[i - 1] = 1; w -= pesos[i - 1]; }
        return Solucion.deSeleccion(instancia, seleccion);
    }

    /** Rechaza la instancia antes de reservar la tabla si esta supera el límite de celdas. */
    static void validarTamano(int n, int capacidad) {
        long celdas = (n + 1L) * (capacidad + 1L);
        if (celdas > MAX_CELDAS) {
            throw new KnapLabException(
                    "La tabla de programación dinámica tendría " + celdas + " celdas; el máximo es " + MAX_CELDAS);
        }
    }
}
