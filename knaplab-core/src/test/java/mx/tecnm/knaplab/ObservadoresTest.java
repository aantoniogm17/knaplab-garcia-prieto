package mx.tecnm.knaplab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import mx.tecnm.knaplab.algoritmos.RamificacionPoda;
import mx.tecnm.knaplab.instancias.ArchivoInstancias;

/**
 * Un observador en tres formas: clase con nombre, clase anónima y lambda. Se usa la instancia
 * FC_n50_r1000_s5 del conjunto fijo, que produce 14 eventos {@link Progreso} y 36 incumbentes.
 */
class ObservadoresTest {

    private static final Path INSTANCIA = Path.of("..", "instancias", "FC_n50_r1000_s5.csv");

    @TempDir
    Path carpeta;

    @Test
    void lasTresFormasObservanLaMismaBusqueda() throws IOException {
        Path archivo = carpeta.resolve("incumbentes.csv");
        Instancia instancia = ArchivoInstancias.leer(INSTANCIA);
        RamificacionPoda rp = new RamificacionPoda();

        // Clase anónima: con var, el compilador conserva el tipo anónimo y su campo se puede leer.
        var medidor = new ObservadorBusqueda() {
            private long nanosAnterior = System.nanoTime();
            private long nodosAnterior = 0;
            double maxNodosPorSegundo = 0;

            @Override
            public void notificar(EventoBusqueda evento) {
                if (evento instanceof Progreso progreso) {
                    long ahora = System.nanoTime();
                    double nodosPorSegundo = (progreso.nodos() - nodosAnterior) * 1e9 / (ahora - nanosAnterior);
                    maxNodosPorSegundo = Math.max(maxNodosPorSegundo, nodosPorSegundo);
                    nanosAnterior = ahora;
                    nodosAnterior = progreso.nodos();
                }
            }
        };

        // Lambda: una sola función, sin estado propio.
        ObservadorBusqueda consola = evento -> {
            if (evento instanceof Progreso progreso) {
                System.out.println("[rp] nodos explorados: " + progreso.nodos());
            }
        };

        Solucion solucion;
        ByteArrayOutputStream capturada = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(capturada, true));
        try (ExportadorIncumbentesCsv exportador = new ExportadorIncumbentesCsv(archivo)) {
            rp.suscribir(exportador);
            rp.suscribir(medidor);
            rp.suscribir(consola);
            solucion = rp.resolver(instancia);
        } finally {
            System.setOut(original);
        }

        List<String> lineas = Files.readAllLines(archivo);
        assertEquals("nanos,valor,seleccionados", lineas.get(0));
        assertLosValoresSonEstrictamenteCrecientes(lineas.subList(1, lineas.size()));
        assertLaUltimaLineaEsLaSolucion(lineas.get(lineas.size() - 1), solucion);
        assertTrue(medidor.maxNodosPorSegundo > 0);

        List<String> impresas = capturada.toString().lines().toList();
        assertTrue(impresas.size() >= 3, "se esperaban al menos 3 eventos Progreso: " + impresas.size());
        assertEquals("[rp] nodos explorados: 10000", impresas.get(0));
    }

    private static void assertLosValoresSonEstrictamenteCrecientes(List<String> filas) {
        assertTrue(!filas.isEmpty());
        long anterior = Long.MIN_VALUE;
        for (String fila : filas) {
            assertTrue(fila.matches("\\d+,\\d+,\"\\d+(;\\d+)*\""), "formato inválido: " + fila);
            long valor = Long.parseLong(fila.split(",")[1]);
            assertTrue(valor > anterior, "no crece: " + fila);
            anterior = valor;
        }
    }

    private static void assertLaUltimaLineaEsLaSolucion(String fila, Solucion solucion) {
        String[] campos = fila.split(",");
        String ids = solucion.seleccionados().stream().map(String::valueOf).collect(Collectors.joining(";"));
        assertEquals(solucion.valor(), Long.parseLong(campos[1]));
        assertEquals("\"" + ids + "\"", campos[2]);
    }

    @Test
    void elExportadorIgnoraLosEventosDeProgreso() throws IOException {
        Path archivo = carpeta.resolve("progreso.csv");
        try (ExportadorIncumbentesCsv exportador = new ExportadorIncumbentesCsv(archivo)) {
            exportador.notificar(new Progreso(10_000));
        }
        assertEquals(List.of("nanos,valor,seleccionados"), Files.readAllLines(archivo));
    }

    @Test
    void elExportadorRechazaUnaRutaQueNoSePuedeAbrir() {
        Path invalida = carpeta.resolve("no-existe").resolve("incumbentes.csv");
        assertThrows(UncheckedIOException.class, () -> new ExportadorIncumbentesCsv(invalida));
    }

    @Test
    void escribirDespuesDeCerrarFalla() {
        ExportadorIncumbentesCsv exportador = new ExportadorIncumbentesCsv(carpeta.resolve("cerrado.csv"));
        exportador.close();
        assertThrows(UncheckedIOException.class, () -> exportador.notificar(new NuevaIncumbente(1, List.of(0))));
    }
}
