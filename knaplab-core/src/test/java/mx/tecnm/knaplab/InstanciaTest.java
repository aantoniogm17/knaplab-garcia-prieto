package mx.tecnm.knaplab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Pruebas de {@link Articulo}, {@link Instancia} y su Builder. */
class InstanciaTest {

    @Test
    void elBuilderAsignaLosIdEnOrdenDeInsercion() {
        Instancia instancia = Instancia.builder().capacidad(50)
                .agregar(10, 60).agregar(20, 100).agregar(30, 120).build();

        assertEquals(50, instancia.capacidad());
        assertEquals(List.of(new Articulo(0, 10, 60), new Articulo(1, 20, 100), new Articulo(2, 30, 120)),
                instancia.articulos());
        assertEquals(3, instancia.n());
    }

    @Test
    void laListaDeArticulosNoSePuedeModificar() {
        Instancia instancia = Instancia.builder().capacidad(5).agregar(1, 1).build();
        assertThrows(UnsupportedOperationException.class,
                () -> instancia.articulos().add(new Articulo(1, 1, 1)));
    }

    @Test
    void laInstanciaNoCambiaSiSeModificaLaListaOriginal() {
        List<Articulo> articulos = new ArrayList<>(List.of(new Articulo(0, 1, 1)));
        Instancia instancia = new Instancia(5, articulos);
        articulos.add(new Articulo(1, 2, 2));
        assertEquals(1, instancia.n());
    }

    @Test
    void elBuilderRechazaCapacidadNegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> Instancia.builder().capacidad(-1).agregar(1, 1).build());
    }

    @Test
    void elBuilderRechazaInstanciaSinArticulos() {
        assertThrows(IllegalArgumentException.class, () -> Instancia.builder().capacidad(10).build());
    }

    @Test
    void elBuilderRechazaCapacidadNoDefinida() {
        assertThrows(IllegalArgumentException.class, () -> Instancia.builder().agregar(1, 1).build());
    }

    @Test
    void elConstructorRechazaIdFueraDeOrden() {
        assertThrows(IllegalArgumentException.class,
                () -> new Instancia(5, List.of(new Articulo(1, 1, 1))));
    }

    @Test
    void articuloRechazaPesoNoPositivo() {
        assertThrows(IllegalArgumentException.class, () -> new Articulo(0, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Articulo(0, -3, 1));
    }

    @Test
    void articuloRechazaValorNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Articulo(0, 1, -1));
    }

    @Test
    void articuloAceptaValorCero() {
        assertEquals(0, new Articulo(0, 1, 0).valor());
    }
}
