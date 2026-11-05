package mx.tecnm.knaplab.calidad;

import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.CriteriosVoraz;
import mx.tecnm.knaplab.algoritmos.Voraz;

class ContratoVorazValorTest extends ContratoSolverTest {

    @Override
    public Solver crear() {
        return new Voraz("voraz-valor", CriteriosVoraz.POR_VALOR);
    }
}
