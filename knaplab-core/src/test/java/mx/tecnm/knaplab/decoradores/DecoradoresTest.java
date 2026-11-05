package mx.tecnm.knaplab.decoradores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;
import mx.tecnm.knaplab.Solver;
import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;

class DecoradoresTest {

    private static final Instancia INSTANCIA = Instancia.builder().capacidad(50)
            .agregar(10, 60).agregar(20, 100).agregar(30, 120).build();
    private static final Solucion OPTIMA = new Solucion(List.of(1, 2), 220, 50);

    /** Solver que cuenta sus llamadas. */
    private static final class Contador implements Solver {
        final AtomicInteger llamadas = new AtomicInteger();

        @Override
        public Solucion resolver(Instancia instancia) {
            llamadas.incrementAndGet();
            return new ProgramacionDinamica().resolver(instancia);
        }

        @Override
        public String nombre() {
            return "pd";
        }
    }

    /** Solver que siempre falla, y cuenta sus llamadas. */
    private static final class Fallido implements Solver {
        final AtomicInteger llamadas = new AtomicInteger();

        @Override
        public Solucion resolver(Instancia instancia) {
            llamadas.incrementAndGet();
            throw new KnapLabException("falla");
        }

        @Override
        public String nombre() {
            return "falla";
        }
    }

    private final Contador contador = new Contador();

    @Test
    void elDecoradorDeTiempoEntregaUnaDuracionPorLlamada() {
        List<Long> tiempos = new ArrayList<>();
        Solver solver = new DecoradorTiempo(contador, tiempos::add);

        assertEquals(OPTIMA, solver.resolver(INSTANCIA));
        assertEquals(OPTIMA, solver.resolver(INSTANCIA));

        assertEquals(2, tiempos.size());
        assertTrue(tiempos.stream().allMatch(t -> t >= 0));
    }

    @Test
    void elDecoradorDeTiempoMideTambienLasFallas() {
        List<Long> tiempos = new ArrayList<>();
        Solver solver = new DecoradorTiempo(new Fallido(), tiempos::add);

        assertThrows(KnapLabException.class, () -> solver.resolver(INSTANCIA));

        assertEquals(1, tiempos.size());
    }

    @Test
    void laBitacoraRegistraElResultado() {
        List<String> lineas = new ArrayList<>();

        new DecoradorBitacora(contador, lineas::add).resolver(INSTANCIA);

        assertEquals(List.of("pd n=3 C=50 valor=220 peso=50"), lineas);
    }

    @Test
    void laBitacoraRegistraLaExcepcionYLaVuelveALanzar() {
        List<String> lineas = new ArrayList<>();
        Solver solver = new DecoradorBitacora(new Fallido(), lineas::add);

        assertThrows(KnapLabException.class, () -> solver.resolver(INSTANCIA));

        assertEquals(1, lineas.size());
        assertTrue(lineas.get(0).startsWith("falla n=3 C=50 error="), lineas.get(0));
    }

    @Test
    void laCacheNoRecalculaUnaInstanciaIgual() {
        Solver solver = new DecoradorCache(contador);
        // Otra instancia con los mismos datos cuenta como la misma.
        Instancia igual = Instancia.builder().capacidad(50)
                .agregar(10, 60).agregar(20, 100).agregar(30, 120).build();

        Solucion primera = solver.resolver(INSTANCIA);

        assertSame(primera, solver.resolver(igual));
        assertEquals(1, contador.llamadas.get());
    }

    @Test
    void laCacheCalculaInstanciasDistintasPorSeparado() {
        Solver solver = new DecoradorCache(contador);
        solver.resolver(INSTANCIA);
        solver.resolver(Instancia.builder().capacidad(5).agregar(1, 1).build());
        assertEquals(2, contador.llamadas.get());
    }

    @Test
    void laCacheNoGuardaLasExcepciones() {
        Fallido fallido = new Fallido();
        Solver solver = new DecoradorCache(fallido);

        assertThrows(KnapLabException.class, () -> solver.resolver(INSTANCIA));
        assertThrows(KnapLabException.class, () -> solver.resolver(INSTANCIA));

        assertEquals(2, fallido.llamadas.get());
    }

    @Test
    void rechazanUnSolverNulo() {
        assertThrows(NullPointerException.class, () -> new DecoradorCache(null));
        assertThrows(NullPointerException.class, () -> new DecoradorTiempo(null, t -> { }));
        assertThrows(NullPointerException.class, () -> new DecoradorBitacora(null, l -> { }));
    }

    /** Las 6 formas de anidar los 3 decoradores; "T", "B" y "C" de adentro hacia afuera. */
    static Stream<String> ordenes() {
        return Stream.of("TBC", "TCB", "BTC", "BCT", "CTB", "CBT");
    }

    @ParameterizedTest
    @MethodSource("ordenes")
    void sePuedenAnidarEnCualquierOrden(String orden) {
        List<Long> tiempos = new ArrayList<>();
        List<String> lineas = new ArrayList<>();
        Solver solver = contador;
        for (char decorador : orden.toCharArray()) {
            UnaryOperator<Solver> envolver = switch (decorador) {
                case 'T' -> s -> new DecoradorTiempo(s, tiempos::add);
                case 'B' -> s -> new DecoradorBitacora(s, lineas::add);
                default -> DecoradorCache::new;
            };
            solver = envolver.apply(solver);
        }

        assertEquals("pd", solver.nombre());
        assertEquals(OPTIMA, solver.resolver(INSTANCIA));
        assertEquals(1, tiempos.size());
        assertEquals(1, lineas.size());

        // En la segunda llamada, la caché evita al algoritmo y a los decoradores que envuelve.
        assertEquals(OPTIMA, solver.resolver(INSTANCIA));
        assertEquals(1, contador.llamadas.get());
        int posicionCache = orden.indexOf('C');
        assertEquals(orden.indexOf('T') > posicionCache ? 2 : 1, tiempos.size());
        assertEquals(orden.indexOf('B') > posicionCache ? 2 : 1, lineas.size());
    }
}
