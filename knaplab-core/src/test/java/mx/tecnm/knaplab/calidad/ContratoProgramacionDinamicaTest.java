package mx.tecnm.knaplab.calidad;

import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;

class ContratoProgramacionDinamicaTest extends ContratoSolverTest {

    @Override
    public Solver crear() {
        return new ProgramacionDinamica();
    }
}
