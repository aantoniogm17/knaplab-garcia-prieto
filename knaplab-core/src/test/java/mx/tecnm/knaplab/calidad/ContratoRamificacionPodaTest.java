package mx.tecnm.knaplab.calidad;

import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;

class ContratoRamificacionPodaTest extends ContratoSolverTest {

    @Override
    Solver crear() {
        return new RamificacionPoda();
    }
}
