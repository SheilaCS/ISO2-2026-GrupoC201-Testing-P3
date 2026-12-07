package es.uclm.esi.iso2.riego.dominio;

/**
 * Error base cuando los datos de una lectura de sensores no son validos.
 * Es una excepcion no comprobada: se produce por datos incorrectos.
 */
public class LecturaInvalidaException extends RuntimeException {

    public LecturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
