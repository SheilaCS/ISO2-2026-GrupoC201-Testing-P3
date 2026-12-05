package es.uclm.esi.iso2.riego.dominio;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class LecturaSensoresTest {

    @Test
    void humedadValidaMinima() {

        assertDoesNotThrow(() ->
                new LecturaSensores(
                        0,
                        20,
                        false,
                        LocalTime.NOON));
    }

    @Test
    void humedadValidaMaxima() {

        assertDoesNotThrow(() ->
                new LecturaSensores(
                        100,
                        20,
                        false,
                        LocalTime.NOON));
    }

    @Test
    void humedadMenorQueMinima() {

        assertThrows(
                HumedadFueraDeRangoException.class,
                () -> new LecturaSensores(
                        -0.01,
                        20,
                        false,
                        LocalTime.NOON));
    }

    @Test
    void humedadMayorQueMaxima() {

        assertThrows(
                HumedadFueraDeRangoException.class,
                () -> new LecturaSensores(
                        100.01,
                        20,
                        false,
                        LocalTime.NOON));
    }

    @Test
    void humedadNaN() {

        assertThrows(
                HumedadFueraDeRangoException.class,
                () -> new LecturaSensores(
                        Double.NaN,
                        20,
                        false,
                        LocalTime.NOON));
    }
}