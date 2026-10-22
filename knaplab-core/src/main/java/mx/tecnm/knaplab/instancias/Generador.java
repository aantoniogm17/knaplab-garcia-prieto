package mx.tecnm.knaplab.instancias;

import java.util.SplittableRandom;

import mx.tecnm.knaplab.Instancia;

/**
 * Generador reproducible de instancias según las clases de Pisinger (2005).
 *
 * <p>Cada llamada crea un único {@link SplittableRandom} con la semilla, de modo que la misma
 * semilla produce siempre la misma instancia. Para cada artículo, en orden de {@code j = 0} a
 * {@code n - 1}, se sortea primero el peso y después el valor. La capacidad es la mitad de la
 * suma de los pesos, redondeada hacia abajo.
 */
public final class Generador {

    private Generador() {
    }

    public static Instancia generar(int n, int R, ClaseInstancia clase, long semilla) {
        validar(n, R, clase);
        SplittableRandom aleatorio = new SplittableRandom(semilla);
        int[] pesos = new int[n];
        int[] valores = new int[n];
        long sumaPesos = 0;
        for (int j = 0; j < n; j++) {
            pesos[j] = aleatorio.nextInt(1, R + 1);
            valores[j] = valor(clase, pesos[j], R, aleatorio);
            sumaPesos += pesos[j];
        }
        Instancia.Builder builder = Instancia.builder().capacidad(capacidad(sumaPesos));
        for (int j = 0; j < n; j++) {
            builder.agregar(pesos[j], valores[j]);
        }
        return builder.build();
    }

    /** Valor del artículo según la clase; {@code R / 10} es división entera. */
    private static int valor(ClaseInstancia clase, int peso, int R, SplittableRandom aleatorio) {
        int decimo = R / 10;
        return switch (clase) {
            case NC -> aleatorio.nextInt(1, R + 1);
            case DC -> aleatorio.nextInt(Math.max(1, peso - decimo), peso + decimo + 1);
            case FC -> peso + decimo;
            case SS -> peso;
        };
    }

    private static int capacidad(long sumaPesos) {
        long capacidad = sumaPesos / 2;
        if (capacidad > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("La capacidad no cabe en un int: " + capacidad);
        }
        return (int) capacidad;
    }

    private static void validar(int n, int R, ClaseInstancia clase) {
        if (n < 1) {
            throw new IllegalArgumentException("n debe ser al menos 1: " + n);
        }
        if (R < 1 || R > Integer.MAX_VALUE / 2) {
            throw new IllegalArgumentException("R fuera de rango: " + R);
        }
        if (clase == null) {
            throw new IllegalArgumentException("La clase de instancia no puede ser null");
        }
    }
}
