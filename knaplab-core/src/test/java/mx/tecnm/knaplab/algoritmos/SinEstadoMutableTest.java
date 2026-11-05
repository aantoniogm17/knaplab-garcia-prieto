package mx.tecnm.knaplab.algoritmos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

/** RamificacionPoda solo guarda configuración: nada de lo que cambia durante una llamada. */
class SinEstadoMutableTest {

    @Test
    void todosLosCamposDeclaradosSonFinal() {
        // Se omiten los campos sintéticos, como el que agrega JaCoCo al medir cobertura.
        Field[] campos = Arrays.stream(RamificacionPoda.class.getDeclaredFields())
                .filter(campo -> !campo.isSynthetic())
                .toArray(Field[]::new);

        assertTrue(campos.length > 0);
        for (Field campo : campos) {
            assertTrue(Modifier.isFinal(campo.getModifiers()), "no es final: " + campo.getName());
        }
    }

    @Test
    void laBusquedaEsUnaClaseInternaNoEstatica() throws ClassNotFoundException {
        Class<?> busqueda = Class.forName(RamificacionPoda.class.getName() + "$Busqueda");

        assertTrue(busqueda.isMemberClass());
        assertFalse(Modifier.isStatic(busqueda.getModifiers()));
    }

    @Test
    void rechazaUnIntervaloDeProgresoNoPositivo() {
        assertThrows(IllegalArgumentException.class, () -> new RamificacionPoda(0));
        assertThrows(IllegalArgumentException.class, () -> new RamificacionPoda(-1));
    }
}
