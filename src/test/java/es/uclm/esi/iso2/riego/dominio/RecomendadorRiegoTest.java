package es.uclm.esi.iso2.riego.dominio;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RecomendadorRiegoTest {

    private final RecomendadorRiego recomendador = new RecomendadorRiego();

    @Test
    void deberiaDevolverRiegoIntenso() {
        Recomendacion r = recomendador.recomendar(
                10,
                30,
                false,
                LocalTime.of(10, 0));

        assertEquals(Recomendacion.RIEGO_INTENSO, r);
    }

    @Test
    void deberiaDevolverRiegoLigero() {

        Recomendacion r = recomendador.recomendar(
                30,
                30,
                false,
                LocalTime.of(10, 0));

        assertEquals(Recomendacion.RIEGO_LIGERO, r);
    }

    @Test
    void deberiaDevolverNoRegar() {

        Recomendacion r = recomendador.recomendar(
                30,
                20,
                true,
                LocalTime.of(10, 0));

        assertEquals(Recomendacion.NO_REGAR, r);
    }

    @Test
    void deberiaDevolverDrenajeEmergencia() {

        Recomendacion r = recomendador.recomendar(
                70,
                0,
                false,
                LocalTime.of(10, 0));

        assertEquals(Recomendacion.DRENAJE_EMERGENCIA, r);
    }

    @Test
    void deberiaDevolverSinAccion() {

        Recomendacion r = recomendador.recomendar(
                50,
                20,
                false,
                LocalTime.of(10, 0));

        assertEquals(Recomendacion.SIN_ACCION, r);
    }

    @Test
    void deberiaDevolverRiegoPospuestoEnFranjaDeInsolacion() {

        Recomendacion r = recomendador.recomendar(
                15,
                30,
                false,
                LocalTime.of(13, 0));

        assertEquals(Recomendacion.RIEGO_POSPUESTO, r);
    }

    @Test
    void deberiaDevolverRiegoCriticoSiHumedadMenorQue10() {

        Recomendacion r = recomendador.recomendar(
                5,
                30,
                false,
                LocalTime.of(13, 0));

        assertEquals(Recomendacion.RIEGO_CRITICO, r);
    }

    @Test
    void lecturaNulaDebeLanzarExcepcion() {

        assertThrows(
                LecturaInvalidaException.class,
                () -> recomendador.recomendar((LecturaSensores) null));
    }
    @Test
void humedadMinimaValida() {

    assertDoesNotThrow(() ->
            new LecturaSensores(
                    0,
                    20,
                    false,
                    LocalTime.NOON));
}

@Test
void humedadMaximaValida() {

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

@Test
void temperaturaMinimaValida() {

    assertDoesNotThrow(() ->
            new LecturaSensores(
                    50,
                    -50,
                    false,
                    LocalTime.NOON));
}

@Test
void temperaturaMaximaValida() {

    assertDoesNotThrow(() ->
            new LecturaSensores(
                    50,
                    60,
                    false,
                    LocalTime.NOON));
}

@Test
void temperaturaMenorQueMinima() {

    assertThrows(
            TemperaturaFueraDeRangoException.class,
            () -> new LecturaSensores(
                    50,
                    -50.01,
                    false,
                    LocalTime.NOON));
}

@Test
void temperaturaMayorQueMaxima() {

    assertThrows(
            TemperaturaFueraDeRangoException.class,
            () -> new LecturaSensores(
                    50,
                    60.01,
                    false,
                    LocalTime.NOON));
}

@Test
void temperaturaNaN() {

    assertThrows(
            TemperaturaFueraDeRangoException.class,
            () -> new LecturaSensores(
                    50,
                    Double.NaN,
                    false,
                    LocalTime.NOON));
}

@Test
void horaNula() {

    assertThrows(
            HoraNulaException.class,
            () -> new LecturaSensores(
                    50,
                    20,
                    false,
                    null));
}

@Test
void inicioFranjaInsolacion() {

    assertTrue(
            recomendador.enFranjaInsolacion(
                    LocalTime.of(12,0)));
}

@Test
void justoAntesDeFranja() {

    assertFalse(
            recomendador.enFranjaInsolacion(
                    LocalTime.of(11,59)));
}

@Test
void justoAntesDeFinFranja() {

    assertTrue(
            recomendador.enFranjaInsolacion(
                    LocalTime.of(15,59)));
}

@Test
void finFranja() {

    assertFalse(
            recomendador.enFranjaInsolacion(
                    LocalTime.of(16,0)));
}

@ParameterizedTest
@CsvSource({
    "10,30,false,10:00,RIEGO_INTENSO",
    "20,30,false,10:00,RIEGO_LIGERO",
    "30,15,true,10:00,NO_REGAR",
    "80,0,false,10:00,DRENAJE_EMERGENCIA",
    "50,20,false,10:00,SIN_ACCION",
    "15,30,false,13:00,RIEGO_POSPUESTO",
    "5,30,false,13:00,RIEGO_CRITICO"
})
void combinacionesRepresentativas(
        double humedad,
        double temperatura,
        boolean lluvia,
        String horaTexto,
        Recomendacion esperada) {

    Recomendacion resultado =
            recomendador.recomendar(
                    humedad,
                    temperatura,
                    lluvia,
                    LocalTime.parse(horaTexto));

    assertEquals(esperada, resultado);
}

@Test
void u2RiegoIntenso() {

    assertEquals(
            Recomendacion.RIEGO_INTENSO,
            recomendador.recomendar(
                    10,
                    30,
                    false,
                    LocalTime.of(10, 0)));
}

@Test
void u3RiegoLigero() {

    assertEquals(
            Recomendacion.RIEGO_LIGERO,
            recomendador.recomendar(
                    30,
                    30,
                    false,
                    LocalTime.of(10, 0)));
}

@Test
void u4NoRegar() {

    assertEquals(
            Recomendacion.NO_REGAR,
            recomendador.recomendar(
                    30,
                    20,
                    true,
                    LocalTime.of(10, 0)));
}

@Test
void u5DrenajeEmergencia() {

    assertEquals(
            Recomendacion.DRENAJE_EMERGENCIA,
            recomendador.recomendar(
                    80,
                    0,
                    false,
                    LocalTime.of(10, 0)));
}

@Test
void u6SinAccion() {

    assertEquals(
            Recomendacion.SIN_ACCION,
            recomendador.recomendar(
                    50,
                    20,
                    false,
                    LocalTime.of(10, 0)));
}

@Test
void u7RiegoPospuesto() {

    assertEquals(
            Recomendacion.RIEGO_POSPUESTO,
            recomendador.recomendar(
                    15,
                    30,
                    false,
                    LocalTime.of(14, 0)));
}

@Test
void u8RiegoCritico() {

    assertEquals(
            Recomendacion.RIEGO_CRITICO,
            recomendador.recomendar(
                    5,
                    30,
                    false,
                    LocalTime.of(14, 0)));
}

@Test
void riegoIntenso() {
    assertTrue(
        recomendador.esRiegoIntenso(
            new LecturaSensores(
                10,
                30,
                false,
                LocalTime.of(10,0))));
}

@Test
void riegoIntensoFalsePorHumedad() {

    LecturaSensores lectura =
            new LecturaSensores(
                    20,
                    30,
                    false,
                    LocalTime.of(10, 0));

    assertFalse(
            recomendador.esRiegoIntenso(lectura));
}

@Test
void riegoIntensoFalsePorTemperatura() {

    LecturaSensores lectura =
            new LecturaSensores(
                    10,
                    25,
                    false,
                    LocalTime.of(10, 0));

    assertFalse(
            recomendador.esRiegoIntenso(lectura));
}

@Test
void riegoIntensoFalsePorLluvia() {

    LecturaSensores lectura =
            new LecturaSensores(
                    10,
                    30,
                    true,
                    LocalTime.of(10, 0));

    assertFalse(
            recomendador.esRiegoIntenso(lectura));
}

@Test
void riegoLigeroFalsePorLluvia() {

    LecturaSensores lectura =
            new LecturaSensores(
                    30,
                    30,
                    true,
                    LocalTime.of(10, 0));

    assertFalse(
            recomendador.esRiegoLigero(lectura));
}

@Test
void riegoLigeroFalsePorTemperatura() {

    LecturaSensores lectura =
            new LecturaSensores(
                    30,
                    25,
                    false,
                    LocalTime.of(10, 0));

    assertFalse(
            recomendador.esRiegoLigero(lectura));
}

@Test
void noRegarFalsePorNoLluvia() {

    LecturaSensores lectura =
            new LecturaSensores(
                    30,
                    20,
                    false,
                    LocalTime.of(10, 0));

    assertFalse(
            recomendador.esNoRegar(lectura));
}

@Test
void drenajeFalsePorTemperatura() {

    LecturaSensores lectura =
            new LecturaSensores(
                    70,
                    5,
                    false,
                    LocalTime.of(10, 0));

    assertFalse(
            recomendador.esDrenajeEmergencia(lectura));
}

@Test
void riegoLigeroFalsePorHumedadMenorQue20() {

    LecturaSensores lectura =
            new LecturaSensores(
                    15,
                    30,
                    false,
                    LocalTime.of(10, 0));

    assertFalse(
            recomendador.esRiegoLigero(lectura));
}
}