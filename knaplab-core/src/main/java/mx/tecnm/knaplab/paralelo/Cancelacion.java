package mx.tecnm.knaplab.paralelo;

/**
 * Señal de cancelación compartida entre quien cancela y quien calcula. La cancelación es
 * cooperativa: el cálculo consulta {@link #solicitada()} en puntos seguros y, si es verdadera, lanza
 * {@link CanceladoException}.
 *
 * <p>El campo es {@code volatile}: la escritura de {@link #cancelar()} ocurre antes
 * (<i>happens-before</i>) de toda lectura posterior en otro hilo, así que el hilo que calcula ve la
 * señal sin candados. Basta {@code volatile} porque la señal solo pasa de falso a verdadero y nadie
 * la comprueba para luego modificarla.
 */
public final class Cancelacion {

    private volatile boolean solicitada;

    public void cancelar() {
        solicitada = true;
    }

    public boolean solicitada() {
        return solicitada;
    }
}
