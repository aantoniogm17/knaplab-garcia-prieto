package mx.tecnm.knaplab;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

/**
 * Observador que escribe cada {@link NuevaIncumbente} en un archivo CSV e ignora los eventos
 * {@link Progreso}. Encabezado {@code nanos,valor,seleccionados}; cada línea tiene
 * {@code System.nanoTime()}, el valor y los {@code id} separados por {@code ;} entre comillas
 * dobles, por ejemplo {@code 81234567,215,"0;3;7"}.
 *
 * <p>Es una clase con nombre porque tiene estado (el archivo abierto), más de un método y se puede
 * reutilizar desde cualquier programa.
 */
public class ExportadorIncumbentesCsv implements ObservadorBusqueda, AutoCloseable {

    private final BufferedWriter salida;

    public ExportadorIncumbentesCsv(Path archivo) {
        try {
            salida = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8);
            salida.write("nanos,valor,seleccionados\n");
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo abrir " + archivo, e);
        }
    }

    /** Puede llamarse desde varios hilos si el mismo solver se usa en paralelo. */
    @Override
    public synchronized void notificar(EventoBusqueda evento) {
        switch (evento) {
            case NuevaIncumbente incumbente -> escribir(incumbente);
            case Progreso progreso -> { }
        }
    }

    /** Se declara synchronized para que dos hilos nunca mezclen sus líneas. */
    private synchronized void escribir(NuevaIncumbente incumbente) {
        String ids = incumbente.seleccionados().stream().map(String::valueOf).collect(Collectors.joining(";"));
        try {
            salida.write(System.nanoTime() + "," + incumbente.valor() + ",\"" + ids + "\"\n");
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir la incumbente", e);
        }
    }

    @Override
    public synchronized void close() {
        try {
            salida.close();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cerrar el archivo", e);
        }
    }
}
