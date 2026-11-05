package mx.tecnm.knaplab.calidad;

import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;
import mx.tecnm.knaplab.decoradores.DecoradorBitacora;
import mx.tecnm.knaplab.decoradores.DecoradorCache;
import mx.tecnm.knaplab.decoradores.DecoradorTiempo;

/** Los decoradores anidados también son un {@link Solver} y deben cumplir el mismo contrato. */
class ContratoDecoradoresTest extends ContratoSolverTest {

    @Override
    public Solver crear() {
        Solver conTiempo = new DecoradorTiempo(new ProgramacionDinamica(), nanos -> { });
        Solver conBitacora = new DecoradorBitacora(conTiempo, linea -> { });
        return new DecoradorCache(conBitacora);
    }
}
