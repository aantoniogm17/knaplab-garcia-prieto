package mx.tecnm.knaplab.observador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

class ObservadorBusquedaTest {

    /** Instancia FC con más de 20 000 nodos: la primera entre las semillas 1 a 10. */
    private static Instancia instanciaDificil() {
        for (long semilla = 1; semilla <= 10; semilla++) {
            Instancia instancia = Generador.generar(50, 1000, ClaseInstancia.FC, semilla);
            if (new RamificacionPoda().explorar(instancia).nodosExplorados() > 2 * RamificacionPoda.INTERVALO_NODOS) {
                return instancia;
            }
        }
        throw new AssertionError("Ninguna semilla produjo más de 20 000 nodos");
    }

    @Test
    void avisaCuandoMejoraAlIncumbente() {
        // El voraz obtiene 160; la búsqueda mejora primero a 180 (ids 0 y 2) y luego a 220 (ids 1 y 2).
        Instancia instancia = Instancia.builder().capacidad(50)
                .agregar(10, 60).agregar(20, 100).agregar(30, 120).build();
        List<EventoBusqueda> eventos = new ArrayList<>();
        RamificacionPoda rp = new RamificacionPoda();
        rp.agregarObservador(eventos::add);

        rp.resolver(instancia);

        assertEquals(List.of(180L, 220L),
                eventos.stream().map(e -> ((MejorSolucionEncontrada) e).valor()).toList());
    }

    @Test
    void noAvisaSiElVorazYaEsOptimo() {
        Instancia instancia = Instancia.builder().capacidad(100).agregar(3, 7).agregar(4, 8).build();
        List<EventoBusqueda> eventos = new ArrayList<>();
        RamificacionPoda rp = new RamificacionPoda();
        rp.agregarObservador(eventos::add);

        rp.resolver(instancia);

        assertTrue(eventos.isEmpty());
    }

    @Test
    void avisaCadaDiezMilNodos() {
        Instancia instancia = instanciaDificil();
        List<Long> avisos = new ArrayList<>();
        RamificacionPoda rp = new RamificacionPoda();
        rp.agregarObservador(evento -> {
            switch (evento) {
                case NodosExplorados n -> avisos.add(n.nodos());
                case MejorSolucionEncontrada m -> { }
            }
        });

        long nodos = rp.explorar(instancia).nodosExplorados();

        assertEquals(nodos / RamificacionPoda.INTERVALO_NODOS, avisos.size());
        for (int i = 0; i < avisos.size(); i++) {
            assertEquals((i + 1) * RamificacionPoda.INTERVALO_NODOS, avisos.get(i));
        }
    }

    @Test
    void lasMejorasSonEstrictamenteCrecientesYLaUltimaEsLaSolucion() {
        Instancia instancia = instanciaDificil();
        List<Long> valores = new ArrayList<>();
        RamificacionPoda rp = new RamificacionPoda();
        rp.agregarObservador(evento -> {
            if (evento instanceof MejorSolucionEncontrada m) {
                valores.add(m.valor());
            }
        });

        long valor = rp.resolver(instancia).valor();

        assertTrue(!valores.isEmpty(), "se esperaba al menos una mejora sobre el voraz");
        for (int i = 1; i < valores.size(); i++) {
            assertTrue(valores.get(i) > valores.get(i - 1));
        }
        assertEquals(valor, valores.get(valores.size() - 1));
    }

    @Test
    void todosLosObservadoresRecibenLosMismosEventos() {
        Instancia instancia = instanciaDificil();
        List<EventoBusqueda> uno = new ArrayList<>();
        List<EventoBusqueda> dos = new ArrayList<>();
        RamificacionPoda rp = new RamificacionPoda();
        rp.agregarObservador(uno::add);
        rp.agregarObservador(dos::add);

        rp.resolver(instancia);

        assertTrue(!uno.isEmpty());
        assertEquals(uno, dos);
    }

    @Test
    void losObservadoresNoAlteranElResultado() {
        Instancia instancia = instanciaDificil();
        RamificacionPoda observada = new RamificacionPoda();
        observada.agregarObservador(evento -> { });
        assertEquals(new RamificacionPoda().explorar(instancia), observada.explorar(instancia));
    }

    @Test
    void rechazaUnObservadorNulo() {
        assertThrows(NullPointerException.class, () -> new RamificacionPoda().agregarObservador(null));
    }
}
