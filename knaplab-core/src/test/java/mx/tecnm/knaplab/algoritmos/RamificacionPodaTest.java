package mx.tecnm.knaplab.algoritmos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

class RamificacionPodaTest {

    private final RamificacionPoda rp = new RamificacionPoda();

    @Test
    void seLlamaRp() {
        assertEquals("rp", rp.nombre());
    }

    @Test
    void encuentraElOptimoDondeElVorazFalla() {
        Instancia instancia = Instancia.builder().capacidad(50)
                .agregar(10, 60).agregar(20, 100).agregar(30, 120).build();
        assertEquals(new Solucion(List.of(1, 2), 220, 50), rp.resolver(instancia));
    }

    @Test
    void conCapacidadCeroNoEligeNada() {
        Instancia instancia = Instancia.builder().capacidad(0).agregar(1, 5).agregar(2, 9).build();
        assertEquals(new Solucion(List.of(), 0, 0), rp.resolver(instancia));
    }

    @Test
    void conservaElVorazCuandoYaEsOptimoYPodaLaRaiz() {
        // Todos caben: la cota de la raíz iguala al incumbente voraz y no se ramifica.
        Instancia instancia = Instancia.builder().capacidad(100).agregar(3, 7).agregar(4, 8).build();
        RamificacionPoda.Resultado resultado = rp.explorar(instancia);
        assertEquals(new Solucion(List.of(0, 1), 15, 7), resultado.solucion());
        assertEquals(1, resultado.nodosExplorados());
    }

    @Test
    void noSeDesbordaConPesosYValoresGrandes() {
        Instancia instancia = Instancia.builder().capacidad(Integer.MAX_VALUE)
                .agregar(Integer.MAX_VALUE, Integer.MAX_VALUE)
                .agregar(Integer.MAX_VALUE - 1, Integer.MAX_VALUE)
                .agregar(1, Integer.MAX_VALUE).build();
        assertEquals(2L * Integer.MAX_VALUE, rp.resolver(instancia).valor());
    }

    @ParameterizedTest
    @EnumSource(ClaseInstancia.class)
    void coincideConLaFuerzaBrutaYExploraMenosNodos(ClaseInstancia clase) {
        FuerzaBruta fb = new FuerzaBruta();
        for (long semilla = 1; semilla <= 50; semilla++) {
            Instancia instancia = Generador.generar(15, 100, clase, semilla);
            RamificacionPoda.Resultado resultado = rp.explorar(instancia);
            assertEquals(fb.resolver(instancia).valor(), resultado.solucion().valor());
            assertTrue(resultado.nodosExplorados() < (1L << 16) - 1, "no podó: " + resultado.nodosExplorados());
        }
    }

    @Test
    void repetirLaLlamadaDaElMismoResultado() {
        Instancia instancia = Generador.generar(50, 1000, ClaseInstancia.DC, 3);
        assertEquals(rp.explorar(instancia), rp.explorar(instancia));
    }
}
