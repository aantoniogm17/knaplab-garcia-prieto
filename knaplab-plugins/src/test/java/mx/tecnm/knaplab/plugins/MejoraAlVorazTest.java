package mx.tecnm.knaplab.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.algoritmos.Voraz;

class MejoraAlVorazTest {

    @Test
    void mejoraAlVorazCuandoElArticuloGrandeQuedaFuera() {
        Instancia instancia = Instancia.builder().capacidad(10).agregar(1, 2).agregar(10, 10).build();

        assertEquals(2, new Voraz().resolver(instancia).valor());
        assertEquals(new Solucion(List.of(1), 10, 10), new VorazMejorado().resolver(instancia));
    }

    @Test
    void enEmpateDevuelveLaSolucionDelVoraz() {
        // El voraz toma el id 1 (razón 2) y obtiene 4; el de mayor valor es el id 0, también con 4.
        Instancia instancia = Instancia.builder().capacidad(5).agregar(5, 4).agregar(2, 4).build();
        assertEquals(new Solucion(List.of(1), 4, 2), new VorazMejorado().resolver(instancia));
    }

    @Test
    void siNingunoCabeDevuelveUnaSolucionVacia() {
        Instancia instancia = Instancia.builder().capacidad(1).agregar(2, 9).agregar(3, 9).build();
        assertEquals(new Solucion(List.of(), 0, 0), new VorazMejorado().resolver(instancia));
    }
}
