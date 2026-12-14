package mx.tecnm.knaplab.bench;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;

import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.paralelo.IncumbenteCompartido;
import mx.tecnm.knaplab.paralelo.IncumbenteSincronizado;

/**
 * P1: rendimiento de las dos correcciones de la incumbente con 8 hilos que proponen a la vez sobre
 * el mismo objeto. Cada operación propone un valor aleatorio entre 0 y 1 000 000.
 *
 * <p>Uso: {@code java -jar knaplab-bench/target/benchmarks.jar IncumbenteBench -rf csv -rff
 * resultados/incumbente-bench.csv}.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3)
@Measurement(iterations = 5)
@Fork(2)
@Threads(8)
public class IncumbenteBench {

    private static final Solucion VACIA = new Solucion(List.of(), 0, 0);

    private IncumbenteCompartido sinCandados;
    private IncumbenteSincronizado conCandado;

    @Setup(Level.Iteration)
    public void preparar() {
        sinCandados = new IncumbenteCompartido(VACIA);
        conCandado = new IncumbenteSincronizado(VACIA);
    }

    @Benchmark
    public boolean compartido() {
        return sinCandados.proponer(propuesta());
    }

    @Benchmark
    public boolean sincronizado() {
        return conCandado.proponer(propuesta());
    }

    private static Solucion propuesta() {
        int v = ThreadLocalRandom.current().nextInt(0, 1_000_001);
        return new Solucion(List.of(v), v, 0);
    }
}
