package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;
import mx.tecnm.knaplab.algoritmos.Voraz;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

/** Un exacto que falla se ignora; si fallan los dos, se lanza KnapLabException con la causa. */
class PortafolioFallaExactoTest {

    private static final Instancia INSTANCIA = Generador.generar(20, 100, ClaseInstancia.NC, 1);

    /** Exacto de prueba que falla de inmediato. */
    static final class ExactoQueFalla implements SolverCancelable {

        @Override
        public String nombre() {
            return "falla";
        }

        @Override
        public Solucion resolver(Instancia instancia, Cancelacion cancelacion) {
            throw new IllegalStateException("falla a propósito");
        }
    }

    @Test
    @Timeout(60)
    void siUnExactoFallaDevuelveElResultadoDelOtro() {
        ExactoLento otro = new ExactoLento("otro", 100);

        ResultadoPortafolio resultado = new Portafolio(Duration.ofSeconds(10),
                List.of(new ExactoQueFalla(), otro), new Voraz()).resolverConDetalle(INSTANCIA);

        assertEquals("otro", resultado.ganador());
        assertTrue(resultado.optima());
    }

    @Test
    @Timeout(60)
    void siAmbosFallanLanzaKnapLabException() {
        Portafolio portafolio = new Portafolio(Duration.ofSeconds(10),
                List.of(new ExactoQueFalla(), new ExactoQueFalla()), new Voraz());

        KnapLabException falla = assertThrows(KnapLabException.class, () -> portafolio.resolverConDetalle(INSTANCIA));

        assertInstanceOf(IllegalStateException.class, falla.getCause());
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
