package mx.tecnm.knaplab.instancias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.instancias.ArchivoInstancias.Parametros;

class ArchivoInstanciasTest {

    @TempDir
    Path carpeta;

    @Test
    void elNombreSigueElFormatoDelDocumento() {
        assertEquals("FC_n100_r1000_s7.csv", new Parametros(ClaseInstancia.FC, 100, 1000, 7).nombreArchivo());
    }

    @Test
    void losParametrosSeRecuperanDelNombre() {
        assertEquals(new Parametros(ClaseInstancia.FC, 100, 1000, 7),
                ArchivoInstancias.parametrosDe(Path.of("instancias", "FC_n100_r1000_s7.csv")));
    }

    @Test
    void unNombreInvalidoSeRechaza() {
        assertThrows(IllegalArgumentException.class,
                () -> ArchivoInstancias.parametrosDe(Path.of("XX_n1_r1_s1.csv")));
    }

    @Test
    void escribeLaPrimeraLineaNCYLuegoPesoValorSinEspacios() throws IOException {
        Instancia instancia = Instancia.builder().capacidad(15).agregar(10, 60).agregar(20, 100).build();
        Path archivo = carpeta.resolve("prueba.csv");
        ArchivoInstancias.escribir(instancia, archivo);
        assertEquals(List.of("2,15", "10,60", "20,100"), Files.readAllLines(archivo));
    }

    @Test
    void escribirYLeerDevuelveLaMismaInstancia() {
        Instancia original = Generador.generar(100, 1000, ClaseInstancia.DC, 5);
        Path archivo = carpeta.resolve("DC_n100_r1000_s5.csv");
        ArchivoInstancias.escribir(original, archivo);
        assertEquals(original, ArchivoInstancias.leer(archivo));
    }

    @Test
    void leeArchivosConFinDeLineaWindows() throws IOException {
        Path archivo = carpeta.resolve("crlf.csv");
        Files.writeString(archivo, "2,15\r\n10,60\r\n20,100\r\n");
        assertEquals(Instancia.builder().capacidad(15).agregar(10, 60).agregar(20, 100).build(),
                ArchivoInstancias.leer(archivo));
    }

    @Test
    void rechazaUnArchivoConMenosArticulosQueN() throws IOException {
        Path archivo = carpeta.resolve("corto.csv");
        Files.writeString(archivo, "3,15\n10,60\n");
        assertThrows(IllegalArgumentException.class, () -> ArchivoInstancias.leer(archivo));
    }

    @Test
    void rechazaUnaLineaConCamposDeMas() throws IOException {
        Path archivo = carpeta.resolve("campos.csv");
        Files.writeString(archivo, "1,15\n10,60,7\n");
        assertThrows(IllegalArgumentException.class, () -> ArchivoInstancias.leer(archivo));
    }

    @Test
    void elConjuntoDelArticuloTiene320ParametrosDistintos() {
        List<Parametros> conjunto = ArchivoInstancias.conjuntoDelArticulo();
        assertEquals(320, conjunto.size());
        assertEquals(320, new HashSet<>(conjunto).size());
    }

    @Test
    void generarElConjuntoEscribe320Archivos() throws IOException {
        assertEquals(320, ArchivoInstancias.generarConjuntoDelArticulo(carpeta));
        try (var archivos = Files.list(carpeta)) {
            assertEquals(320, archivos.count());
        }
    }
}
