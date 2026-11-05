package mx.tecnm.knaplab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;
import mx.tecnm.knaplab.decoradores.DecoradorTiempo;

/** Método default {@code resolverValidado} y método static {@code cronometrado} de {@link Solver}. */
class MetodosDeSolverTest {

    private static final Instancia INSTANCIA = Instancia.builder().capacidad(50)
            .agregar(10, 60).agregar(20, 100).agregar(30, 120).build();

    /** Solver de prueba que devuelve siempre la misma solución. */
    private static Solver devuelve(Solucion solucion) {
        return new Solver() {
            @Override
            public Solucion resolver(Instancia instancia) {
                return solucion;
            }

            @Override
            public String nombre() {
                return "prueba";
            }
        };
    }

    @Test
    void resolverValidadoDevuelveUnaSolucionCorrecta() {
        assertEquals(new Solucion(List.of(1, 2), 220, 50), new ProgramacionDinamica().resolverValidado(INSTANCIA));
    }

    @Test
    void resolverValidadoRechazaUnPesoDeMas() {
        Solver excedido = devuelve(new Solucion(List.of(0, 1, 2), 280, 60));
        assertThrows(KnapLabException.class, () -> excedido.resolverValidado(INSTANCIA));
    }

    @Test
    void resolverValidadoRechazaUnValorQueNoEsLaSuma() {
        Solver inflado = devuelve(new Solucion(List.of(0), 999, 10));
        assertThrows(KnapLabException.class, () -> inflado.resolverValidado(INSTANCIA));
    }

    @Test
    void resolverValidadoRechazaUnPesoQueNoEsLaSuma() {
        Solver mal = devuelve(new Solucion(List.of(0), 60, 1));
        assertThrows(KnapLabException.class, () -> mal.resolverValidado(INSTANCIA));
    }

    @Test
    void resolverValidadoRechazaIdFueraDeRango() {
        Solver mal = devuelve(new Solucion(List.of(3), 0, 0));
        assertThrows(KnapLabException.class, () -> mal.resolverValidado(INSTANCIA));
    }

    @Test
    void cronometradoEnvuelveConElDecoradorDeTiempoYConservaElResultado() {
        Solver solver = Solver.cronometrado(new ProgramacionDinamica());

        DecoradorTiempo decorador = assertInstanceOf(DecoradorTiempo.class, solver);
        assertEquals(-1, decorador.ultimaDuracionNanos());
        assertEquals("pd", solver.nombre());
        assertEquals(new Solucion(List.of(1, 2), 220, 50), solver.resolver(INSTANCIA));
        assertTrue(decorador.ultimaDuracionNanos() >= 0);
    }
}
