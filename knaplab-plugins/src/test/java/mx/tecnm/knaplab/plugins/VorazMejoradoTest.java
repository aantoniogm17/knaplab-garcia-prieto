package mx.tecnm.knaplab.plugins;

import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.calidad.ContratoSolverTest;

/** El plugin hereda el contrato de {@link Solver} gracias al test-jar de knaplab-core. */
class VorazMejoradoTest extends ContratoSolverTest {

    @Override
    public Solver crear() {
        return new VorazMejorado();
    }
}
