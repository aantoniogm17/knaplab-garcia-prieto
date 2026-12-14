package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.ForkJoinPool;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;

/** Con n × (C+1) ≈ 4×10⁸ celdas se rechaza la instancia antes de reservar memoria. */
class PDParalelaMemoriaTest {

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
    void rechazaUnaTablaDemasiadoGrande() {
        Instancia.Builder builder = Instancia.builder().capacidad(20_000);
        for (int i = 0; i < 20_000; i++) {
            builder.agregar(1, 1);
        }
        Instancia instancia = builder.build();

        assertThrows(KnapLabException.class, () -> new PDParalela(POOL, 16).resolver(instancia));
    }
}
