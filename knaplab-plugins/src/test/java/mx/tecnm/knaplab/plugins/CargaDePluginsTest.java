package mx.tecnm.knaplab.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import mx.tecnm.knaplab.KnapLabException;
import mx.tecnm.knaplab.algoritmos.RegistroSolvers;

class CargaDePluginsTest {

    @Test
    void unRegistroNuevoCreaElPluginDespuesDeCargarlo() {
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        registro.cargarPlugins();

        assertInstanceOf(VorazMejorado.class, registro.crear("voraz-mejorado"));
        assertEquals("voraz-mejorado", registro.crear("voraz-mejorado").nombre());
    }

    @Test
    void cadaLlamadaCreaUnaInstanciaNueva() {
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        registro.cargarPlugins();
        assertNotSame(registro.crear("voraz-mejorado"), registro.crear("voraz-mejorado"));
    }

    @Test
    void antesDeCargarlosElPluginNoExiste() {
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        assertThrows(KnapLabException.class, () -> registro.crear("voraz-mejorado"));
    }

    @Test
    void unNombreRepetidoLanzaKnapLabException() {
        RegistroSolvers registro = RegistroSolvers.predeterminado();
        registro.cargarPlugins();
        assertThrows(KnapLabException.class, registro::cargarPlugins);
    }
}
