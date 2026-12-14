package mx.tecnm.knaplab.decoradores;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Guarda la solución de cada instancia para no volver a calcularla. Es correcto porque
 * {@link Instancia} y {@link Solucion} son inmutables, se comparan por valor y un {@link Solver}
 * da siempre el mismo resultado para la misma instancia. Las excepciones no se guardan.
 *
 * <p>Es seguro entre hilos y calcula cada instancia una sola vez: el mapa guarda un
 * {@link CompletableFuture} por instancia. El primer hilo coloca un futuro vacío con
 * {@code putIfAbsent} y calcula <b>fuera</b> del mapa; los demás encuentran ese futuro y esperan con
 * {@code join()}. Así el mapa nunca queda bloqueado durante un cálculo largo, como sí ocurriría con
 * {@code computeIfAbsent}. Si el cálculo falla, el futuro se quita del mapa con
 * {@code remove(llave, futuro)} y se completa con la excepción, que reciben todos los que esperaban.
 *
 * <p>La caché no tiene límite de tamaño: vive tanto como el decorador.
 */
public class DecoradorCache extends DecoradorSolver {

    private final ConcurrentHashMap<Instancia, CompletableFuture<Solucion>> soluciones = new ConcurrentHashMap<>();

    public DecoradorCache(Solver interno) {
        super(interno);
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        CompletableFuture<Solucion> futuro = soluciones.get(instancia);
        if (futuro == null) {
            CompletableFuture<Solucion> nuevo = new CompletableFuture<>();
            futuro = soluciones.putIfAbsent(instancia, nuevo);
            if (futuro == null) {
                return calcular(instancia, nuevo);
            }
        }
        return esperar(futuro);
    }

    /** Número de instancias guardadas o en cálculo. */
    public int tamano() {
        return soluciones.size();
    }

    private Solucion calcular(Instancia instancia, CompletableFuture<Solucion> futuro) {
        try {
            Solucion solucion = super.resolver(instancia);
            futuro.complete(solucion);
            return solucion;
        } catch (RuntimeException | Error e) {
            // Primero se quita, para que quien reciba la excepción ya vea la caché sin esta instancia.
            soluciones.remove(instancia, futuro);
            futuro.completeExceptionally(e);
            throw e;
        }
    }

    private static Solucion esperar(CompletableFuture<Solucion> futuro) {
        try {
            return futuro.join();
        } catch (CompletionException e) {
            Throwable causa = e.getCause();
            if (causa instanceof RuntimeException r) {
                throw r;
            }
            if (causa instanceof Error error) {
                throw error;
            }
            throw new KnapLabException("Falló el cálculo de la instancia", causa);
        }
    }
}
