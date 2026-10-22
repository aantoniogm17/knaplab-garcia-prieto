package mx.tecnm.knaplab.legacy;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Optimizador {

    public static List<String> bitacora = new ArrayList<>();

    public int[] resolver(String algoritmo, int[] pesos, int[] valores, int capacidad,
                          boolean guardarCsv, boolean medirTiempo) {
        long inicio = System.nanoTime();
        int n = pesos.length;
        int[] seleccion = new int[n];

        if (algoritmo.equals("VORAZ")) {
            Integer[] idx = new Integer[n];
            for (int i = 0; i < n; i++) idx[i] = i;
            Arrays.sort(idx, (a, b) -> Double.compare(
                    (double) valores[b] / pesos[b], (double) valores[a] / pesos[a]));
            int restante = capacidad;
            for (int i : idx) {
                if (pesos[i] <= restante) { seleccion[i] = 1; restante -= pesos[i]; }
            }
        } else if (algoritmo.equals("DINAMICA")) {
            long[][] dp = new long[n + 1][capacidad + 1];
            for (int i = 1; i <= n; i++)
                for (int w = 0; w <= capacidad; w++) {
                    dp[i][w] = dp[i - 1][w];
                    if (pesos[i - 1] <= w)
                        dp[i][w] = Math.max(dp[i][w], dp[i - 1][w - pesos[i - 1]] + valores[i - 1]);
                }
            for (int i = n, w = capacidad; i > 0; i--)
                if (dp[i][w] != dp[i - 1][w]) { seleccion[i - 1] = 1; w -= pesos[i - 1]; }
        } else if (algoritmo.equals("FUERZA_BRUTA")) {
            if (n > 20)
                throw new IllegalArgumentException("FUERZA_BRUTA admite a lo más 20 artículos: n = " + n);
            long mejor = -1;
            for (long m = 0; m < (1L << n); m++) {
                long p = 0, v = 0;
                for (int i = 0; i < n; i++)
                    if ((m & (1L << i)) != 0) { p += pesos[i]; v += valores[i]; }
                if (p <= capacidad && v > mejor) {
                    mejor = v;
                    for (int i = 0; i < n; i++) seleccion[i] = (int) ((m >> i) & 1);
                }
            }
        } else {
            throw new RuntimeException("Algoritmo desconocido: " + algoritmo);
        }

        if (medirTiempo) {
            bitacora.add(algoritmo + " tardó " + (System.nanoTime() - inicio) + " ns");
        }
        if (guardarCsv) {
            try (FileWriter fw = new FileWriter("resultados.csv", true)) {
                fw.write(algoritmo + "," + Arrays.toString(seleccion) + "\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return seleccion;
    }
}
