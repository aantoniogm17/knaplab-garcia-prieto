package mx.tecnm.knaplab.algoritmos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.LongAdder;

import mx.tecnm.knaplab.Articulo;
import mx.tecnm.knaplab.EventoBusqueda;
import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.NuevaIncumbente;
import mx.tecnm.knaplab.ObservadorBusqueda;
import mx.tecnm.knaplab.Progreso;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.paralelo.Cancelacion;
import mx.tecnm.knaplab.paralelo.IncumbenteCompartido;
import mx.tecnm.knaplab.paralelo.NodoInicial;
import mx.tecnm.knaplab.paralelo.ResultadoRyP;
import mx.tecnm.knaplab.paralelo.SolverCancelable;

/**
 * Ramificación y poda: búsqueda en profundidad sobre los artículos ordenados por razón valor/peso,
 * con la cota superior de la relajación fraccionaria (cota de Dantzig) y la solución voraz como
 * incumbente inicial.
 *
 * <p>Tiempo O(n 2^n) en el peor caso, porque cada nodo calcula la cota en O(n), aunque la poda
 * suele explorar muchos menos nodos; espacio O(n).
 *
 * <p>Sus campos solo guardan configuración: todo lo que cambia durante una llamada vive en un objeto
 * {@link Busqueda} nuevo, por lo que un mismo objeto puede usarse desde varios hilos a la vez. La
 * búsqueda puede empezar en cualquier nodo ({@link #explorarDesde}) y comparte la incumbente, el
 * contador de nodos y la cancelación con quien la llama; así la versión paralela reutiliza este
 * mismo código para cada subárbol. Avisa a sus observadores cuando mejora la incumbente y cada
 * {@code intervaloProgreso} nodos propios de una búsqueda.
 */
public class RamificacionPoda implements SolverCancelable {

    /** Cada cuántos nodos explorados se emite un evento {@link Progreso} por omisión. */
    public static final int INTERVALO_NODOS = 10_000;

    /** Cada cuántos nodos propios se revisa la cancelación; potencia de 2. */
    static final int INTERVALO_CANCELACION = 1024;

    private final List<ObservadorBusqueda> observadores = new CopyOnWriteArrayList<>();
    private final int intervaloProgreso;

    public RamificacionPoda() {
        this(INTERVALO_NODOS);
    }

    /** @param intervaloProgreso cada cuántos nodos se emite un evento {@link Progreso} */
    public RamificacionPoda(int intervaloProgreso) {
        if (intervaloProgreso <= 0) {
            throw new IllegalArgumentException("El intervalo debe ser positivo: " + intervaloProgreso);
        }
        this.intervaloProgreso = intervaloProgreso;
    }

    /** Solución encontrada y número de nodos que visitó la búsqueda. */
    public record Resultado(Solucion solucion, long nodosExplorados) {
    }

    public void suscribir(ObservadorBusqueda o) {
        observadores.add(Objects.requireNonNull(o, "observador"));
    }

    @Override
    public String nombre() {
        return "rp";
    }

    @Override
    public Solucion resolver(Instancia instancia) {
        return resolverConConteo(instancia, new Cancelacion()).solucion();
    }

    @Override
    public Solucion resolver(Instancia instancia, Cancelacion cancelacion) {
        return resolverConConteo(instancia, cancelacion).solucion();
    }

    /** Resuelve la instancia y reporta los nodos explorados. */
    public Resultado explorar(Instancia instancia) {
        ResultadoRyP resultado = resolverConConteo(instancia, new Cancelacion());
        return new Resultado(resultado.solucion(), resultado.nodos());
    }

    /** Resuelve desde la raíz y devuelve también los nodos explorados. */
    public ResultadoRyP resolverConConteo(Instancia instancia, Cancelacion cancelacion) {
        List<Articulo> ordenados = ordenarPorRazon(instancia);
        IncumbenteCompartido incumbente = new IncumbenteCompartido(new Voraz().resolver(instancia));
        LongAdder nodos = new LongAdder();
        explorarDesde(ordenados, instancia.capacidad(), new NodoInicial(0, 0, 0, List.of()),
                incumbente, nodos, cancelacion);
        return new ResultadoRyP(incumbente.actual(), nodos.sum());
    }

    /** Explora en secuencia el subárbol que empieza en {@code inicio}. */
    public void explorarDesde(List<Articulo> ordenados, int capacidad, NodoInicial inicio,
            IncumbenteCompartido incumbente, LongAdder nodos, Cancelacion cancelacion) {
        Busqueda busqueda = new Busqueda(ordenados.toArray(new Articulo[0]), capacidad, inicio,
                Objects.requireNonNull(incumbente, "incumbente"), Objects.requireNonNull(nodos, "nodos"),
                Objects.requireNonNull(cancelacion, "cancelacion"));
        try {
            busqueda.explorar(inicio.nivel(), inicio.peso(), inicio.valor());
        } finally {
            busqueda.acumular();
        }
    }

    /** Artículos por razón valor/peso descendente; los empates, por menor {@code id}. */
    public static List<Articulo> ordenarPorRazon(Instancia instancia) {
        Articulo[] ordenados = instancia.articulos().toArray(new Articulo[0]);
        Arrays.sort(ordenados, CriteriosVoraz.POR_RAZON);
        return List.of(ordenados);
    }

    /**
     * Cota de Dantzig del nodo: valor acumulado más el de llenar la capacidad restante con los
     * artículos siguientes, tomando una fracción del primero que no cabe. Se redondea hacia abajo
     * porque todo valor alcanzable es entero, y se calcula con enteros para evitar errores de
     * redondeo.
     */
    public static long cotaDantzig(List<Articulo> ordenados, int capacidad, int desde, long peso, long valor) {
        long restante = capacidad - peso;
        long cota = valor;
        for (int j = desde; j < ordenados.size(); j++) {
            Articulo articulo = ordenados.get(j);
            if (articulo.peso() > restante) {
                return cota + articulo.valor() * restante / articulo.peso();
            }
            restante -= articulo.peso();
            cota += articulo.valor();
        }
        return cota;
    }

    /**
     * Estado de una sola exploración: la selección actual y los nodos propios. La incumbente, el
     * contador global y la cancelación son compartidos. Es una clase interna, y no anidada estática,
     * porque publica sus eventos directamente en la lista de observadores y usa el intervalo del
     * objeto externo.
     */
    private final class Busqueda {

        private final Articulo[] articulos;
        private final int capacidad;
        private final NodoInicial inicio;
        private final IncumbenteCompartido incumbente;
        private final LongAdder nodos;
        private final Cancelacion cancelacion;
        private final boolean[] enCurso;
        private long propios;
        private long sinAcumular;

        Busqueda(Articulo[] articulosOrdenados, int capacidad, NodoInicial inicio,
                IncumbenteCompartido incumbente, LongAdder nodos, Cancelacion cancelacion) {
            this.articulos = articulosOrdenados;
            this.capacidad = capacidad;
            this.inicio = inicio;
            this.incumbente = incumbente;
            this.nodos = nodos;
            this.cancelacion = cancelacion;
            this.enCurso = new boolean[articulosOrdenados.length];
        }

        void explorar(int i, long peso, long valor) {
            contarNodo();
            if (valor > incumbente.valor()) {
                Solucion candidata = new Solucion(idsEnCurso(i), valor, peso);
                if (incumbente.proponer(candidata)) {
                    publicar(new NuevaIncumbente(valor, candidata.seleccionados()));
                }
            }
            if (i == articulos.length || cotaDantzig(i, peso, valor) <= incumbente.valor()) {
                return;
            }
            if (peso + articulos[i].peso() <= capacidad) {
                enCurso[i] = true;
                explorar(i + 1, peso + articulos[i].peso(), valor + articulos[i].valor());
                enCurso[i] = false;
            }
            explorar(i + 1, peso, valor);
        }

        /**
         * Cuenta el nodo. El contador global se actualiza por lotes, para no tocar memoria compartida
         * en cada nodo; antes de revisar la cancelación o de publicar el progreso se vacía el lote.
         */
        private void contarNodo() {
            propios++;
            sinAcumular++;
            if ((propios & (INTERVALO_CANCELACION - 1)) == 0) {
                acumular();
                SolverCancelable.revisar(cancelacion, nombre());
            }
            if (propios % intervaloProgreso == 0) {
                acumular();
                publicar(new Progreso(nodos.sum()));
            }
        }

        /** Suma al contador global los nodos propios que aún no se le habían sumado. */
        void acumular() {
            if (sinAcumular > 0) {
                nodos.add(sinAcumular);
                sinAcumular = 0;
            }
        }

        private void publicar(EventoBusqueda evento) {
            for (ObservadorBusqueda observador : observadores) {
                observador.notificar(evento);
            }
        }

        private long cotaDantzig(int desde, long peso, long valor) {
            long restante = capacidad - peso;
            long cota = valor;
            for (int j = desde; j < articulos.length; j++) {
                if (articulos[j].peso() > restante) {
                    return cota + articulos[j].valor() * restante / articulos[j].peso();
                }
                restante -= articulos[j].peso();
                cota += articulos[j].valor();
            }
            return cota;
        }

        /** {@code id} de los artículos tomados, los del nodo inicial y los de este camino, en orden ascendente. */
        private List<Integer> idsEnCurso(int hasta) {
            List<Integer> ids = new ArrayList<>(inicio.seleccionados());
            for (int j = inicio.nivel(); j < hasta; j++) {
                if (enCurso[j]) {
                    ids.add(articulos[j].id());
                }
            }
            Collections.sort(ids);
            return ids;
        }
    }
}
