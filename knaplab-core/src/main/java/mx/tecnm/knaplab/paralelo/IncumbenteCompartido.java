package mx.tecnm.knaplab.paralelo;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import mx.tecnm.knaplab.Solucion;

/**
 * Mejor solución conocida, compartida entre los hilos de una búsqueda. Corrige los dos defectos de
 * la versión original sin candados:
 *
 * <ul>
 *   <li>Valor y selección viajan juntos en una sola {@link Solucion} inmutable, así que nunca se
 *       observa el valor de una propuesta con la selección de otra.
 *   <li>"Comprobar y luego actuar" se hace con {@link AtomicReference#compareAndSet}: si otro hilo
 *       cambió la incumbente entre la lectura y la escritura, la escritura falla y se vuelve a
 *       comparar con el valor nuevo, así que nunca se pierde una mejora.
 * </ul>
 */
public final class IncumbenteCompartido {

    private final AtomicReference<Solucion> actual;

    public IncumbenteCompartido(Solucion inicial) {
        this.actual = new AtomicReference<>(Objects.requireNonNull(inicial, "inicial"));
    }

    /** Guarda {@code candidata} si su valor es estrictamente mayor; devuelve si quedó como incumbente. */
    public boolean proponer(Solucion candidata) {
        Objects.requireNonNull(candidata, "candidata");
        Solucion vista = actual.get();
        while (candidata.valor() > vista.valor()) {
            Solucion testigo = actual.compareAndExchange(vista, candidata);
            if (testigo == vista) {
                return true;
            }
            vista = testigo;
        }
        return false;
    }

    public Solucion actual() {
        return actual.get();
    }

    /** Igual a {@code actual().valor()}. */
    public long valor() {
        return actual.get().valor();
    }
}
