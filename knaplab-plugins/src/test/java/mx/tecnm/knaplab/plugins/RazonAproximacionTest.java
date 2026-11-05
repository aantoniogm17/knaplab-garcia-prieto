package mx.tecnm.knaplab.plugins;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.FuerzaBruta;
import mx.tecnm.knaplab.calidad.InstanciasPrueba;

class RazonAproximacionTest {

    @Test
    void obtieneAlMenosLaMitadDelOptimoEnLasMilInstancias() {
        Solver mejorado = new VorazMejorado();
        Solver oraculo = new FuerzaBruta();
        for (int i = 0; i < InstanciasPrueba.TODAS.size(); i++) {
            Instancia instancia = InstanciasPrueba.TODAS.get(i);
            long valor = mejorado.resolver(instancia).valor();
            long optimo = oraculo.resolver(instancia).valor();
            assertTrue(2 * valor >= optimo, "semilla " + (i + 1) + ": " + valor + " de " + optimo);
        }
    }
}
