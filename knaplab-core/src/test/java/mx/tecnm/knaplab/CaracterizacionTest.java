package mx.tecnm.knaplab;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.algoritmos.RegistroSolvers;

/**
 * Pruebas de caracterización (Parte B3) migradas a la API de KnapLab (Parte B4, paso 8).
 *
 * <p>Son las mismas 30 pruebas que se escribieron sobre el {@code Optimizador} original, con los
 * mismos arreglos esperados; solo cambia la forma de invocar el algoritmo: ahora se crea con
 * {@link RegistroSolvers} y se resuelve una {@link Instancia}. La {@link Solucion} se convierte
 * al arreglo de ceros y unos que devolvía el código legado.
 */
class CaracterizacionTest {

    private static final RegistroSolvers REGISTRO = RegistroSolvers.predeterminado();

    // Instancia de la presentación de la unidad: capacidad 50.
    private static final int[] PRES_PESOS = {10, 20, 30};
    private static final int[] PRES_VALORES = {60, 100, 120};
    private static final int PRES_CAP = 50;

    // Instancia clásica de 4 artículos donde el voraz coincide con el óptimo.
    private static final int[] CLAS_PESOS = {5, 4, 6, 3};
    private static final int[] CLAS_VALORES = {10, 40, 30, 50};
    private static final int CLAS_CAP = 10;

    // Capacidad cero: ningún artículo cabe.
    private static final int[] CERO_PESOS = {1, 2, 3};
    private static final int[] CERO_VALORES = {10, 20, 30};
    private static final int CERO_CAP = 0;

    // Todos los artículos caben.
    private static final int[] TODOS_PESOS = {3, 4, 5};
    private static final int[] TODOS_VALORES = {7, 8, 9};
    private static final int TODOS_CAP = 100;

    // Ningún artículo cabe: todos pesan más que la capacidad.
    private static final int[] NINGUNO_PESOS = {11, 12, 15};
    private static final int[] NINGUNO_VALORES = {5, 6, 7};
    private static final int NINGUNO_CAP = 10;

    // Empates: tres artículos idénticos y solo caben dos.
    private static final int[] EMP_PESOS = {2, 2, 2};
    private static final int[] EMP_VALORES = {4, 4, 4};
    private static final int EMP_CAP = 4;

    // Un solo artículo que llena la capacidad exacta.
    private static final int[] UNO_PESOS = {7};
    private static final int[] UNO_VALORES = {13};
    private static final int UNO_CAP = 7;

    // Artículos con valor cero.
    private static final int[] VCERO_PESOS = {4, 3, 2};
    private static final int[] VCERO_VALORES = {0, 5, 0};
    private static final int VCERO_CAP = 6;

    // Diez artículos, el máximo permitido en B3.
    private static final int[] DIEZ_PESOS = {23, 31, 29, 44, 53, 38, 63, 85, 89, 82};
    private static final int[] DIEZ_VALORES = {92, 57, 49, 68, 60, 43, 67, 84, 87, 72};
    private static final int DIEZ_CAP = 165;

    // El artículo con mejor razón valor/peso bloquea la combinación óptima.
    private static final int[] PIERDE_PESOS = {1, 10, 10};
    private static final int[] PIERDE_VALORES = {2, 10, 10};
    private static final int PIERDE_CAP = 20;

    private static int[] resolver(String nombre, int[] pesos, int[] valores, int capacidad) {
        Instancia.Builder builder = Instancia.builder().capacidad(capacidad);
        for (int i = 0; i < pesos.length; i++) {
            builder.agregar(pesos[i], valores[i]);
        }
        Solucion solucion = REGISTRO.crear(nombre).resolver(builder.build());
        int[] seleccion = new int[pesos.length];
        for (int id : solucion.seleccionados()) {
            seleccion[id] = 1;
        }
        return seleccion;
    }

    @Nested
    @DisplayName("voraz")
    class Voraz {

        private int[] resolver(int[] pesos, int[] valores, int capacidad) {
            return CaracterizacionTest.resolver("voraz", pesos, valores, capacidad);
        }

        @Test
        void instanciaDeLaPresentacion() {
            assertArrayEquals(new int[] {1, 1, 0}, resolver(PRES_PESOS, PRES_VALORES, PRES_CAP));
        }

        @Test
        void instanciaClasicaDeCuatroArticulos() {
            assertArrayEquals(new int[] {0, 1, 0, 1}, resolver(CLAS_PESOS, CLAS_VALORES, CLAS_CAP));
        }

        @Test
        void capacidadCero() {
            assertArrayEquals(new int[] {0, 0, 0}, resolver(CERO_PESOS, CERO_VALORES, CERO_CAP));
        }

        @Test
        void todosLosArticulosCaben() {
            assertArrayEquals(new int[] {1, 1, 1}, resolver(TODOS_PESOS, TODOS_VALORES, TODOS_CAP));
        }

        @Test
        void ningunArticuloCabe() {
            assertArrayEquals(new int[] {0, 0, 0}, resolver(NINGUNO_PESOS, NINGUNO_VALORES, NINGUNO_CAP));
        }

        @Test
        void empatesSeResuelvenPorMenorIndice() {
            assertArrayEquals(new int[] {1, 1, 0}, resolver(EMP_PESOS, EMP_VALORES, EMP_CAP));
        }

        @Test
        void unSoloArticulo() {
            assertArrayEquals(new int[] {1}, resolver(UNO_PESOS, UNO_VALORES, UNO_CAP));
        }

        @Test
        void tomaArticulosDeValorCeroSiCaben() {
            assertArrayEquals(new int[] {0, 1, 1}, resolver(VCERO_PESOS, VCERO_VALORES, VCERO_CAP));
        }

        @Test
        void diezArticulos() {
            assertArrayEquals(new int[] {1, 1, 1, 1, 0, 1, 0, 0, 0, 0},
                    resolver(DIEZ_PESOS, DIEZ_VALORES, DIEZ_CAP));
        }

        @Test
        void noEsOptimoCuandoElDeMejorRazonBloquea() {
            assertArrayEquals(new int[] {1, 1, 0}, resolver(PIERDE_PESOS, PIERDE_VALORES, PIERDE_CAP));
        }
    }

    @Nested
    @DisplayName("pd")
    class Dinamica {

        private int[] resolver(int[] pesos, int[] valores, int capacidad) {
            return CaracterizacionTest.resolver("pd", pesos, valores, capacidad);
        }

        @Test
        void instanciaDeLaPresentacion() {
            assertArrayEquals(new int[] {0, 1, 1}, resolver(PRES_PESOS, PRES_VALORES, PRES_CAP));
        }

        @Test
        void instanciaClasicaDeCuatroArticulos() {
            assertArrayEquals(new int[] {0, 1, 0, 1}, resolver(CLAS_PESOS, CLAS_VALORES, CLAS_CAP));
        }

        @Test
        void capacidadCero() {
            assertArrayEquals(new int[] {0, 0, 0}, resolver(CERO_PESOS, CERO_VALORES, CERO_CAP));
        }

        @Test
        void todosLosArticulosCaben() {
            assertArrayEquals(new int[] {1, 1, 1}, resolver(TODOS_PESOS, TODOS_VALORES, TODOS_CAP));
        }

        @Test
        void ningunArticuloCabe() {
            assertArrayEquals(new int[] {0, 0, 0}, resolver(NINGUNO_PESOS, NINGUNO_VALORES, NINGUNO_CAP));
        }

        @Test
        void empatesSeResuelvenPorMenorIndice() {
            assertArrayEquals(new int[] {1, 1, 0}, resolver(EMP_PESOS, EMP_VALORES, EMP_CAP));
        }

        @Test
        void unSoloArticulo() {
            assertArrayEquals(new int[] {1}, resolver(UNO_PESOS, UNO_VALORES, UNO_CAP));
        }

        @Test
        void ignoraArticulosDeValorCero() {
            assertArrayEquals(new int[] {0, 1, 0}, resolver(VCERO_PESOS, VCERO_VALORES, VCERO_CAP));
        }

        @Test
        void diezArticulos() {
            assertArrayEquals(new int[] {1, 1, 1, 1, 0, 1, 0, 0, 0, 0},
                    resolver(DIEZ_PESOS, DIEZ_VALORES, DIEZ_CAP));
        }

        @Test
        void encuentraElOptimoDondeElVorazFalla() {
            assertArrayEquals(new int[] {0, 1, 1}, resolver(PIERDE_PESOS, PIERDE_VALORES, PIERDE_CAP));
        }
    }

    @Nested
    @DisplayName("fb")
    class FuerzaBruta {

        private int[] resolver(int[] pesos, int[] valores, int capacidad) {
            return CaracterizacionTest.resolver("fb", pesos, valores, capacidad);
        }

        @Test
        void instanciaDeLaPresentacion() {
            assertArrayEquals(new int[] {0, 1, 1}, resolver(PRES_PESOS, PRES_VALORES, PRES_CAP));
        }

        @Test
        void instanciaClasicaDeCuatroArticulos() {
            assertArrayEquals(new int[] {0, 1, 0, 1}, resolver(CLAS_PESOS, CLAS_VALORES, CLAS_CAP));
        }

        @Test
        void capacidadCero() {
            assertArrayEquals(new int[] {0, 0, 0}, resolver(CERO_PESOS, CERO_VALORES, CERO_CAP));
        }

        @Test
        void todosLosArticulosCaben() {
            assertArrayEquals(new int[] {1, 1, 1}, resolver(TODOS_PESOS, TODOS_VALORES, TODOS_CAP));
        }

        @Test
        void ningunArticuloCabe() {
            assertArrayEquals(new int[] {0, 0, 0}, resolver(NINGUNO_PESOS, NINGUNO_VALORES, NINGUNO_CAP));
        }

        @Test
        void empatesEligenLaPrimeraMascaraOptima() {
            assertArrayEquals(new int[] {1, 1, 0}, resolver(EMP_PESOS, EMP_VALORES, EMP_CAP));
        }

        @Test
        void unSoloArticulo() {
            assertArrayEquals(new int[] {1}, resolver(UNO_PESOS, UNO_VALORES, UNO_CAP));
        }

        @Test
        void ignoraArticulosDeValorCero() {
            assertArrayEquals(new int[] {0, 1, 0}, resolver(VCERO_PESOS, VCERO_VALORES, VCERO_CAP));
        }

        @Test
        void diezArticulos() {
            assertArrayEquals(new int[] {1, 1, 1, 1, 0, 1, 0, 0, 0, 0},
                    resolver(DIEZ_PESOS, DIEZ_VALORES, DIEZ_CAP));
        }

        @Test
        void encuentraElOptimoDondeElVorazFalla() {
            assertArrayEquals(new int[] {0, 1, 1}, resolver(PIERDE_PESOS, PIERDE_VALORES, PIERDE_CAP));
        }
    }
}
