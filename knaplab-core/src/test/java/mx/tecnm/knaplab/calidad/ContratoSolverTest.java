package mx.tecnm.knaplab.calidad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.Articulo;
import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

/**
 * Contrato de {@link Solver}: las reglas que debe cumplir toda implementación para poder sustituir
 * a cualquier otra (principio de sustitución de Liskov). Cada implementación hereda esta clase y
 * solo indica cómo crearse.
 */
public abstract class ContratoSolverTest {

    public abstract Solver crear();

    @Test
    public void cumpleElContratoEnLasMilInstancias() {
        Solver solver = crear();
        for (int i = 0; i < InstanciasPrueba.TODAS.size(); i++) {
            Instancia instancia = InstanciasPrueba.TODAS.get(i);
            String caso = solver.nombre() + ", semilla " + (i + 1);

            Solucion solucion = solver.resolver(instancia);

            assertNotNull(solucion, caso);
            assertLosIdSonAscendentesUnicosYEnRango(solucion, instancia, caso);
            assertValorYPesoSonLasSumas(solucion, instancia, caso);
            assertTrue(solucion.peso() <= instancia.capacidad(), caso + ": excede la capacidad");
            assertEquals(solucion, solver.resolver(instancia), caso + ": dos llamadas difieren");
        }
    }

    @Test
    public void suNombreEsUnoDeLosDeLaApi() {
        assertTrue(Set.of("voraz", "pd", "rp", "fb", "externo",
                "voraz-valor", "voraz-peso", "voraz-mejorado",
                "pd-par", "rp-par", "portafolio").contains(crear().nombre()));
    }

    private static void assertLosIdSonAscendentesUnicosYEnRango(Solucion solucion, Instancia instancia, String caso) {
        int anterior = -1;
        for (int id : solucion.seleccionados()) {
            assertTrue(id > anterior, caso + ": id repetido o fuera de orden: " + id);
            assertTrue(id < instancia.n(), caso + ": id fuera de rango: " + id);
            anterior = id;
        }
    }

    private static void assertValorYPesoSonLasSumas(Solucion solucion, Instancia instancia, String caso) {
        List<Articulo> articulos = instancia.articulos();
        long valor = 0;
        long peso = 0;
        for (int id : solucion.seleccionados()) {
            valor += articulos.get(id).valor();
            peso += articulos.get(id).peso();
        }
        assertEquals(valor, solucion.valor(), caso + ": el valor no es la suma");
        assertEquals(peso, solucion.peso(), caso + ": el peso no es la suma");
    }
}
