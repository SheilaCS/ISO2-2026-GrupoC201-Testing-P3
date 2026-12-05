package es.uclm.esi.iso2.riego.interfaz;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void ejecutarMain() {

        String datos =
                "15\n" +
                "30\n" +
                "n\n" +
                "10:00\n" +
                "n\n";

        System.setIn(
                new ByteArrayInputStream(
                        datos.getBytes()));

        assertDoesNotThrow(
                () -> Main.main(new String[0]));
    }
}