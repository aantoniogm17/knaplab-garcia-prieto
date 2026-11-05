package mx.tecnm.knaplab.bench;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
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

import mx.tecnm.knaplab.Articulo;
import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.CriteriosVoraz;
import mx.tecnm.knaplab.algoritmos.Voraz;
import mx.tecnm.knaplab.instancias.ArchivoInstancias;

/**
 * E1b: mide el voraz por razón después de que el punto de llamada del ordenamiento ya vio varios
 * comparadores. Como JMH usa una JVM nueva para cada valor de {@code tipos}, el perfil de un caso no
 * contamina al otro.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 1)
@Fork(3)
public class Experimento1B {

    private static final int ORDENAMIENTOS_POR_CRITERIO = 20_000;

    private static final Comparator<Articulo> POR_ID = Comparator.comparingInt(Articulo::id);

    private static final List<Comparator<Articulo>> CRITERIOS = List.of(
            CriteriosVoraz.POR_RAZON, CriteriosVoraz.POR_VALOR, CriteriosVoraz.POR_PESO, POR_ID);

    @Param({"1", "2", "4"})
    int tipos;

    @Param({
        "NC_n200_r1000_s1.csv", "NC_n200_r1000_s2.csv", "NC_n200_r1000_s3.csv", "NC_n200_r1000_s4.csv", "NC_n200_r1000_s5.csv"
    })
    String instancia;

    private Solver solver;
    private Instancia datos;

    @Setup(Level.Trial)
    public void preparar(Blackhole bh) {
        datos = ArchivoInstancias.leer(Path.of("instancias", instancia));
        solver = new Voraz();
        Articulo[] articulos = datos.articulos().toArray(new Articulo[0]);
        // Arrays.sort con comparador es el mismo camino que usa Voraz, así que comparte su perfil de tipos.
        for (Comparator<Articulo> criterio : CRITERIOS.subList(0, tipos)) {
            for (int i = 0; i < ORDENAMIENTOS_POR_CRITERIO; i++) {
                Articulo[] copia = articulos.clone();
                Arrays.sort(copia, criterio);
                bh.consume(copia);
            }
        }
    }

    @Benchmark
    public void resolver(Blackhole bh) {
        bh.consume(solver.resolver(datos));
    }
}
