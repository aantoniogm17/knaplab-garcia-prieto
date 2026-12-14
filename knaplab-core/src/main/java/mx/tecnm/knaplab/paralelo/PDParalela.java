package mx.tecnm.knaplab.paralelo;

import java.util.Objects;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;

/**
 * Programación dinámica con las columnas de cada fila calculadas en paralelo con Fork/Join.
 *
 * <p>Cada fila depende solo de la anterior, así que sus columnas son independientes. Guarda dos
 * filas de valores ({@code long[C+1]}) y una matriz {@code boolean[n][C+1]} que registra si el
 * artículo i se tomó con capacidad c, para reconstruir la selección en secuencia. Tiempo O(nC) de
 * trabajo total y espacio O(nC) bits.
 *
 * <p>No guarda estado entre llamadas: las filas viven en un objeto {@link Tabla} nuevo en cada
 * llamada. Usa el {@link ForkJoinPool} que recibe, nunca el común; quien crea el pool lo cierra.
 */
public final class PDParalela implements SolverCancelable {

    /** Máximo de n × (C+1) celdas de la matriz {@code toma}. */
    public static final long MAX_CELDAS = 200_000_000L;

    private final ForkJoinPool pool;
    private final int umbral;

    /** @param umbral columnas a partir de las cuales una tarea se divide a la mitad */
    public PDParalela(ForkJoinPool pool, int umbral) {
        this.pool = Objects.requireNonNull(pool, "pool");
        if (umbral <= 0) {
            throw new IllegalArgumentException("El umbral debe ser positivo: " + umbral);
        }
        this.umbral = umbral;
    }

    @Override
    public String nombre() {
        return "pd-par";
    }

    @Override
    public Solucion resolver(Instancia instancia, Cancelacion cancelacion) {
        Objects.requireNonNull(cancelacion, "cancelacion");
        long celdas = (long) instancia.n() * (instancia.capacidad() + 1L);
        if (celdas > MAX_CELDAS) {
            throw new KnapLabException("La matriz de la programación dinámica paralela tendría " + celdas
                    + " celdas; el máximo es " + MAX_CELDAS);
        }
        return new Tabla(instancia).calcular(cancelacion);
    }

    /** Estado de una sola llamada: las dos filas, la matriz {@code toma} y los datos de la instancia. */
    private final class Tabla {

        private final Instancia instancia;
        private final int[] pesos;
        private final int[] valores;
        private final int capacidad;
        private final boolean[][] toma;
        private long[] anterior;
        private long[] actual;

        Tabla(Instancia instancia) {
            this.instancia = instancia;
            this.pesos = instancia.pesos();
            this.valores = instancia.valores();
            this.capacidad = instancia.capacidad();
            this.toma = new boolean[pesos.length][capacidad + 1];
            this.anterior = new long[capacidad + 1];
            this.actual = new long[capacidad + 1];
        }

        Solucion calcular(Cancelacion cancelacion) {
            for (int i = 0; i < pesos.length; i++) {
                SolverCancelable.revisar(cancelacion, nombre());
                // Cuando invoke regresa, todas las columnas de la fila están escritas: es la barrera.
                pool.invoke(new FilaTask(i, 0, capacidad + 1));
                long[] intercambio = anterior;
                anterior = actual;
                actual = intercambio;
            }
            int[] seleccion = new int[pesos.length];
            for (int i = pesos.length - 1, c = capacidad; i >= 0; i--) {
                if (toma[i][c]) {
                    seleccion[i] = 1;
                    c -= pesos[i];
                }
            }
            return Solucion.deSeleccion(instancia, seleccion);
        }

        /**
         * Calcula las columnas [desde, hasta) de la fila del artículo i. Solo lee {@code anterior} y
         * solo escribe su propio rango de {@code actual} y de {@code toma[i]}, así que las tareas
         * hermanas no comparten ninguna celda que se escriba.
         */
        private final class FilaTask extends RecursiveAction {

            private final int i;
            private final int desde;
            private final int hasta;

            FilaTask(int i, int desde, int hasta) {
                this.i = i;
                this.desde = desde;
                this.hasta = hasta;
            }

            @Override
            protected void compute() {
                if (hasta - desde <= umbral) {
                    calcularRango();
                    return;
                }
                int mitad = (desde + hasta) >>> 1;
                invokeAll(new FilaTask(i, desde, mitad), new FilaTask(i, mitad, hasta));
            }

            private void calcularRango() {
                int peso = pesos[i];
                int valor = valores[i];
                boolean[] tomaFila = toma[i];
                for (int c = desde; c < hasta; c++) {
                    long sinTomar = anterior[c];
                    if (peso <= c && anterior[c - peso] + valor > sinTomar) {
                        actual[c] = anterior[c - peso] + valor;
                        tomaFila[c] = true;
                    } else {
                        actual[c] = sinTomar;
                    }
                }
            }
        }
    }
}
