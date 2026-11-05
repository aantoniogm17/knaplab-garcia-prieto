package mx.tecnm.knaplab.calidad;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.RegistroSolvers;
import mx.tecnm.knaplab.legacy.Optimizador;

/** El grupo de control y KnapLab dan el mismo valor en las 1000 instancias, porque el artículo los compara. */
class EquivalenciaLegadoTest {

    @ParameterizedTest
    @CsvSource({"VORAZ, voraz", "DINAMICA, pd", "FUERZA_BRUTA, fb"})
    void elLegadoYKnapLabDanElMismoValor(String algoritmoLegado, String nombre) {
        Optimizador legado = new Optimizador();
        Solver solver = RegistroSolvers.predeterminado().crear(nombre);
        for (int i = 0; i < InstanciasPrueba.TODAS.size(); i++) {
            Instancia instancia = InstanciasPrueba.TODAS.get(i);
            assertEquals(valorLegado(legado, algoritmoLegado, instancia), solver.resolver(instancia).valor(),
                    nombre + ", semilla " + (i + 1));
        }
    }

    private static long valorLegado(Optimizador legado, String algoritmo, Instancia instancia) {
        int[] valores = instancia.valores();
        int[] seleccion = legado.resolver(algoritmo, instancia.pesos(), valores, instancia.capacidad(), false, false);
        long valor = 0;
        for (int i = 0; i < seleccion.length; i++) {
            valor += (long) seleccion[i] * valores[i];
        }
        return valor;
    }
}
