package mx.tecnm.knaplab.paralelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;
import java.util.concurrent.atomic.LongAdder;

import mx.tecnm.knaplab.Articulo;
import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.ObservadorBusqueda;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;
import mx.tecnm.knaplab.algoritmos.Voraz;

/**
 * Ramificación y poda paralela: los primeros {@code profundidadCorte} niveles del árbol se reparten
 * como tareas de Fork/Join y, a partir de ese nivel, cada subárbol se explora en secuencia con el
 * mismo código de {@link RamificacionPoda#explorarDesde}. Todas las tareas comparten una
 * {@link IncumbenteCompartido}, un {@link LongAdder} de nodos y la {@link Cancelacion}.
 *
 * <p>Con {@code profundidadCorte = 0} todo el trabajo lo hace una sola llamada a
 * {@code explorarDesde}: da el mismo valor y el mismo número de nodos que "rp".
 *
 * <p>No guarda estado entre llamadas: lo de cada llamada vive en un objeto {@link Ejecucion} nuevo.
 * Usa el {@link ForkJoinPool} que recibe, nunca el común; quien crea el pool lo cierra.
 */
public final class RyPParalela implements SolverCancelable {

    private final RamificacionPoda secuencial = new RamificacionPoda();
    private final ForkJoinPool pool;
    private final int profundidadCorte;

    public RyPParalela(ForkJoinPool pool, int profundidadCorte) {
        this.pool = Objects.requireNonNull(pool, "pool");
        if (profundidadCorte < 0) {
            throw new IllegalArgumentException("La profundidad de corte no puede ser negativa: " + profundidadCorte);
        }
        this.profundidadCorte = profundidadCorte;
    }

    /** Los eventos salen de la búsqueda secuencial, igual que en "rp". */
    public void suscribir(ObservadorBusqueda o) {
        secuencial.suscribir(o);
    }

    @Override
    public String nombre() {
        return "rp-par";
    }

    @Override
    public Solucion resolver(Instancia instancia, Cancelacion cancelacion) {
        return resolverConConteo(instancia, cancelacion).solucion();
    }

    /** Resuelve desde la raíz y devuelve también los nodos explorados. */
    public ResultadoRyP resolverConConteo(Instancia instancia, Cancelacion cancelacion) {
        Ejecucion ejecucion = new Ejecucion(instancia, Objects.requireNonNull(cancelacion, "cancelacion"));
        pool.invoke(ejecucion.new NodoTask(new NodoInicial(0, 0, 0, List.of())));
        return new ResultadoRyP(ejecucion.incumbente.actual(), ejecucion.nodos.sum());
    }

    /** Lo compartido por todas las tareas de una llamada. */
    private final class Ejecucion {

        private final List<Articulo> ordenados;
        private final int capacidad;
        private final IncumbenteCompartido incumbente;
        private final LongAdder nodos = new LongAdder();
        private final Cancelacion cancelacion;

        Ejecucion(Instancia instancia, Cancelacion cancelacion) {
            this.ordenados = RamificacionPoda.ordenarPorRazon(instancia);
            this.capacidad = instancia.capacidad();
            this.incumbente = new IncumbenteCompartido(new Voraz().resolver(instancia));
            this.cancelacion = cancelacion;
        }

        /** Un nodo de los primeros niveles del árbol. */
        private final class NodoTask extends RecursiveAction {

            private final NodoInicial nodo;

            NodoTask(NodoInicial nodo) {
                this.nodo = nodo;
            }

            @Override
            protected void compute() {
                SolverCancelable.revisar(cancelacion, nombre());
                int nivel = nodo.nivel();
                if (RamificacionPoda.cotaDantzig(ordenados, capacidad, nivel, nodo.peso(), nodo.valor())
                        <= incumbente.valor()) {
                    nodos.increment();
                    return;
                }
                if (nivel < profundidadCorte && nivel < ordenados.size()) {
                    nodos.increment();
                    Articulo articulo = ordenados.get(nivel);
                    List<NodoTask> hijas = new ArrayList<>(2);
                    if (nodo.peso() + articulo.peso() <= capacidad) {
                        hijas.add(new NodoTask(new NodoInicial(nivel + 1, nodo.peso() + articulo.peso(),
                                nodo.valor() + articulo.valor(), conId(nodo.seleccionados(), articulo.id()))));
                    }
                    hijas.add(new NodoTask(new NodoInicial(nivel + 1, nodo.peso(), nodo.valor(),
                            new ArrayList<>(nodo.seleccionados()))));
                    invokeAll(hijas);
                    return;
                }
                secuencial.explorarDesde(ordenados, capacidad, nodo, incumbente, nodos, cancelacion);
            }
        }
    }

    /** Lista nueva con {@code id} insertado en su lugar, para conservar el orden ascendente. */
    private static List<Integer> conId(List<Integer> ids, int id) {
        List<Integer> nueva = new ArrayList<>(ids.size() + 1);
        int i = 0;
        while (i < ids.size() && ids.get(i) < id) {
            nueva.add(ids.get(i++));
        }
        nueva.add(id);
        while (i < ids.size()) {
            nueva.add(ids.get(i++));
        }
        return nueva;
    }
}
