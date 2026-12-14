package mx.tecnm.knaplab.bench;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.instancias.ArchivoInstancias;

/**
 * Utilidades de los programas del Experimento 2: una instancia se nombra con su archivo sin la
 * extensión {@code .csv} y se lee de la carpeta {@code instancias/}.
 */
final class Instancias2 {

    private Instancias2() {
    }

    static Instancia leer(String nombre) {
        return ArchivoInstancias.leer(Path.of("instancias", nombre + ".csv"));
    }

    /** Nombres de un archivo de lista, uno por línea; ignora las líneas vacías. */
    static List<String> lista(Path archivo) {
        try {
            return Files.readAllLines(archivo, StandardCharsets.UTF_8).stream()
                    .map(String::strip).filter(linea -> !linea.isEmpty()).toList();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + archivo, e);
        }
    }

    static void escribirLista(Path archivo, List<String> nombres) {
        try {
            Files.createDirectories(archivo.toAbsolutePath().getParent());
            StringBuilder texto = new StringBuilder();
            nombres.forEach(nombre -> texto.append(nombre).append('\n'));
            Files.writeString(archivo, texto, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir " + archivo, e);
        }
    }
}
