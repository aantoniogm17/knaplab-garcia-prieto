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
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;
import mx.tecnm.knaplab.instancias.ArchivoInstancias;

/** E1a con ramificación y poda: no tiene versión legada, así que su línea base es directo. */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 1)
@Fork(3)
public class Experimento1ARP {

    @Param({"directo", "t1", "t2", "t3"})
    String variante;

    @Param({
        "NC_n50_r1000_s1.csv", "NC_n50_r1000_s2.csv", "NC_n50_r1000_s3.csv", "NC_n50_r1000_s4.csv", "NC_n50_r1000_s5.csv",
        "DC_n50_r1000_s1.csv", "DC_n50_r1000_s2.csv", "DC_n50_r1000_s3.csv", "DC_n50_r1000_s4.csv", "DC_n50_r1000_s5.csv"
    })
    String instancia;

    private Solver solver;
    private Instancia datos;

    @Setup(Level.Trial)
    public void preparar() {
        datos = ArchivoInstancias.leer(Path.of("instancias", instancia));
        solver = DecoradorTransparente.paraVariante(new RamificacionPoda(), variante);
    }

    @Benchmark
    public void resolver(Blackhole bh) {
        bh.consume(solver.resolver(datos));
    }
}
