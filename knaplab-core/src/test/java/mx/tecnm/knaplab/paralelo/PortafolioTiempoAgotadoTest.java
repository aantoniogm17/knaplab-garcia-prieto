package mx.tecnm.knaplab.paralelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.algoritmos.Voraz;
import mx.tecnm.knaplab.instancias.ClaseInstancia;
import mx.tecnm.knaplab.instancias.Generador;

/** Con límite de 1 ms sobre FC_n200_r1000_s1 ningún exacto alcanza a terminar y gana el voraz. */
class PortafolioTiempoAgotadoTest {

    @Test
    @Timeout(60)
    void conElTiempoAgotadoDevuelveElVoraz() {
        Instancia instancia = Generador.generar(200, 1000, ClaseInstancia.FC, 1);

        ResultadoPortafolio resultado = new Portafolio(Duration.ofMillis(1)).resolverConDetalle(instancia);

        assertFalse(resultado.optima());
        assertEquals("voraz", resultado.ganador());
        assertEquals(new Voraz().resolver(instancia), resultado.solucion());
    }
}
