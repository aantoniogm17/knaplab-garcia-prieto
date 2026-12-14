package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.ForkJoinPool;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.algoritmos.ProgramacionDinamica;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

/** Con la cancelación ya activada, la primera fila lanza CanceladoException. */
class PDParalelaCancelacionTest {

    private static final Instancia INSTANCIA = Generador.generar(200, 1000, ClaseInstancia.FC, 1);
    private static ForkJoinPool POOL;

    @BeforeAll
    static void crearPool() {
        POOL = new ForkJoinPool(8);
    }

    @AfterAll
    static void cerrarPool() {
        POOL.close();
    }

    @Test
    void conLaCancelacionActivadaLanzaCanceladoException() {
        Cancelacion cancelacion = new Cancelacion();
        cancelacion.cancelar();

        assertThrows(CanceladoException.class, () -> new PDParalela(POOL, 16).resolver(INSTANCIA, cancelacion));
    }

    @Test
    void laProgramacionDinamicaSecuencialTambienSeCancela() {
        Cancelacion cancelacion = new Cancelacion();
        cancelacion.cancelar();

        assertThrows(CanceladoException.class, () -> new ProgramacionDinamica().resolver(INSTANCIA, cancelacion));
    }
}
