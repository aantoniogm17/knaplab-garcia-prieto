package mx.tecnm.knaplab.bench;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import mx.tecnm.knaplab.paralelo.CanceladoException;
import mx.tecnm.knaplab.paralelo.Cancelacion;
import mx.tecnm.knaplab.paralelo.ResultadoRyP;

/**
 * Ejecuta una búsqueda con límite de tiempo: crea una {@link Cancelacion} nueva, programa su
 * activación con un {@link ScheduledExecutorService} y mide con {@code System.nanoTime}.
 */
final class EjecucionLimitada implements AutoCloseable {

    /** Resultado de una ejecución; {@code resultado} es {@code null} si se agotó el límite. */
    record Medicion(double milisegundos, ResultadoRyP resultado) {

        boolean agotoLimite() {
            return resultado == null;
        }
    }

    private final ScheduledExecutorService reloj = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread hilo = new Thread(r, "limite-de-tiempo");
        hilo.setDaemon(true);
        return hilo;
    });
    private final long limiteMs;

    EjecucionLimitada(long limiteMs) {
        this.limiteMs = limiteMs;
    }

    Medicion medir(Function<Cancelacion, ResultadoRyP> busqueda) {
        Cancelacion cancelacion = new Cancelacion();
        ScheduledFuture<?> alarma = reloj.schedule(cancelacion::cancelar, limiteMs, TimeUnit.MILLISECONDS);
        long inicio = System.nanoTime();
        try {
            ResultadoRyP resultado = busqueda.apply(cancelacion);
            return new Medicion((System.nanoTime() - inicio) / 1e6, resultado);
        } catch (CanceladoException e) {
            return new Medicion(limiteMs, null);
        } finally {
            alarma.cancel(false);
        }
    }

    @Override
    public void close() {
        reloj.shutdownNow();
    }
}
