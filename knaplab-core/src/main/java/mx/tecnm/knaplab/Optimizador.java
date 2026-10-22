package mx.tecnm.knaplab;

import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Optimizador {

    private static final List<String> bitacora = Collections.synchronizedList(new ArrayList<>());

    /** Copia de solo lectura de la bitácora de tiempos. */
    public static List<String> obtenerBitacora() {
        synchronized (bitacora) {
            return List.copyOf(bitacora);
        }
    }

    public int[] resolver(String algoritmo, int[] pesos, int[] valores, int capacidad,
                          boolean guardarCsv, boolean medirTiempo) {
        Instancia instancia = construirInstancia(algoritmo, pesos, valores, capacidad);
        long inicio = System.nanoTime();
        int[] seleccion;

        if (algoritmo.equals("VORAZ")) {
            seleccion = resolverVoraz(instancia);
        } else if (algoritmo.equals("DINAMICA")) {
            seleccion = resolverDinamica(instancia);
        } else if (algoritmo.equals("FUERZA_BRUTA")) {
            seleccion = resolverFuerzaBruta(instancia);
        } else {
            throw new IllegalArgumentException("Algoritmo desconocido: " + algoritmo);
        }

        if (medirTiempo) {
            registrarTiempo(algoritmo, inicio);
        }
        if (guardarCsv) {
            escribirCsv(algoritmo, seleccion);
        }
        return seleccion;
    }

    /** Valida los arreglos y arma la instancia; el Builder y Articulo validan capacidad, pesos y valores. */
    private static Instancia construirInstancia(String algoritmo, int[] pesos, int[] valores, int capacidad) {
        if (algoritmo == null || pesos == null || valores == null)
            throw new IllegalArgumentException("algoritmo, pesos y valores no pueden ser null");
        if (pesos.length != valores.length)
            throw new IllegalArgumentException("pesos y valores deben tener la misma longitud");
        Instancia.Builder builder = Instancia.builder().capacidad(capacidad);
        for (int i = 0; i < pesos.length; i++)
            builder.agregar(pesos[i], valores[i]);
        return builder.build();
    }

    private static void registrarTiempo(String algoritmo, long inicio) {
        bitacora.add(algoritmo + " tardó " + (System.nanoTime() - inicio) + " ns");
    }

    private static void escribirCsv(String algoritmo, int[] seleccion) {
        try (FileWriter fw = new FileWriter("resultados.csv", true)) {
            fw.write(algoritmo + "," + Arrays.stream(seleccion).mapToObj(String::valueOf)
                    .collect(Collectors.joining(";")) + "\n");
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir resultados.csv", e);
        }
    }

    private static int[] pesos(Instancia instancia) {
        return instancia.articulos().stream().mapToInt(Articulo::peso).toArray();
    }

    private static int[] valores(Instancia instancia) {
        return instancia.articulos().stream().mapToInt(Articulo::valor).toArray();
    }

    private int[] resolverVoraz(Instancia instancia) {
        int[] pesos = pesos(instancia);
        int[] valores = valores(instancia);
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
        return seleccion;
    }

    private int[] resolverDinamica(Instancia instancia) {
        int[] pesos = pesos(instancia);
        int[] valores = valores(instancia);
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
        return seleccion;
    }

    private int[] resolverFuerzaBruta(Instancia instancia) {
        int[] pesos = pesos(instancia);
        int[] valores = valores(instancia);
        int capacidad = instancia.capacidad();
        int n = pesos.length;
        int[] seleccion = new int[n];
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
        return seleccion;
    }
}
