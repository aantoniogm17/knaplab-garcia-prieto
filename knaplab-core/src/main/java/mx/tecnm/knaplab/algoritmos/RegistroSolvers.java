package mx.tecnm.knaplab.algoritmos;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.function.Supplier;

import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.externo.AdaptadorSolverExterno;

/**
 * Registro que crea solvers por nombre (Factory Method).
 *
 * <p>Cada nombre se asocia a una fábrica; agregar un algoritmo nuevo solo requiere registrarlo,
 * sin editar ningún {@code if} ni {@code switch}. Cada llamada a {@link #crear} devuelve una
 * instancia nueva.
 */
public final class RegistroSolvers {

    private final Map<String, Supplier<? extends Solver>> fabricas = new LinkedHashMap<>();

    /** Registro con los algoritmos de KnapLab: "voraz", "voraz-valor", "voraz-peso", "pd", "rp", "fb" y "externo". */
    public static RegistroSolvers predeterminado() {
        return new RegistroSolvers()
                .registrar("voraz", Voraz::new)
                .registrar("voraz-valor", () -> new Voraz("voraz-valor", CriteriosVoraz.POR_VALOR))
                .registrar("voraz-peso", () -> new Voraz("voraz-peso", CriteriosVoraz.POR_PESO))
                .registrar("pd", ProgramacionDinamica::new)
                .registrar("rp", RamificacionPoda::new)
                .registrar("fb", FuerzaBruta::new)
                .registrar("externo", AdaptadorSolverExterno::new);
    }

    /** Asocia {@code nombre} con su fábrica; un nombre no se puede registrar dos veces. */
    public RegistroSolvers registrar(String nombre, Supplier<? extends Solver> fabrica) {
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(fabrica, "fabrica");
        if (fabricas.putIfAbsent(nombre, fabrica) != null) {
            throw new IllegalArgumentException("Ya existe un solver registrado como: " + nombre);
        }
        return this;
    }

    /**
     * Registra por su {@code nombre()} cada {@link Solver} que {@link ServiceLoader} encuentre en el
     * classpath, sin que el núcleo lo conozca al compilar.
     *
     * @throws KnapLabException si el nombre de un plugin ya existe
     */
    public void cargarPlugins() {
        ServiceLoader.load(Solver.class).stream().forEach(proveedor -> {
            String nombre = proveedor.get().nombre();
            if (fabricas.containsKey(nombre)) {
                throw new KnapLabException("Ya existe un solver registrado como: " + nombre);
            }
            fabricas.put(nombre, proveedor::get);
        });
    }

    /** Crea el solver registrado con {@code nombre}; lanza {@link KnapLabException} si no existe. */
    public Solver crear(String nombre) {
        Supplier<? extends Solver> fabrica = fabricas.get(nombre);
        if (fabrica == null) {
            throw new KnapLabException("Solver desconocido: " + nombre + "; disponibles: " + nombres());
        }
        return fabrica.get();
    }

    /** Nombres registrados, en orden de registro. */
    public Set<String> nombres() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(fabricas.keySet()));
    }
}
