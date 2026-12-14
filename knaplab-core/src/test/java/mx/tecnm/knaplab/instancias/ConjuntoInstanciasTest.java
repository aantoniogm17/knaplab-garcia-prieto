package mx.tecnm.knaplab.instancias;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import mx.tecnm.knaplab.instancias.ArchivoInstancias.Parametros;

/**
 * Verifica las 320 instancias del conjunto fijo y las 10 de n = 500 del Experimento 2, guardadas en la
 * carpeta {@code instancias/} del repositorio: están
 * todas, con los nombres correctos, y leer cada archivo y volver a generarlo con sus parámetros
 * produce la misma instancia.
 */
class ConjuntoInstanciasTest {

    /** Las pruebas se ejecutan con el directorio de trabajo en knaplab-core. */
    private static final Path CARPETA = Path.of("..", "instancias");

    /** Las 320 del conjunto fijo y las 10 de n = 500 que agrega el Experimento 2. */
    @Test
    void estanLas320InstanciasYLasDelExperimento2ConLosNombresCorrectos() throws IOException {
        Set<String> esperados = Stream.concat(ConjuntoInstancias.delArticulo().stream(),
                        ConjuntoInstancias.adicionalesExperimento2().stream())
                .map(Parametros::nombreArchivo).collect(Collectors.toSet());
        assertEquals(330, esperados.size());
        assertEquals(esperados, nombresDeArchivosCsv());
    }

    @Test
    void leerCadaArchivoYRegenerarloDaLaMismaInstancia() throws IOException {
        for (Path archivo : archivosCsv()) {
            Parametros parametros = ArchivoInstancias.parametrosDe(archivo);
            assertEquals(parametros.generar(), ArchivoInstancias.leer(archivo), archivo.toString());
        }
    }

    @Test
    void elConjuntoTiene320ParametrosDistintos() {
        List<Parametros> conjunto = ConjuntoInstancias.delArticulo();
        assertEquals(320, conjunto.size());
        assertEquals(320, new HashSet<>(conjunto).size());
    }

    @Test
    void generarEscribe320Archivos(@TempDir Path carpeta) throws IOException {
        assertEquals(320, ConjuntoInstancias.generar(carpeta));
        try (Stream<Path> archivos = Files.list(carpeta)) {
            assertEquals(320, archivos.count());
        }
    }

    private static List<Path> archivosCsv() throws IOException {
        try (Stream<Path> archivos = Files.list(CARPETA)) {
            return archivos.filter(p -> p.toString().endsWith(".csv")).sorted().toList();
        }
    }

    private static Set<String> nombresDeArchivosCsv() throws IOException {
        return archivosCsv().stream().map(p -> p.getFileName().toString()).collect(Collectors.toSet());
    }
}
