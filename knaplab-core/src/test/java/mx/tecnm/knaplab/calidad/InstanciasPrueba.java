package mx.tecnm.knaplab.calidad;

import java.util.List;
import java.util.stream.IntStream;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

/**
 * Las 1000 instancias de la Parte C4: clase no correlacionada, R = 100, semillas 1 a 1000 y
 * n = 1 + (semilla módulo 20), de modo que n va de 1 a 20.
 */
public final class InstanciasPrueba {

    /** La instancia de la posición {@code i} tiene la semilla {@code i + 1}. */
    public static final List<Instancia> TODAS = IntStream.rangeClosed(1, 1000)
            .mapToObj(semilla -> Generador.generar(1 + semilla % 20, 100, ClaseInstancia.NC, semilla))
            .toList();

    private InstanciasPrueba() {
    }
}
