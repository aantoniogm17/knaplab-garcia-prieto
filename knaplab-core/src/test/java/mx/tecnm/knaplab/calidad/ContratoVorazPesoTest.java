package mx.tecnm.knaplab.calidad;

import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.CriteriosVoraz;
import mx.tecnm.knaplab.algoritmos.Voraz;

class ContratoVorazPesoTest extends ContratoSolverTest {

    @Override
    public Solver crear() {
        return new Voraz("voraz-peso", CriteriosVoraz.POR_PESO);
    }
}
