package mx.tecnm.knaplab.algoritmos;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/** Fuerza bruta: enumera los 2^n subconjuntos. Solo oráculo de pruebas; rechaza n > 20. */
public class FuerzaBruta implements Solver {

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
        return Solucion.deSeleccion(instancia, seleccion);
    }
}
