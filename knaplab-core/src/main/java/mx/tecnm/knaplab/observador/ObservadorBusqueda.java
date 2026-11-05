package mx.tecnm.knaplab.observador;

/** Recibe los eventos de una búsqueda de ramificación y poda (patrón Observer). */
@FunctionalInterface
public interface ObservadorBusqueda {

    void notificar(EventoBusqueda evento);
}
