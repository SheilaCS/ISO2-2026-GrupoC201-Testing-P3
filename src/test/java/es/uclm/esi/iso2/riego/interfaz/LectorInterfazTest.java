package es.uclm.esi.iso2.riego.interfaz;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class LectorInterfazTest {

    @Test
    void leerLineaCorrectamente() {

        ByteArrayInputStream entrada =
                new ByteArrayInputStream(
                        "hola\n".getBytes(StandardCharsets.UTF_8));

        LectorInterfaz lector =
                new LectorInterfaz(entrada);

        assertEquals(
                "hola",
                lector.leerLinea());
    }

    @Test
    void lanzarExcepcionCuandoNoHayMasLineas() {

        ByteArrayInputStream entrada =
                new ByteArrayInputStream(new byte[0]);

        LectorInterfaz lector =
                new LectorInterfaz(entrada);

        assertThrows(
                FinDeEntradaException.class,
                lector::leerLinea);
    }
}