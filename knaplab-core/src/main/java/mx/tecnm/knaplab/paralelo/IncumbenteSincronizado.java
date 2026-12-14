package mx.tecnm.knaplab.paralelo;

import java.util.Objects;

import mx.tecnm.knaplab.Solucion;

/**
 * La misma corrección que {@link IncumbenteCompartido}, pero con un candado: {@code synchronized}
 * hace que comparar y guardar ocurran sin que otro hilo se intercale, y su liberación y adquisición
 * establecen la relación <i>happens-before</i> entre una escritura y las lecturas posteriores.
 */
public final class IncumbenteSincronizado {

    private Solucion actual;

    public IncumbenteSincronizado(Solucion inicial) {
        this.actual = Objects.requireNonNull(inicial, "inicial");
    }

    /** Guarda {@code candidata} si su valor es estrictamente mayor; devuelve si quedó como incumbente. */
    public synchronized boolean proponer(Solucion candidata) {
        Objects.requireNonNull(candidata, "candidata");
        if (candidata.valor() > actual.valor()) {
            actual = candidata;
            return true;
        }
        return false;
    }

    public synchronized Solucion actual() {
        return actual;
    }

    /** Igual a {@code actual().valor()}. */
    public synchronized long valor() {
        return actual.valor();
    }
}
