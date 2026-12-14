package mx.tecnm.knaplab.bench;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ForkJoinPool;
import java.util.function.Function;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;
import mx.tecnm.knaplab.paralelo.Cancelacion;
import mx.tecnm.knaplab.paralelo.ResultadoRyP;
import mx.tecnm.knaplab.paralelo.RyPParalela;

/**
 * Paso 4 del Experimento 2: ramificación y poda con un programa propio, para poder cortar las
 * ejecuciones largas y contar nodos.
 *
 * <p>Argumentos, en orden: variante ({@code rp} o {@code rp-par}), número de hilos, profundidad de
 * corte, archivo con la lista de instancias y archivo de salida. Con {@code rp}, los hilos son 1 y la
 * profundidad se ignora. Ejemplo, desde la raíz del repositorio:
 * {@code java -Xmx4g -cp knaplab-bench/target/benchmarks.jar mx.tecnm.knaplab.bench.Experimento2RyP
 * rp-par 4 6 resultados/exp2-instancias-ryp.txt resultados/exp2-ryp.csv}.
 *
 * <p>Por instancia: calcula una vez el valor de referencia con "rp"; hace 2 ejecuciones de
 * calentamiento que no se registran y 10 que sí, cada una con una {@link Cancelacion} nueva que se
 * activa a los 30 segundos. Si una ejecución que terminó da un valor distinto al de referencia, se
 * detiene con un error. Agrega las filas al final del archivo de salida, sin borrar las anteriores.
 */
public final class Experimento2RyP {

    static final String ENCABEZADO = "instancia,variante,hilos,repeticion,tiempo_ms,nodos,valor,agoto_limite";
    static final int CALENTAMIENTO = 2;
    static final int REPETICIONES = 10;
    static final long LIMITE_MS = 30_000;

    private Experimento2RyP() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 5) {
            System.err.println("Uso: Experimento2RyP <rp|rp-par> <hilos> <profundidad> <lista> <salida>");
            System.exit(2);
        }
        String variante = args[0];
        int hilos = variante.equals("rp") ? 1 : Integer.parseInt(args[1]);
        int profundidad = Integer.parseInt(args[2]);
        List<String> instancias = Instancias2.lista(Path.of(args[3]));
        Path salida = Path.of(args[4]);
        if (!variante.equals("rp") && !variante.equals("rp-par")) {
            throw new IllegalArgumentException("Variante desconocida: " + variante);
        }

        ForkJoinPool pool = variante.equals("rp-par") ? new ForkJoinPool(hilos) : null;
        try (EjecucionLimitada ejecucion = new EjecucionLimitada(LIMITE_MS);
                BufferedWriter csv = abrir(salida)) {
            Function<Instancia, Function<Cancelacion, ResultadoRyP>> busqueda = crear(variante, pool, profundidad);
            for (String nombre : instancias) {
                Instancia instancia = Instancias2.leer(nombre);
                long referencia = new RamificacionPoda().resolver(instancia).valor();
                for (int r = -CALENTAMIENTO + 1; r <= REPETICIONES; r++) {
                    EjecucionLimitada.Medicion m = ejecucion.medir(busqueda.apply(instancia));
                    if (!m.agotoLimite() && m.resultado().solucion().valor() != referencia) {
                        throw new IllegalStateException(nombre + ": " + variante + " con " + hilos + " hilos dio "
                                + m.resultado().solucion().valor() + " y la referencia es " + referencia + ": hay un defecto");
                    }
                    if (r < 1) {
                        continue;
                    }
                    String fila = String.format(Locale.ROOT, "%s,%s,%d,%d,%.3f,%s,%s,%s", nombre, variante, hilos, r,
                            m.milisegundos(),
                            m.agotoLimite() ? "" : Long.toString(m.resultado().nodos()),
                            m.agotoLimite() ? "" : Long.toString(m.resultado().solucion().valor()),
                            m.agotoLimite());
                    csv.write(fila + "\n");
                    csv.flush();
                    System.out.println(fila);
                }
            }
        } finally {
            if (pool != null) {
                pool.close();
            }
        }
    }

    private static Function<Instancia, Function<Cancelacion, ResultadoRyP>> crear(String variante, ForkJoinPool pool,
            int profundidad) {
        if (variante.equals("rp")) {
            RamificacionPoda rp = new RamificacionPoda();
            return instancia -> c -> rp.resolverConConteo(instancia, c);
        }
        RyPParalela rpPar = new RyPParalela(pool, profundidad);
        return instancia -> c -> rpPar.resolverConConteo(instancia, c);
    }

    /** Abre la salida para agregar filas; escribe el encabezado solo si el archivo no existe o está vacío. */
    private static BufferedWriter abrir(Path salida) {
        try {
            if (salida.toAbsolutePath().getParent() != null) {
                Files.createDirectories(salida.toAbsolutePath().getParent());
            }
            boolean nuevo = !Files.exists(salida) || Files.size(salida) == 0;
            BufferedWriter csv = Files.newBufferedWriter(salida, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            if (nuevo) {
                csv.write(ENCABEZADO + "\n");
            }
            return csv;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo abrir " + salida, e);
        }
    }
}
