package mx.tecnm.knaplab.bench;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;

/**
 * Paso 2 del Experimento 2: resuelve una vez cada una de las 20 instancias de la ramificación y poda
 * con "rp" secuencial y límite de 30 segundos. Escribe las que terminan en
 * {@code resultados/exp2-instancias-ryp.txt} y las que no en {@code resultados/exp2-excluidas.txt}.
 *
 * <p>Uso, desde la raíz del repositorio: {@code java -Xmx4g -cp knaplab-bench/target/benchmarks.jar
 * mx.tecnm.knaplab.bench.FiltroRyP}.
 */
public final class FiltroRyP {

    static final long LIMITE_MS = 30_000;

    static final List<String> INSTANCIAS = List.of(
            "DC_n50_r1000_s1", "DC_n50_r1000_s2", "DC_n50_r1000_s3", "DC_n50_r1000_s4", "DC_n50_r1000_s5",
            "FC_n50_r1000_s1", "FC_n50_r1000_s2", "FC_n50_r1000_s3", "FC_n50_r1000_s4", "FC_n50_r1000_s5",
            "DC_n100_r1000_s1", "DC_n100_r1000_s2", "DC_n100_r1000_s3", "DC_n100_r1000_s4", "DC_n100_r1000_s5",
            "FC_n100_r1000_s1", "FC_n100_r1000_s2", "FC_n100_r1000_s3", "FC_n100_r1000_s4", "FC_n100_r1000_s5");

    private FiltroRyP() {
    }

    public static void main(String[] args) {
        List<String> terminan = new ArrayList<>();
        List<String> excluidas = new ArrayList<>();
        RamificacionPoda rp = new RamificacionPoda();
        try (EjecucionLimitada ejecucion = new EjecucionLimitada(LIMITE_MS)) {
            for (String nombre : INSTANCIAS) {
                Instancia instancia = Instancias2.leer(nombre);
                EjecucionLimitada.Medicion medicion = ejecucion.medir(c -> rp.resolverConConteo(instancia, c));
                if (medicion.agotoLimite()) {
                    excluidas.add(nombre);
                    System.out.printf(Locale.ROOT, "%-18s excluida: no terminó en %d s%n", nombre, LIMITE_MS / 1000);
                } else {
                    terminan.add(nombre);
                    System.out.printf(Locale.ROOT, "%-18s %10.1f ms %12d nodos%n", nombre,
                            medicion.milisegundos(), medicion.resultado().nodos());
                }
            }
        }
        Instancias2.escribirLista(Path.of("resultados", "exp2-instancias-ryp.txt"), terminan);
        Instancias2.escribirLista(Path.of("resultados", "exp2-excluidas.txt"), excluidas);
        System.out.println(terminan.size() + " instancias terminan y " + excluidas.size() + " quedan excluidas.");
    }
}
