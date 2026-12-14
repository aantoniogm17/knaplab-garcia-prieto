package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.ForkJoinPool;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.algoritmos.RamificacionPoda;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

/** Con profundidad 0 y un hilo, "rp-par" explora exactamente los mismos nodos que "rp". */
class ConteoNodosTest {

    private static ForkJoinPool POOL;

    @BeforeAll
    static void crearPool() {
        POOL = new ForkJoinPool(1);
    }

    @AfterAll
    static void cerrarPool() {
        POOL.close();
    }

    @Test
    void conProfundidadCeroCuentaLosMismosNodosQueLaSecuencial() {
        Instancia instancia = Generador.generar(50, 1000, ClaseInstancia.DC, 1);

        ResultadoRyP secuencial = new RamificacionPoda().resolverConConteo(instancia, new Cancelacion());
        ResultadoRyP paralela = new RyPParalela(POOL, 0).resolverConConteo(instancia, new Cancelacion());

        assertEquals(secuencial.nodos(), paralela.nodos());
        assertEquals(secuencial.solucion().valor(), paralela.solucion().valor());
    }
}
