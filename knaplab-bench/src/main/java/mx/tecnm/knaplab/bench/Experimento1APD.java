package mx.tecnm.knaplab.bench;

import java.nio.file.Path;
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
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;
import mx.tecnm.knaplab.instancias.ArchivoInstancias;
import mx.tecnm.knaplab.legacy.Optimizador;

/** E1a con programación dinámica: legado frente a KnapLab directo y con 1, 2 y 3 capas. */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 1)
@Fork(3)
public class Experimento1APD {

    @Param({"legado", "directo", "t1", "t2", "t3"})
    String variante;

    @Param({
        "NC_n50_r1000_s1.csv", "NC_n50_r1000_s2.csv", "NC_n50_r1000_s3.csv", "NC_n50_r1000_s4.csv", "NC_n50_r1000_s5.csv",
        "FC_n50_r1000_s1.csv", "FC_n50_r1000_s2.csv", "FC_n50_r1000_s3.csv", "FC_n50_r1000_s4.csv", "FC_n50_r1000_s5.csv",
        "NC_n200_r1000_s1.csv", "NC_n200_r1000_s2.csv", "NC_n200_r1000_s3.csv", "NC_n200_r1000_s4.csv", "NC_n200_r1000_s5.csv",
        "FC_n200_r1000_s1.csv", "FC_n200_r1000_s2.csv", "FC_n200_r1000_s3.csv", "FC_n200_r1000_s4.csv", "FC_n200_r1000_s5.csv"
    })
    String instancia;

    private boolean esLegado;
    private Optimizador legado;
    private int[] pesos;
    private int[] valores;
    private int capacidad;
    private Solver solver;
    private Instancia datos;

    @Setup(Level.Trial)
    public void preparar() {
        datos = ArchivoInstancias.leer(Path.of("instancias", instancia));
        esLegado = variante.equals("legado");
        if (esLegado) {
            legado = new Optimizador();
            pesos = datos.pesos();
            valores = datos.valores();
            capacidad = datos.capacidad();
        } else {
            solver = DecoradorTransparente.paraVariante(new ProgramacionDinamica(), variante);
        }
    }

    @Benchmark
    public void resolver(Blackhole bh) {
        if (esLegado) {
            bh.consume(legado.resolver("DINAMICA", pesos, valores, capacidad, false, false));
        } else {
            bh.consume(solver.resolver(datos));
        }
    }
}
