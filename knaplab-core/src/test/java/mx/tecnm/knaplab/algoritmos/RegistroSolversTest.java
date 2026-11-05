package mx.tecnm.knaplab.algoritmos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;

class RegistroSolversTest {

    @Test
    void elRegistroPredeterminadoCreaTodosLosAlgoritmos() {
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        assertEquals(Set.of("voraz", "voraz-valor", "voraz-peso", "pd", "rp", "fb", "externo"), registro.nombres());
        for (String nombre : registro.nombres()) {
            assertEquals(nombre, registro.crear(nombre).nombre());
        }
    }

    @Test
    void cadaLlamadaCreaUnaInstanciaNueva() {
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        assertNotSame(registro.crear("pd"), registro.crear("pd"));
    }

    @Test
    void unNombreDesconocidoLanzaKnapLabException() {
        assertThrows(KnapLabException.class, () -> RegistroSolvers.predeterminado().crear("VORAZ"));
    }

    @Test
    void unNombreNoSePuedeRegistrarDosVeces() {
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        assertThrows(IllegalArgumentException.class, () -> registro.registrar("pd", Voraz::new));
    }

    @Test
    void agregarUnAlgoritmoSoloRequiereRegistrarlo() {
        Solver vacio = new Solver() {
            @Override
            public Solucion resolver(Instancia instancia) {
                return new Solucion(List.of(), 0, 0);
            }

            @Override
            public String nombre() {
                return "vacio";
            }
        };
        RegistroSolvers registro = RegistroSolvers.predeterminado().registrar("vacio", () -> vacio);
        assertEquals("vacio", registro.crear("vacio").nombre());
    }
}
