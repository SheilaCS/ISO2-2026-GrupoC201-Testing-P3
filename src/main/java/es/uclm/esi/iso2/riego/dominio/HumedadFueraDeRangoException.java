package es.uclm.esi.iso2.riego.dominio;

/**
 * La humedad del suelo no esta entre 0 % y 100 % (o no es un numero).
 */
public class HumedadFueraDeRangoException extends LecturaInvalidaException {

    public HumedadFueraDeRangoException(double humedad) {
        super("La humedad del suelo (" + humedad + ") debe estar entre "
                + LecturaSensores.HUMEDAD_MINIMA + " y "
                + LecturaSensores.HUMEDAD_MAXIMA + " %.");
    }
}
