package mx.tecnm.knaplab.paralelo;

import java.time.Duration;

import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.calidad.ContratoSolverTest;

/**
 * Contrato de la U1 para el portafolio con límite de 10 segundos. Con empates, "pd" y "rp" pueden
 * dar selecciones óptimas distintas y gana el que termine primero, así que dos llamadas solo deben
 * coincidir en el valor.
 */
class PortafolioTest extends ContratoSolverTest {

    @Override
    protected boolean mismaSeleccionEnCadaLlamada() {
        return false;
    }

    @Override
    public Solver crear() {
        return new Portafolio(Duration.ofSeconds(10));
    }
}
