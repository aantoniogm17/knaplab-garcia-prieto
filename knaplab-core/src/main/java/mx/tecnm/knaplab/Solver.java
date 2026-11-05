package mx.tecnm.knaplab;

import java.util.List;

import mx.tecnm.knaplab.decoradores.DecoradorTiempo;

/**
 * Todo algoritmo de KnapLab implementa esta interfaz.
 *
 * <p>Un {@code Solver} no guarda estado entre llamadas: llamar dos veces a {@link #resolver}
 * con la misma instancia da el mismo resultado.
 */
public interface Solver {

    /** Resuelve la instancia; nunca devuelve {@code null}. */
    Solucion resolver(Instancia instancia);

    /** Nombre del algoritmo: "voraz", "pd", "rp", "fb", "externo" o el de una variante o plugin. */
    String nombre();

    /**
     * Llama a {@link #resolver} y verifica que el peso no exceda la capacidad y que valor y peso
     * coincidan con los artículos seleccionados.
     *
     * @throws KnapLabException si alguna verificación falla
     */
    default Solucion resolverValidado(Instancia instancia) {
        Solucion solucion = resolver(instancia);
        long valor = 0;
        long peso = 0;
        List<Articulo> articulos = instancia.articulos();
        for (int id : solucion.seleccionados()) {
            if (id < 0 || id >= articulos.size()) {
                throw new KnapLabException(nombre() + ": id fuera de rango: " + id);
            }
            valor += articulos.get(id).valor();
            peso += articulos.get(id).peso();
        }
        if (peso > instancia.capacidad() || peso != solucion.peso() || valor != solucion.valor()) {
            throw new KnapLabException(nombre() + ": solución inválida: " + solucion
                    + "; suma de valor " + valor + ", suma de peso " + peso + ", capacidad " + instancia.capacidad());
        }
        return solucion;
    }

    /** Devuelve {@code s} envuelto en el decorador de tiempo. */
    static Solver cronometrado(Solver s) {
        return new DecoradorTiempo(s);
    }
}
