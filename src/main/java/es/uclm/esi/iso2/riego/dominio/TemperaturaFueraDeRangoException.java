package es.uclm.esi.iso2.riego.dominio;

/**
 * La temperatura no esta dentro del rango del sensor (o no es un numero).
 */
public class TemperaturaFueraDeRangoException extends LecturaInvalidaException {

    public TemperaturaFueraDeRangoException(double temperatura) {
        super("La temperatura (" + temperatura + ") debe estar entre "
                + LecturaSensores.TEMPERATURA_MINIMA + " y "
                + LecturaSensores.TEMPERATURA_MAXIMA + " grados C.");
    }
}
