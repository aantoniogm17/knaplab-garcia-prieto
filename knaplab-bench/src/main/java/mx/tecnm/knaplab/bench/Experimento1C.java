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
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;
import mx.tecnm.knaplab.instancias.ArchivoInstancias;

/**
 * E1c: costo de los observadores en la ramificación y poda. Son lambdas distintas que suman 1 a un
 * campo diferente de este objeto, para que el JIT no las elimine. La variante {@code 3-cada-nodo}
 * publica {@code Progreso} en cada nodo y acota el peor caso.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 1)
@Fork(3)
public class Experimento1C {

    @Param({"0", "1", "3", "3-cada-nodo"})
    String observadores;

    @Param({
        "NC_n50_r1000_s1.csv", "NC_n50_r1000_s2.csv", "NC_n50_r1000_s3.csv", "NC_n50_r1000_s4.csv", "NC_n50_r1000_s5.csv",
        "DC_n50_r1000_s1.csv", "DC_n50_r1000_s2.csv", "DC_n50_r1000_s3.csv", "DC_n50_r1000_s4.csv", "DC_n50_r1000_s5.csv"
    })
    String instancia;

    private RamificacionPoda solver;
    private Instancia datos;
    private long eventos1;
    private long eventos2;
    private long eventos3;

    @Setup(Level.Trial)
    public void preparar() {
        datos = ArchivoInstancias.leer(Path.of("instancias", instancia));
        boolean cadaNodo = observadores.equals("3-cada-nodo");
        solver = cadaNodo ? new RamificacionPoda(1) : new RamificacionPoda();
        if (!observadores.equals("0")) {
            solver.suscribir(evento -> eventos1++);
        }
        if (cadaNodo || observadores.equals("3")) {
            solver.suscribir(evento -> eventos2++);
            solver.suscribir(evento -> eventos3++);
        }
    }

    @Benchmark
    public void resolver(Blackhole bh) {
        bh.consume(solver.resolver(datos));
        bh.consume(eventos1);
        bh.consume(eventos2);
        bh.consume(eventos3);
    }
}
