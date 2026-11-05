package mx.tecnm.knaplab.algoritmos;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Fuerza bruta: enumera los 2^n subconjuntos. Solo oráculo de pruebas.
 *
 * <p>Tiempo O(n 2^n); espacio O(n). Lanza {@link KnapLabException} si n supera {@link #MAX_ARTICULOS}.
 */
public class FuerzaBruta implements Solver {

    /** Número máximo de artículos que admite. */
    public static final int MAX_ARTICULOS = 20;

    @Override
    public String nombre() {
        return "fb";
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        int[] pesos = instancia.pesos();
        int[] valores = instancia.valores();
        int capacidad = instancia.capacidad();
        int n = pesos.length;
        int[] seleccion = new int[n];
        if (n > MAX_ARTICULOS)
            throw new KnapLabException("La fuerza bruta admite a lo más " + MAX_ARTICULOS + " artículos: n = " + n);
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
        return Solucion.deSeleccion(instancia, seleccion);
    }
}
