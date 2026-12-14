package mx.tecnm.knaplab.paralelo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntFunction;

/**
 * Arranca 8 tareas a la vez, como en la prueba de estrés de P1: cada hilo avisa que está listo y
 * espera la misma señal de salida ({@code CountDownLatch} con cuenta 1).
 */
final class Simultaneos {

    static final int HILOS = 8;

    private Simultaneos() {
    }

    /** Ejecuta {@code tarea.apply(h)} en el hilo h (0 a 7) y devuelve los futuros en orden de hilo. */
    static <T> List<Future<T>> correr(IntFunction<Callable<T>> tarea) throws InterruptedException {
        ExecutorService hilos = Executors.newFixedThreadPool(HILOS);
        try {
            CountDownLatch listos = new CountDownLatch(HILOS);
            CountDownLatch salida = new CountDownLatch(1);
            List<Future<T>> futuros = new ArrayList<>();
            for (int h = 0; h < HILOS; h++) {
                Callable<T> cuerpo = tarea.apply(h);
                futuros.add(hilos.submit(() -> {
                    listos.countDown();
                    salida.await();
                    return cuerpo.call();
                }));
            }
            listos.await();
            salida.countDown();
            for (Future<T> futuro : futuros) {
                try {
                    futuro.get();
                } catch (ExecutionException e) {
                    // Cada prueba revisa sus propias fallas.
                }
            }
            return futuros;
        } finally {
            hilos.shutdown();
        }
    }
}
