package mx.tecnm.knaplab.externo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.algoritmos.FuerzaBruta;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

class AdaptadorSolverExternoTest {

    private final AdaptadorSolverExterno adaptador = new AdaptadorSolverExterno();

    @Test
    void seLlamaExterno() {
        assertEquals("externo", adaptador.nombre());
    }

    @Test
    void devuelveUnaSolucionConLasReglasDeLaApi() {
        Instancia instancia = Instancia.builder().capacidad(50)
                .agregar(10, 60).agregar(20, 100).agregar(30, 120).build();
        assertEquals(new Solucion(List.of(1, 2), 220, 50), adaptador.resolver(instancia));
    }

    @Test
    void calculaValorYPesoConEnterosSinPerdida() {
        // Ambos valores son enteros grandes; su suma debe conservar la exactitud de long.
        Instancia instancia = Instancia.builder().capacidad(2)
                .agregar(1, Integer.MAX_VALUE).agregar(1, Integer.MAX_VALUE - 1).build();
        assertEquals(new Solucion(List.of(0, 1), 2L * Integer.MAX_VALUE - 1, 2), adaptador.resolver(instancia));
    }

    @ParameterizedTest
    @EnumSource(ClaseInstancia.class)
    void coincideConLaFuerzaBruta(ClaseInstancia clase) {
        FuerzaBruta fb = new FuerzaBruta();
        for (long semilla = 1; semilla <= 50; semilla++) {
            Instancia instancia = Generador.generar(15, 100, clase, semilla);
            assertEquals(fb.resolver(instancia).valor(), adaptador.resolver(instancia).valor());
        }
    }

    @Test
    void traduceElFalloDelSolverExternoAKnapLabException() {
        Instancia.Builder builder = Instancia.builder().capacidad(1);
        for (int i = 0; i < 501; i++) {
            builder.agregar(1, 1);
        }
        Instancia instancia = builder.build();

        KnapLabException e = assertThrows(KnapLabException.class, () -> adaptador.resolver(instancia));

        assertInstanceOf(IllegalStateException.class, e.getCause());
    }

    @Test
    void admiteQuinientosArticulos() {
        Instancia.Builder builder = Instancia.builder().capacidad(10);
        for (int i = 0; i < 500; i++) {
            builder.agregar(1, 1);
        }
        assertEquals(10, adaptador.resolver(builder.build()).valor());
    }
}
