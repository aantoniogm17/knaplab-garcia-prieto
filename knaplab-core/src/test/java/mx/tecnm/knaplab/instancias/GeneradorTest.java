package mx.tecnm.knaplab.instancias;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import mx.tecnm.knaplab.Articulo;
import mx.tecnm.knaplab.Instancia;

class GeneradorTest {

    @Test
    void reproduceLaInstanciaConocidaNcSemilla1() {
        Instancia instancia = Generador.generar(5, 100, ClaseInstancia.NC, 1);
        assertEquals("5,100\n27,3\n82,38\n12,33\n71,98\n8,7\n", ArchivoInstancias.aTexto(instancia));
    }

    @Test
    void reproduceLaInstanciaConocidaDcSemilla42() {
        Instancia instancia = Generador.generar(5, 100, ClaseInstancia.DC, 42);
        assertEquals("5,141\n32,34\n82,87\n82,80\n57,52\n29,25\n", ArchivoInstancias.aTexto(instancia));
    }

    @ParameterizedTest
    @EnumSource(ClaseInstancia.class)
    void laMismaSemillaProduceLaMismaInstancia(ClaseInstancia clase) {
        assertEquals(Generador.generar(50, 1000, clase, 7), Generador.generar(50, 1000, clase, 7));
    }

    @Test
    void semillasDistintasProducenInstanciasDistintas() {
        assertNotEquals(Generador.generar(50, 1000, ClaseInstancia.NC, 1),
                Generador.generar(50, 1000, ClaseInstancia.NC, 2));
    }

    @ParameterizedTest
    @EnumSource(ClaseInstancia.class)
    void cumpleLasReglasDePisinger(ClaseInstancia clase) {
        int R = 1000;
        int decimo = R / 10;
        for (long semilla = 1; semilla <= 20; semilla++) {
            Instancia instancia = Generador.generar(200, R, clase, semilla);
            long sumaPesos = 0;
            for (Articulo a : instancia.articulos()) {
                assertTrue(a.peso() >= 1 && a.peso() <= R, "peso fuera de [1, R]: " + a);
                int v = a.valor();
                switch (clase) {
                    case NC -> assertTrue(v >= 1 && v <= R, "NC fuera de [1, R]: " + a);
                    case DC -> assertTrue(v >= Math.max(1, a.peso() - decimo) && v <= a.peso() + decimo,
                            "DC fuera de rango: " + a);
                    case FC -> assertEquals(a.peso() + decimo, v);
                    case SS -> assertEquals(a.peso(), v);
                }
                sumaPesos += a.peso();
            }
            assertEquals(sumaPesos / 2, instancia.capacidad());
        }
    }

    @Test
    void asignaIdDeCeroANMenosUno() {
        Instancia instancia = Generador.generar(20, 100, ClaseInstancia.SS, 3);
        for (int j = 0; j < instancia.n(); j++) {
            assertEquals(j, instancia.articulos().get(j).id());
        }
    }

    @Test
    void conRMenorQueDiezLaClaseDcNoSeSaleDeRango() {
        Instancia instancia = Generador.generar(30, 5, ClaseInstancia.DC, 9);
        for (Articulo a : instancia.articulos()) {
            assertEquals(a.peso(), a.valor());
        }
    }

    @Test
    void rechazaParametrosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> Generador.generar(0, 100, ClaseInstancia.NC, 1));
        assertThrows(IllegalArgumentException.class, () -> Generador.generar(5, 0, ClaseInstancia.NC, 1));
        assertThrows(IllegalArgumentException.class, () -> Generador.generar(5, 100, null, 1));
    }
}
