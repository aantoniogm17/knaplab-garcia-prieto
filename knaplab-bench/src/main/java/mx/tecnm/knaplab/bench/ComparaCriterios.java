package mx.tecnm.knaplab.bench;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.RegistroSolvers;
import mx.tecnm.knaplab.instancias.ArchivoInstancias;
import mx.tecnm.knaplab.instancias.ArchivoInstancias.Parametros;
import mx.tecnm.knaplab.instancias.ConjuntoInstancias;

/**
 * Compara los tres criterios del voraz con el óptimo de la programación dinámica en las instancias
 * del conjunto fijo con n = 50, 100 y 200 y R = 1000 (120 instancias). Escribe
 * {@code resultados/criterios.csv}. Se ejecuta desde la raíz del repositorio:
 * {@code java -cp knaplab-bench/target/benchmarks.jar mx.tecnm.knaplab.bench.ComparaCriterios}.
 */
public final class ComparaCriterios {

    private static final List<String> CRITERIOS = List.of("voraz", "voraz-valor", "voraz-peso");

    private ComparaCriterios() {
    }

    public static void main(String[] args) throws IOException {
        Path salida = Path.of("resultados", "criterios.csv");
        Files.createDirectories(salida.getParent());
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        Solver exacto = registro.crear("pd");
        List<Parametros> instancias = ConjuntoInstancias.delArticulo().stream()
                .filter(p -> p.R() == 1000 && p.n() >= 50)
                .toList();
        try (PrintWriter csv = new PrintWriter(salida.toFile(), StandardCharsets.UTF_8)) {
            csv.print("instancia,criterio,valor,optimo,brecha_pct\n");
            for (Parametros p : instancias) {
                Instancia instancia = ArchivoInstancias.leer(Path.of("instancias", p.nombreArchivo()));
                long optimo = exacto.resolver(instancia).valor();
                for (String criterio : CRITERIOS) {
                    long valor = registro.crear(criterio).resolver(instancia).valor();
                    csv.print(fila(p.nombreArchivo(), criterio, valor, optimo));
                }
            }
        }
        System.out.println("Se escribió " + salida + " con " + instancias.size() + " instancias");
    }

    private static String fila(String instancia, String criterio, long valor, long optimo) {
        double brecha = (optimo - valor) * 100.0 / optimo;
        return String.format(Locale.ROOT, "%s,%s,%d,%d,%.4f%n", instancia.replace(".csv", ""), criterio, valor, optimo, brecha)
                .replace(System.lineSeparator(), "\n");
    }
}
