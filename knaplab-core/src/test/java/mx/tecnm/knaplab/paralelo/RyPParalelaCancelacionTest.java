package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

/**
 * La búsqueda sobre FC_n200_r1000_s1 arranca en otro hilo, se cancela a los 100 ms y debe terminar
 * con {@link CanceladoException} en menos de 1 segundo. La instancia no termina antes de 100 ms.
 */
class RyPParalelaCancelacionTest {

    private static final Instancia INSTANCIA = Generador.generar(200, 1000, ClaseInstancia.FC, 1);
    private static ForkJoinPool POOL;

    @BeforeAll
    static void crearPool() {
        POOL = new ForkJoinPool(8);
    }

    @AfterAll
    static void cerrarPool() {
        POOL.close();
    }

    @Test
    @Timeout(60)
    void laParalelaTerminaConCanceladoExceptionEnMenosDeUnSegundo() throws Exception {
        cancelarALos100ms(cancelacion -> new RyPParalela(POOL, 3).resolver(INSTANCIA, cancelacion));
    }

    @Test
    @Timeout(60)
    void laSecuencialTambienSeCancela() throws Exception {
        cancelarALos100ms(cancelacion -> new RamificacionPoda().resolver(INSTANCIA, cancelacion));
    }

    private static void cancelarALos100ms(Function<Cancelacion, Solucion> busqueda) throws Exception {
        Cancelacion cancelacion = new Cancelacion();
        ExecutorService otroHilo = Executors.newSingleThreadExecutor();
        try {
            CompletableFuture<Solucion> resultado =
                    CompletableFuture.supplyAsync(() -> busqueda.apply(cancelacion), otroHilo);
            Thread.sleep(100);
            assertFalse(resultado.isDone(), "la instancia terminó antes de 100 ms: usar la siguiente semilla");

            long inicio = System.nanoTime();
            cancelacion.cancelar();
            ExecutionException falla = null;
            try {
                resultado.get(1, TimeUnit.SECONDS);
            } catch (ExecutionException e) {
                falla = e;
            }
            long milisegundos = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicio);

            assertTrue(falla != null, "la búsqueda terminó sin cancelarse");
            assertInstanceOf(CanceladoException.class, falla.getCause());
            assertTrue(milisegundos < 1000, "tardó " + milisegundos + " ms en detenerse");
        } finally {
            otroHilo.shutdownNow();
        }
    }
}
