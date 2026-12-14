package mx.tecnm.knaplab.paralelo;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;
import mx.tecnm.knaplab.algoritmos.Voraz;

/**
 * Portafolio de algoritmos: lanza a la vez los exactos y un heurístico, y regresa el primer
 * resultado exacto o, si se acaba el tiempo, el del heurístico.
 *
 * <p>En cada llamada crea su propio ejecutor (un hilo por algoritmo, 3 con la configuración
 * normal) y una sola {@link Cancelacion} compartida. Al terminar, activa la cancelación, espera hasta
 * 2 segundos a que las tareas canceladas terminen y cierra el ejecutor: nunca deja hilos trabajando.
 * Si un exacto falla con una excepción distinta de {@link CanceladoException}, se ignora y se sigue
 * esperando a los demás; si todos fallan, lanza {@link KnapLabException} con la primera falla como
 * causa.
 */
public final class Portafolio implements Solver {

    /** Cuánto se espera, como máximo, a que las tareas canceladas terminen. */
    static final Duration ESPERA_CIERRE = Duration.ofSeconds(2);

    private final Duration limite;
    private final List<SolverCancelable> exactos;
    private final Solver heuristico;

    /** Exactos: "pd" y "rp" secuenciales. Heurístico: "voraz". */
    public Portafolio(Duration limite) {
        this(limite, List.of(new ProgramacionDinamica(), new RamificacionPoda()), new Voraz());
    }

    /** Para elegir otros algoritmos, por ejemplo el voraz mejorado. */
    public Portafolio(Duration limite, List<SolverCancelable> exactos, Solver heuristico) {
        this.limite = Objects.requireNonNull(limite, "limite");
        if (limite.isNegative() || limite.isZero()) {
            throw new IllegalArgumentException("El límite debe ser positivo: " + limite);
        }
        this.exactos = List.copyOf(exactos);
        if (this.exactos.isEmpty()) {
            throw new IllegalArgumentException("Se necesita al menos un algoritmo exacto");
        }
        this.heuristico = Objects.requireNonNull(heuristico, "heuristico");
    }

    @Override
    public String nombre() {
        return "portafolio";
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        return resolverConDetalle(instancia).solucion();
    }

    public ResultadoPortafolio resolverConDetalle(Instancia instancia) {
        Objects.requireNonNull(instancia, "instancia");
        ExecutorService ejecutor = Executors.newFixedThreadPool(exactos.size() + 1);
        Cancelacion cancelacion = new Cancelacion();
        try {
            List<CompletableFuture<Solucion>> tareas = new ArrayList<>();
            for (SolverCancelable exacto : exactos) {
                tareas.add(CompletableFuture.supplyAsync(() -> exacto.resolver(instancia, cancelacion), ejecutor));
            }
            CompletableFuture<Solucion> tareaHeuristica =
                    CompletableFuture.supplyAsync(() -> heuristico.resolver(instancia), ejecutor);

            ResultadoPortafolio exacto = esperarExacto(tareas);
            if (exacto != null) {
                cancelacion.cancelar();
                return exacto;
            }
            cancelacion.cancelar();
            return new ResultadoPortafolio(unir(tareaHeuristica), heuristico.nombre(), false);
        } finally {
            cancelacion.cancelar();
            cerrar(ejecutor);
        }
    }

    /**
     * Espera al primer exacto que termine bien, sin pasar del límite. Devuelve {@code null} si se
     * agotó el tiempo; lanza {@link KnapLabException} si todos fallaron.
     */
    private ResultadoPortafolio esperarExacto(List<CompletableFuture<Solucion>> tareas) {
        long fin = System.nanoTime() + limite.toNanos();
        List<Integer> pendientes = new ArrayList<>();
        for (int i = 0; i < tareas.size(); i++) {
            pendientes.add(i);
        }
        Throwable primeraFalla = null;
        while (!pendientes.isEmpty()) {
            long restante = fin - System.nanoTime();
            if (restante <= 0) {
                return null;
            }
            CompletableFuture<?>[] esperando = pendientes.stream().map(tareas::get).toArray(CompletableFuture[]::new);
            try {
                CompletableFuture.anyOf(esperando).orTimeout(restante, TimeUnit.NANOSECONDS).join();
            } catch (CompletionException e) {
                // Un exacto falló o se agotó el tiempo; se distingue revisando cada tarea.
            }
            for (int k = 0; k < pendientes.size(); k++) {
                int i = pendientes.get(k);
                CompletableFuture<Solucion> tarea = tareas.get(i);
                if (!tarea.isDone()) {
                    continue;
                }
                if (!tarea.isCompletedExceptionally()) {
                    return new ResultadoPortafolio(tarea.join(), exactos.get(i).nombre(), true);
                }
                if (primeraFalla == null) {
                    primeraFalla = causa(tarea);
                }
                pendientes.remove(k--);
            }
        }
        throw new KnapLabException("Todos los algoritmos exactos fallaron", primeraFalla);
    }

    private static Solucion unir(CompletableFuture<Solucion> tarea) {
        try {
            return tarea.join();
        } catch (CompletionException e) {
            throw new KnapLabException("El algoritmo heurístico falló", e.getCause());
        }
    }

    private static Throwable causa(CompletableFuture<?> tarea) {
        try {
            tarea.join();
            return null;
        } catch (CompletionException e) {
            return e.getCause();
        }
    }

    /** Espera hasta {@link #ESPERA_CIERRE} a que las tareas canceladas terminen y cierra el ejecutor. */
    private static void cerrar(ExecutorService ejecutor) {
        ejecutor.shutdown();
        try {
            if (!ejecutor.awaitTermination(ESPERA_CIERRE.toMillis(), TimeUnit.MILLISECONDS)) {
                ejecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            ejecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
