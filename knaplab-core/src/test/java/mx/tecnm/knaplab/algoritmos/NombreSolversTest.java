package mx.tecnm.knaplab.algoritmos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Cada algoritmo devuelve el nombre que fija la API mínima. */
class NombreSolversTest {

    @Test
    void vorazSeLlamaVoraz() {
        assertEquals("voraz", new Voraz().nombre());
    }

    @Test
    void programacionDinamicaSeLlamaPd() {
        assertEquals("pd", new ProgramacionDinamica().nombre());
    }

    @Test
    void fuerzaBrutaSeLlamaFb() {
        assertEquals("fb", new FuerzaBruta().nombre());
    }
}
