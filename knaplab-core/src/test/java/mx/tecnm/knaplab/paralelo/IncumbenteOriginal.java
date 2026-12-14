package mx.tecnm.knaplab.paralelo;

import java.util.List;

class IncumbenteOriginal {
    private volatile long mejorValor = 0;
    private volatile List<Integer> mejorSeleccion = List.of();

    void proponer(long valor, List<Integer> seleccion) {
        if (valor > mejorValor) {
            mejorValor = valor;
            mejorSeleccion = seleccion;
        }
    }

    long valor() { return mejorValor; }
    List<Integer> seleccion() { return mejorSeleccion; }
}
