package mx.tecnm.knaplab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.observador.EventoBusqueda;
import mx.tecnm.knaplab.observador.MejorSolucionEncontrada;
import mx.tecnm.knaplab.observador.NodosExplorados;

/** Requisitos de la Parte C3 sobre las características del lenguaje. */
class CaracteristicasLenguajeTest {

    @Test
    void articuloInstanciaYSolucionSonRecords() {
        assertTrue(Articulo.class.isRecord());
        assertTrue(Instancia.class.isRecord());
        assertTrue(Solucion.class.isRecord());
    }

    @Test
    void laInstanciaEsRealmenteInmutable() {
        List<Articulo> original = new ArrayList<>(List.of(new Articulo(0, 1, 1)));
        Instancia instancia = new Instancia(5, original);

        original.clear();

        assertEquals(1, instancia.n());
        assertThrows(UnsupportedOperationException.class, () -> instancia.articulos().clear());
    }

    @Test
    void elBuilderEsUnaClaseAnidadaEstatica() {
        assertTrue(Modifier.isStatic(Instancia.Builder.class.getModifiers()));
        assertEquals(Instancia.class, Instancia.Builder.class.getEnclosingClass());
    }

    @Test
    void losEventosSonUnConjuntoCerrado() {
        assertTrue(EventoBusqueda.class.isSealed());
        Set<Class<?>> permitidos = Stream.of(EventoBusqueda.class.getPermittedSubclasses())
                .collect(Collectors.toSet());
        assertEquals(Set.of(MejorSolucionEncontrada.class, NodosExplorados.class), permitidos);
    }

    @Test
    void solverEstaAbiertoANuevasImplementaciones() {
        assertFalse(Solver.class.isSealed());
    }
}
