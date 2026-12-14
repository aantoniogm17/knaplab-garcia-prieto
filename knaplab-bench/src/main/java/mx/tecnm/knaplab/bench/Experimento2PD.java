package mx.tecnm.knaplab.bench;

import java.nio.file.Path;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;
import mx.tecnm.knaplab.instancias.ArchivoInstancias;
import mx.tecnm.knaplab.legacy.Optimizador;
import mx.tecnm.knaplab.paralelo.PDParalela;

/**
 * Experimento 2, programación dinámica: el legado, "pd" y "pd-par" con p hilos. La variante
 * {@code pd-par-p} crea {@code new ForkJoinPool(p)} al inicio de cada corrida y lo cierra al final;
 * acepta cualquier p, aunque la máquina del experimento tiene 4 núcleos lógicos y por eso se miden
 * p = 1, 2 y 4. El umbral solo lo usan las variantes pd-par.
 *
 * <p>Uso: {@code java -jar knaplab-bench/target/benchmarks.jar Experimento2PD -p umbral=U -rf csv
 * -rff resultados/exp2-pd-jmh.csv}.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(value = 2, jvmArgsAppend = "-Xmx4g")
public class Experimento2PD {

    private static final String PREFIJO_PARALELA = "pd-par-";

    @Param({
        "NC_n200_r1000_s1", "NC_n200_r1000_s2", "NC_n200_r1000_s3", "NC_n200_r1000_s4", "NC_n200_r1000_s5",
        "FC_n200_r1000_s1", "FC_n200_r1000_s2", "FC_n200_r1000_s3", "FC_n200_r1000_s4", "FC_n200_r1000_s5",
        "NC_n500_r1000_s1", "NC_n500_r1000_s2", "NC_n500_r1000_s3", "NC_n500_r1000_s4", "NC_n500_r1000_s5",
        "FC_n500_r1000_s1", "FC_n500_r1000_s2", "FC_n500_r1000_s3", "FC_n500_r1000_s4", "FC_n500_r1000_s5"
    })
    String instancia;

    @Param({"legado", "pd", "pd-par-1", "pd-par-2", "pd-par-4"})
    String variante;

    @Param({"4096"})
    int umbral;

    private Instancia datos;
    private boolean esLegado;
    private Optimizador legado;
    private int[] pesos;
    private int[] valores;
    private Solver solver;
    private ForkJoinPool pool;

    @Setup(Level.Trial)
    public void preparar() {
        datos = ArchivoInstancias.leer(Path.of("instancias", instancia + ".csv"));
        esLegado = variante.equals("legado");
        if (esLegado) {
            legado = new Optimizador();
            pesos = datos.pesos();
            valores = datos.valores();
        } else if (variante.equals("pd")) {
            solver = new ProgramacionDinamica();
        } else if (variante.startsWith(PREFIJO_PARALELA)) {
            pool = new ForkJoinPool(Integer.parseInt(variante.substring(PREFIJO_PARALELA.length())));
            solver = new PDParalela(pool, umbral);
        } else {
            throw new IllegalArgumentException("Variante desconocida: " + variante);
        }
    }

    @TearDown(Level.Trial)
    public void cerrar() {
        if (pool != null) {
            pool.close();
            pool = null;
        }
    }

    @Benchmark
    public void resolver(Blackhole bh) {
        if (esLegado) {
            bh.consume(legado.resolver("DINAMICA", pesos, valores, datos.capacidad(), false, false));
        } else {
            bh.consume(solver.resolver(datos));
        }
    }
}
