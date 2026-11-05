package mx.tecnm.knaplab.instancias;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import mx.tecnm.knaplab.instancias.ArchivoInstancias.Parametros;

/**
 * Conjunto fijo de instancias del artículo: n en {20, 50, 100, 200}, R en {100, 1000}, las cuatro
 * clases y semillas 1 a 10, para un total de 320 instancias.
 */
public final class ConjuntoInstancias {

    private ConjuntoInstancias() {
    }

    public static List<Parametros> delArticulo() {
        List<Parametros> conjunto = new ArrayList<>();
        for (ClaseInstancia clase : ClaseInstancia.values()) {
            for (int n : new int[] {20, 50, 100, 200}) {
                for (int R : new int[] {100, 1000}) {
                    for (long semilla = 1; semilla <= 10; semilla++) {
                        conjunto.add(new Parametros(clase, n, R, semilla));
                    }
                }
            }
        }
        return conjunto;
    }

    /** Genera el conjunto en {@code carpeta} y devuelve cuántos archivos escribió. */
    public static int generar(Path carpeta) {
        try {
            Files.createDirectories(carpeta);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear " + carpeta, e);
        }
        List<Parametros> conjunto = delArticulo();
        for (Parametros p : conjunto) {
            ArchivoInstancias.escribir(p.generar(), carpeta.resolve(p.nombreArchivo()));
        }
        return conjunto.size();
    }

    /**
     * Uso, desde la carpeta raíz del proyecto:
     * {@code java -cp knaplab-core/target/classes mx.tecnm.knaplab.instancias.ConjuntoInstancias instancias}.
     */
    public static void main(String[] args) {
        Path carpeta = Path.of(args.length > 0 ? args[0] : "instancias");
        int total = generar(carpeta);
        System.out.println("Se generaron " + total + " instancias en " + carpeta.toAbsolutePath());
    }
}
