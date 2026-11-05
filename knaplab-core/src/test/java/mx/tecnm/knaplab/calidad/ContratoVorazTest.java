package mx.tecnm.knaplab.calidad;

import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.Voraz;

class ContratoVorazTest extends ContratoSolverTest {

    @Override
    public Solver crear() {
        return new Voraz();
    }
}
