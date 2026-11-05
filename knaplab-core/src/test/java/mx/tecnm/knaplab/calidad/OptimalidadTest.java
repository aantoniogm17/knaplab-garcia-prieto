package mx.tecnm.knaplab.calidad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.FuerzaBruta;
import mx.tecnm.knaplab.algoritmos.RegistroSolvers;

/** Compara cada algoritmo con la fuerza bruta, que sirve de oráculo, en las 1000 instancias. */
class OptimalidadTest {

    private static final RegistroSolvers REGISTRO = RegistroSolvers.predeterminado();
    private static List<Long> optimos;

    @BeforeAll
    static void calcularOptimos() {
        FuerzaBruta oraculo = new FuerzaBruta();
        optimos = InstanciasPrueba.TODAS.stream().map(i -> oraculo.resolver(i).valor()).toList();
    }

    @ParameterizedTest
    @ValueSource(strings = {"pd", "rp", "externo"})
    void losExactosIgualanALaFuerzaBruta(String nombre) {
        Solver solver = REGISTRO.crear(nombre);
        for (int i = 0; i < optimos.size(); i++) {
            Instancia instancia = InstanciasPrueba.TODAS.get(i);
            assertEquals(optimos.get(i), solver.resolver(instancia).valor(), nombre + ", semilla " + (i + 1));
        }
    }

    @Test
    void elVorazNoSuperaALaFuerzaBruta() {
        Solver voraz = REGISTRO.crear("voraz");
        for (int i = 0; i < optimos.size(); i++) {
            long valor = voraz.resolver(InstanciasPrueba.TODAS.get(i)).valor();
            assertTrue(valor <= optimos.get(i), "voraz, semilla " + (i + 1) + ": " + valor);
        }
    }
}
