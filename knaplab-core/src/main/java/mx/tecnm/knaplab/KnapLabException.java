package mx.tecnm.knaplab;

/** Única excepción propia de KnapLab; no es verificada. */
public class KnapLabException extends RuntimeException {

    public KnapLabException(String mensaje) {
        super(mensaje);
    }

    public KnapLabException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
