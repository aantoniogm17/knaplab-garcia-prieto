package mx.tecnm.knaplab.calidad;

import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.externo.AdaptadorSolverExterno;

class ContratoAdaptadorSolverExternoTest extends ContratoSolverTest {

    @Override
    public Solver crear() {
        return new AdaptadorSolverExterno();
    }
}
