package es.uclm.esi.iso2.riego.interfaz;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class EscritorInterfazTest {

    @Test
    void mostrarTexto() {

        ByteArrayOutputStream salida =
                new ByteArrayOutputStream();

        EscritorInterfaz escritor =
                new EscritorInterfaz(
                        new PrintStream(salida));

        escritor.mostrar("Hola");

        assertTrue(
                salida.toString().contains("Hola"));
    }

    @Test
    void mostrarError() {

        ByteArrayOutputStream salida =
                new ByteArrayOutputStream();

        EscritorInterfaz escritor =
                new EscritorInterfaz(
                        new PrintStream(salida));

        escritor.mostrarError("Fallo");

        assertTrue(
                salida.toString()
                        .contains("Error: Fallo"));
    }
}