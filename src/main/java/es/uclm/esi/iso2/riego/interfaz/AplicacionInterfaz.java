package es.uclm.esi.iso2.riego.interfaz;

import es.uclm.esi.iso2.riego.dominio.LecturaInvalidaException;
import es.uclm.esi.iso2.riego.dominio.Recomendacion;
import es.uclm.esi.iso2.riego.dominio.RecomendadorRiego;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Objects;

/**
 * Flujo de la aplicacion de linea de comandos: pide la humedad, la
 * temperatura, la prevision de lluvia y la hora, obtiene la recomendacion
 * y la muestra.
 *
 * Solo usa las interfaces de lectura y escritura, y el dominio no sabe
 * nada de la interfaz.
 */
public class AplicacionInterfaz {

    // Formato de la hora que escribe el usuario (STRICT rechaza 24:00 o 9:75)
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter
            .ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private static final String FORMATO_HORA_TEXTO = "HH:mm";

    private final ILectorDatos lector;
    private final IEscritorPantalla escritor;
    private final RecomendadorRiego recomendador;

    public AplicacionInterfaz(ILectorDatos lector,
                             IEscritorPantalla escritor,
                             RecomendadorRiego recomendador) {
        this.lector = Objects.requireNonNull(lector);
        this.escritor = Objects.requireNonNull(escritor);
        this.recomendador = Objects.requireNonNull(recomendador);
    }

    // Da recomendaciones hasta que el usuario diga que no o se acabe la entrada
    public void ejecutar() {

        escritor.mostrar("Recomendacion del ciclo de riego del invernadero");

        try {
            boolean otra;

            do {
                calcularUnaRecomendacion();
                otra = preguntarSiNo("Calcular otra recomendacion? (s/n)");
            } while (otra);

        } catch (FinDeEntradaException e) {
            escritor.mostrar("Fin de la entrada de datos.");
        }

        escritor.mostrar("Hasta pronto.");
    }

    private void calcularUnaRecomendacion() {

        double humedad = pedirNumero("Humedad del suelo (%):");
        double temperatura = pedirNumero("Temperatura ambiente (grados C):");
        boolean lluvia = preguntarSiNo(
                "Hay prevision de lluvia en las proximas 24 horas? (s/n)");
        LocalTime hora = pedirHora("Hora (" + FORMATO_HORA_TEXTO + "):");

        try {
            Recomendacion recomendacion =
                    recomendador.recomendar(humedad, temperatura, lluvia, hora);
            escritor.mostrar("Recomendacion: "
                    + recomendacion.getDescripcion());

        } catch (LecturaInvalidaException e) {
            escritor.mostrarError(e.getMessage());
        }
    }

    // Repite la pregunta hasta recibir un numero. Admite coma o punto decimal
    private double pedirNumero(String pregunta) {

        while (true) {
            escritor.mostrar(pregunta);

            String texto = lector.leerLinea().trim().replace(',', '.');

            try {
                return Double.parseDouble(texto);

            } catch (NumberFormatException e) {
                escritor.mostrarError("Escriba un numero, por ejemplo 35 o 22,5.");
            }
        }
    }

    // Repite la pregunta hasta que la hora tiene el formato correcto
    private LocalTime pedirHora(String pregunta) {

        while (true) {
            escritor.mostrar(pregunta);

            try {
                return LocalTime.parse(lector.leerLinea().trim(), FORMATO_HORA);

            } catch (DateTimeParseException e) {
                escritor.mostrarError("Hora incorrecta. Use el formato "
                        + FORMATO_HORA_TEXTO + " (de 00:00 a 23:59).");
            }
        }
    }

    // Repite la pregunta hasta recibir s o n
    private boolean preguntarSiNo(String pregunta) {

        while (true) {
            escritor.mostrar(pregunta);

            String respuesta = lector.leerLinea().trim();

            if (respuesta.equalsIgnoreCase("s")) {
                return true;
            }

            if (respuesta.equalsIgnoreCase("n")) {
                return false;
            }

            escritor.mostrarError("Responda s o n.");
        }
    }
}
