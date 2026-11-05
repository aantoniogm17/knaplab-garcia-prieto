package mx.tecnm.knaplab.algoritmos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.KnapLabException;

/** Sin el jar del plugin en el classpath, el núcleo no conoce "voraz-mejorado". */
class SinPluginsTest {

    @Test
    void elNucleoNoConoceAlVorazMejorado() {
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        registro.cargarPlugins();
        assertThrows(KnapLabException.class, () -> registro.crear("voraz-mejorado"));
    }

    @Test
    void cargarPluginsSinPluginsNoCambiaElRegistro() {
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        var antes = registro.nombres();
        registro.cargarPlugins();
        assertEquals(antes, registro.nombres());
    }
}
