package es.uclm.esi.iso2.riego.interfaz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import es.uclm.esi.iso2.riego.dominio.RecomendadorRiego;

class AplicacionInterfazTest {

    @Test
    void ejecutarRecomendacionCorrecta() {

        FakeLector lector = new FakeLector(
                "15",
                "30",
                "n",
                "10:00",
                "n"
        );

        FakeEscritor escritor = new FakeEscritor();

        AplicacionInterfaz app =
                new AplicacionInterfaz(
                        lector,
                        escritor,
                        new RecomendadorRiego());

        app.ejecutar();

        assertTrue(
                escritor.getMensajes()
                        .stream()
                        .anyMatch(
                                s -> s.contains("Riego Intenso")));
    }

    @Test
void debeRepetirCuandoNumeroEsIncorrecto() {

    FakeLector lector = new FakeLector(
            "abc",
            "15",
            "30",
            "n",
            "10:00",
            "n"
    );

    FakeEscritor escritor = new FakeEscritor();

    AplicacionInterfaz app =
            new AplicacionInterfaz(
                    lector,
                    escritor,
                    new RecomendadorRiego());

    app.ejecutar();

    assertTrue(
            escritor.getErrores()
                    .contains(
                        "Escriba un numero, por ejemplo 35 o 22,5."
                    ));
}

@Test
void debeRepetirCuandoHoraEsIncorrecta() {

    FakeLector lector = new FakeLector(
            "15",
            "30",
            "n",
            "25:00",
            "10:00",
            "n"
    );

    FakeEscritor escritor = new FakeEscritor();

    AplicacionInterfaz app =
            new AplicacionInterfaz(
                    lector,
                    escritor,
                    new RecomendadorRiego());

    app.ejecutar();

    assertFalse(escritor.getErrores().isEmpty());
}

@Test
void debeRepetirRespuestaSiNoEsSN() {

    FakeLector lector = new FakeLector(
            "15",
            "30",
            "quizas",
            "n",
            "10:00",
            "n"
    );

    FakeEscritor escritor = new FakeEscritor();

    AplicacionInterfaz app =
            new AplicacionInterfaz(
                    lector,
                    escritor,
                    new RecomendadorRiego());

    app.ejecutar();

    assertTrue(
            escritor.getErrores()
                    .contains("Responda s o n."));
}

@Test
void debeGestionarFinDeEntrada() {

    FakeLector lector = new FakeLector();

    FakeEscritor escritor = new FakeEscritor();

    AplicacionInterfaz app =
            new AplicacionInterfaz(
                    lector,
                    escritor,
                    new RecomendadorRiego());

    app.ejecutar();

    assertTrue(
            escritor.getMensajes()
                    .contains("Fin de la entrada de datos."));
}

@Test
void constructorConLectorNulo() {

    assertThrows(
            NullPointerException.class,
            () -> new AplicacionInterfaz(
                    null,
                    new FakeEscritor(),
                    new RecomendadorRiego()));
}

@Test
void constructorConEscritorNulo() {

    assertThrows(
            NullPointerException.class,
            () -> new AplicacionInterfaz(
                    new FakeLector(),
                    null,
                    new RecomendadorRiego()));
}

@Test
void constructorConRecomendadorNulo() {

    assertThrows(
            NullPointerException.class,
            () -> new AplicacionInterfaz(
                    new FakeLector(),
                    new FakeEscritor(),
                    null));
}

@Test
void admitirComaDecimal() {

    FakeLector lector = new FakeLector(
            "22,5",
            "30",
            "n",
            "10:00",
            "n"
    );

    FakeEscritor escritor = new FakeEscritor();

    AplicacionInterfaz app =
            new AplicacionInterfaz(
                    lector,
                    escritor,
                    new RecomendadorRiego());

    app.ejecutar();

    assertTrue(
            escritor.getMensajes()
                    .stream()
                    .anyMatch(
                            m -> m.contains("Recomendacion")));
}

@Test
void debeMostrarErrorCuandoDominioLanzaExcepcion() {

    FakeLector lector = new FakeLector(
            "-1",      // humedad inválida
            "20",      // temperatura
            "n",
            "10:00",
            "n"
    );

    FakeEscritor escritor = new FakeEscritor();

    AplicacionInterfaz app =
            new AplicacionInterfaz(
                    lector,
                    escritor,
                    new RecomendadorRiego());

    app.ejecutar();

    assertFalse(escritor.getErrores().isEmpty());
}

@Test
void debeCalcularMasDeUnaRecomendacion() {

    FakeLector lector = new FakeLector(
            // Primera recomendación
            "15",
            "30",
            "n",
            "10:00",
            "s",

            // Segunda recomendación
            "30",
            "30",
            "n",
            "10:00",
            "n"
    );

    FakeEscritor escritor = new FakeEscritor();

    AplicacionInterfaz app =
            new AplicacionInterfaz(
                    lector,
                    escritor,
                    new RecomendadorRiego());

    app.ejecutar();

    long recomendaciones =
            escritor.getMensajes()
                    .stream()
                    .filter(m -> m.contains("Recomendacion:"))
                    .count();

    assertEquals(2, recomendaciones);
}
}