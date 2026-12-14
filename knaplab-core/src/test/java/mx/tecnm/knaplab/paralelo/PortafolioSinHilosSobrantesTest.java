package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

/** Cuando resolverConDetalle regresa, ninguna copia de los exactos sigue ejecutándose. */
class PortafolioSinHilosSobrantesTest {

    private static final Instancia INSTANCIA = Generador.generar(20, 100, ClaseInstancia.NC, 1);

    @Test
    @Timeout(60)
    void alGanarUnExactoElOtroYaTermino() {
        ExactoLento rapido = new ExactoLento("rapido", 50);
        ExactoLento lento = new ExactoLento("lento", 5000);

        new Portafolio(Duration.ofSeconds(10), List.of(rapido, lento), new Voraz()).resolverConDetalle(INSTANCIA);

        assertEquals(0, rapido.enEjecucion.get());
        assertEquals(0, lento.enEjecucion.get());
    }

    @Test
    @Timeout(60)
    void alAgotarseElTiempoNingunExactoSigueTrabajando() {
        ExactoLento primero = new ExactoLento("primero", 5000);
        ExactoLento segundo = new ExactoLento("segundo", 5000);

        ResultadoPortafolio resultado = new Portafolio(Duration.ofMillis(100), List.of(primero, segundo), new Voraz())
                .resolverConDetalle(INSTANCIA);

        assertEquals("voraz", resultado.ganador());
        assertEquals(0, primero.enEjecucion.get());
        assertEquals(0, segundo.enEjecucion.get());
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
