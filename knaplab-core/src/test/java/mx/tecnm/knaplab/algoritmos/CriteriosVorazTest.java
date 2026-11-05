package mx.tecnm.knaplab.algoritmos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.Articulo;
import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

class CriteriosVorazTest {

    private static List<Integer> ids(Articulo[] articulos) {
        return List.of(articulos).stream().map(Articulo::id).toList();
    }

    private static List<Integer> ordenar(java.util.Comparator<Articulo> criterio, Articulo... articulos) {
        java.util.Arrays.sort(articulos, criterio);
        return ids(articulos);
    }

    @Test
    void porRazonOrdenaDeMayorAMenorYDesempataPorId() {
        // Razones 2, 3 y 2 en la entrada; los id 0 y 2 empatan.
        assertEquals(List.of(1, 0, 2), ordenar(CriteriosVoraz.POR_RAZON,
                new Articulo(0, 2, 4), new Articulo(1, 1, 3), new Articulo(2, 4, 8)));
    }

    @Test
    void porRazonDistingueRazonesQueEnDoubleSonIguales() {
        // Ambas razones difieren en cerca de 2e-19, menos que la precisión de double.
        int mayor = Integer.MAX_VALUE;
        Articulo razonMenor = new Articulo(0, mayor - 1, mayor - 2);
        Articulo razonMayor = new Articulo(1, mayor, mayor - 1);
        assertEquals((double) razonMenor.valor() / razonMenor.peso(), (double) razonMayor.valor() / razonMayor.peso());

        assertTrue(CriteriosVoraz.POR_RAZON.compare(razonMayor, razonMenor) < 0);
    }

    @Test
    void porValorOrdenaDeMayorAMenorYDesempataPorId() {
        assertEquals(List.of(1, 0, 2), ordenar(CriteriosVoraz.POR_VALOR,
                new Articulo(0, 1, 5), new Articulo(1, 1, 9), new Articulo(2, 1, 5)));
    }

    @Test
    void porPesoOrdenaDeMenorAMayorYDesempataPorId() {
        assertEquals(List.of(1, 0, 2), ordenar(CriteriosVoraz.POR_PESO,
                new Articulo(0, 3, 1), new Articulo(1, 1, 1), new Articulo(2, 3, 1)));
    }

    @Test
    void cadaCriterioProduceSuSeleccion() {
        Instancia instancia = Instancia.builder().capacidad(50)
                .agregar(10, 60).agregar(20, 100).agregar(30, 120).build();
        assertEquals(List.of(0, 1), new Voraz().resolver(instancia).seleccionados());
        assertEquals(List.of(1, 2), new Voraz("voraz-valor", CriteriosVoraz.POR_VALOR).resolver(instancia).seleccionados());
        assertEquals(List.of(0, 1), new Voraz("voraz-peso", CriteriosVoraz.POR_PESO).resolver(instancia).seleccionados());
    }

    @Test
    void elConstructorSinParametrosEquivaleAPorRazon() {
        Instancia instancia = Generador.generar(100, 1000, ClaseInstancia.NC, 1);
        Voraz porOmision = new Voraz();
        assertEquals("voraz", porOmision.nombre());
        assertEquals(new Voraz("voraz", CriteriosVoraz.POR_RAZON).resolver(instancia), porOmision.resolver(instancia));
    }

    @Test
    void rechazaNombreOCriterioNulos() {
        assertThrows(NullPointerException.class, () -> new Voraz(null, CriteriosVoraz.POR_PESO));
        assertThrows(NullPointerException.class, () -> new Voraz("x", null));
    }

    @Test
    void elRegistroCreaLasVariantesConSuNombre() {
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        assertEquals("voraz-valor", registro.crear("voraz-valor").nombre());
        assertEquals("voraz-peso", registro.crear("voraz-peso").nombre());
    }
}
