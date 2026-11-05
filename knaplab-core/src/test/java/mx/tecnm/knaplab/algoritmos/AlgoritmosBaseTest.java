package mx.tecnm.knaplab.algoritmos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.Instancia;
import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.Solucion;

/** Reglas de C1 para el voraz, la programación dinámica y la fuerza bruta. */
class AlgoritmosBaseTest {

    @Test
    void elVorazResuelveEmpatesPorMenorIndice() {
        // Las tres razones valen 2; solo caben dos artículos de peso 2 o el de peso 4.
        Instancia instancia = Instancia.builder().capacidad(4)
                .agregar(2, 4).agregar(4, 8).agregar(2, 4).build();
        assertEquals(List.of(0, 2), new Voraz().resolver(instancia).seleccionados());
    }

    @Test
    void contraejemploDocumentadoDelVoraz() {
        Instancia instancia = Instancia.builder().capacidad(50)
                .agregar(10, 60).agregar(20, 100).agregar(30, 120).build();
        Solucion voraz = new Voraz().resolver(instancia);
        Solucion optima = new ProgramacionDinamica().resolver(instancia);
        assertEquals(new Solucion(List.of(0, 1), 160, 30), voraz);
        assertEquals(new Solucion(List.of(1, 2), 220, 50), optima);
    }

    @Test
    void laProgramacionDinamicaRechazaTablasDeMasDeCienMillonesDeCeldas() {
        Instancia instancia = Instancia.builder().capacidad(100_000_000).agregar(1, 1).build();
        assertThrows(KnapLabException.class, () -> new ProgramacionDinamica().resolver(instancia));
    }

    @Test
    void elLimiteDeCeldasEsExacto() {
        // (1 + 1) × (49 999 999 + 1) = 10^8 celdas: se admite; una celda más de capacidad ya no.
        assertDoesNotThrow(() -> ProgramacionDinamica.validarTamano(1, 49_999_999));
        assertThrows(KnapLabException.class, () -> ProgramacionDinamica.validarTamano(1, 50_000_000));
    }

    @Test
    void elCalculoDeCeldasNoSeDesbordaConCapacidadMaxima() {
        assertThrows(KnapLabException.class,
                () -> ProgramacionDinamica.validarTamano(Integer.MAX_VALUE - 1, Integer.MAX_VALUE - 1));
    }

    @Test
    void laFuerzaBrutaRechazaMasDeVeinteArticulos() {
        assertThrows(KnapLabException.class, () -> new FuerzaBruta().resolver(unos(21)));
    }

    @Test
    void laFuerzaBrutaAdmiteVeinteArticulos() {
        assertEquals(20, new FuerzaBruta().resolver(unos(20)).valor());
    }

    private static Instancia unos(int n) {
        Instancia.Builder builder = Instancia.builder().capacidad(n);
        for (int i = 0; i < n; i++) {
            builder.agregar(1, 1);
        }
        return builder.build();
    }
}
