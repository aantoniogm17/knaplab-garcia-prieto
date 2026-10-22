package mx.tecnm.knaplab.instancias;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import mx.tecnm.knaplab.Articulo;
import mx.tecnm.knaplab.Instancia;

/**
 * Lectura y escritura de instancias en CSV.
 *
 * <p>Formato: la primera línea es {@code n,C} y cada línea siguiente es {@code peso,valor}, sin
 * encabezados ni espacios. El archivo se llama {@code CLASE_nN_rR_sSEMILLA.csv}, por ejemplo
 * {@code FC_n100_r1000_s7.csv}.
 */
public final class ArchivoInstancias {

    private static final Pattern NOMBRE =
            Pattern.compile("(NC|DC|FC|SS)_n(\\d+)_r(\\d+)_s(-?\\d+)\\.csv");

    private ArchivoInstancias() {
    }

    /** Parámetros con los que se generó una instancia, recuperables desde el nombre del archivo. */
    public record Parametros(ClaseInstancia clase, int n, int R, long semilla) {

        public String nombreArchivo() {
            return clase + "_n" + n + "_r" + R + "_s" + semilla + ".csv";
        }

        public Instancia generar() {
            return Generador.generar(n, R, clase, semilla);
        }
    }

    public static Parametros parametrosDe(Path archivo) {
        Matcher m = NOMBRE.matcher(archivo.getFileName().toString());
        if (!m.matches()) {
            throw new IllegalArgumentException("Nombre de archivo de instancia inválido: " + archivo);
        }
        return new Parametros(ClaseInstancia.valueOf(m.group(1)), Integer.parseInt(m.group(2)),
                Integer.parseInt(m.group(3)), Long.parseLong(m.group(4)));
    }

    /** Texto del archivo, con saltos de línea {@code \n}. */
    public static String aTexto(Instancia instancia) {
        StringBuilder texto = new StringBuilder();
        texto.append(instancia.n()).append(',').append(instancia.capacidad()).append('\n');
        for (Articulo articulo : instancia.articulos()) {
            texto.append(articulo.peso()).append(',').append(articulo.valor()).append('\n');
        }
        return texto.toString();
    }

    public static void escribir(Instancia instancia, Path archivo) {
        try {
            Files.writeString(archivo, aTexto(instancia), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir " + archivo, e);
        }
    }

    public static Instancia leer(Path archivo) {
        List<String> lineas;
        try {
            lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + archivo, e);
        }
        return deLineas(lineas, archivo.toString());
    }

    private static Instancia deLineas(List<String> lineas, String origen) {
        if (lineas.isEmpty()) {
            throw new IllegalArgumentException("Archivo vacío: " + origen);
        }
        int[] encabezado = par(lineas.get(0), origen);
        int n = encabezado[0];
        if (lineas.size() != n + 1) {
            throw new IllegalArgumentException(
                    origen + ": se esperaban " + n + " artículos y hay " + (lineas.size() - 1));
        }
        Instancia.Builder builder = Instancia.builder().capacidad(encabezado[1]);
        for (String linea : lineas.subList(1, lineas.size())) {
            int[] articulo = par(linea, origen);
            builder.agregar(articulo[0], articulo[1]);
        }
        return builder.build();
    }

    private static int[] par(String linea, String origen) {
        String[] campos = linea.split(",", -1);
        if (campos.length != 2) {
            throw new IllegalArgumentException(origen + ": línea inválida \"" + linea + "\"");
        }
        return new int[] {Integer.parseInt(campos[0]), Integer.parseInt(campos[1])};
    }

    /** Conjunto fijo del artículo: n en {20, 50, 100, 200}, R en {100, 1000}, 4 clases, semillas 1 a 10. */
    public static List<Parametros> conjuntoDelArticulo() {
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

    /** Genera el conjunto fijo del artículo en {@code carpeta}; devuelve cuántos archivos escribió. */
    public static int generarConjuntoDelArticulo(Path carpeta) {
        try {
            Files.createDirectories(carpeta);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear " + carpeta, e);
        }
        List<Parametros> conjunto = conjuntoDelArticulo();
        for (Parametros p : conjunto) {
            escribir(p.generar(), carpeta.resolve(p.nombreArchivo()));
        }
        return conjunto.size();
    }

    /**
     * Genera el conjunto fijo del artículo. Uso, desde la carpeta raíz del proyecto:
     * {@code java -cp knaplab-core/target/classes mx.tecnm.knaplab.instancias.ArchivoInstancias instancias}.
     */
    public static void main(String[] args) {
        Path carpeta = Path.of(args.length > 0 ? args[0] : "instancias");
        int total = generarConjuntoDelArticulo(carpeta);
        System.out.println("Se generaron " + total + " instancias en " + carpeta.toAbsolutePath());
    }
}
