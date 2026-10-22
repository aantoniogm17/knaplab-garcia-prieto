package mx.tecnm.knaplab;

import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import mx.tecnm.knaplab.algoritmos.RegistroSolvers;

public class Optimizador {

    /** Nombres del código legado traducidos a los nombres de KnapLab. */
    private static final Map<String, String> NOMBRES = Map.of(
            "VORAZ", "voraz",
            "DINAMICA", "pd",
            "FUERZA_BRUTA", "fb");

    private static final RegistroSolvers REGISTRO = RegistroSolvers.predeterminado();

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
        String nombre = NOMBRES.get(algoritmo);
        if (nombre == null)
            throw new IllegalArgumentException("Algoritmo desconocido: " + algoritmo);
        Solucion solucion = REGISTRO.crear(nombre).resolver(instancia);

        int[] seleccion = aArreglo(solucion, instancia.n());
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

    /** Convierte la solución al arreglo de ceros y unos que devuelve resolver. */
    private static int[] aArreglo(Solucion solucion, int n) {
        int[] seleccion = new int[n];
        for (int id : solucion.seleccionados()) seleccion[id] = 1;
        return seleccion;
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
}
