package mx.tecnm.knaplab.paralelo;

import mx.tecnm.knaplab.KnapLabException;

/**
 * Se lanza cuando un cálculo se detiene por cancelación.
 *
 * <p>Tiene constructores públicos sin argumentos y con la causa para que Fork/Join pueda volver a
 * crearla, con el mismo tipo, en el hilo que espera el resultado.
 */
public class CanceladoException extends KnapLabException {

    public CanceladoException() {
        super("El cálculo se canceló");
    }

    public CanceladoException(String mensaje) {
        super(mensaje);
    }

    public CanceladoException(Throwable causa) {
        super("El cálculo se canceló", causa);
    }
}
