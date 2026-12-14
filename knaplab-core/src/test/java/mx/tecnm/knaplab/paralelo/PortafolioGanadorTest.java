package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;
import mx.tecnm.knaplab.algoritmos.Voraz;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

/** Con un exacto que tarda 10 ms y otro que tarda 2 s, gana el primero y el resultado es óptimo. */
class PortafolioGanadorTest {

    @Test
    @Timeout(60)
    void ganaElExactoMasRapido() {
        Instancia instancia = Generador.generar(20, 100, ClaseInstancia.NC, 1);
        ExactoLento rapido = new ExactoLento("rapido", 10);
        ExactoLento lento = new ExactoLento("lento", 2000);
        Portafolio portafolio = new Portafolio(Duration.ofSeconds(10), List.of(lento, rapido), new Voraz());

        ResultadoPortafolio resultado = portafolio.resolverConDetalle(instancia);

        assertEquals("rapido", resultado.ganador());
        assertTrue(resultado.optima());
        assertEquals(new ProgramacionDinamica().resolver(instancia).valor(), resultado.solucion().valor());
    }

    /**
     * Exacto de prueba: tarda un tiempo fijo revisando la cancelación cada 10 ms, cuenta cuántas
     * copias de sí mismo se están ejecutando y devuelve la solución de la programación dinámica.
     */
    static final class ExactoLento implements SolverCancelable {

        private final String nombre;
        private final long milisegundos;
        final AtomicInteger enEjecucion = new AtomicInteger();

        ExactoLento(String nombre, long milisegundos) {
            this.nombre = nombre;
            this.milisegundos = milisegundos;
        }

        @Override
        public String nombre() {
            return nombre;
        }

        @Override
        public Solucion resolver(Instancia instancia, Cancelacion cancelacion) {
            enEjecucion.incrementAndGet();
            try {
                long fin = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(milisegundos);
                while (System.nanoTime() < fin) {
                    SolverCancelable.revisar(cancelacion, nombre);
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new CanceladoException(e);
                    }
                }
                return new ProgramacionDinamica().resolver(instancia);
            } finally {
                enEjecucion.decrementAndGet();
            }
        }
    }
}
