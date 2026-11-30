package es.uclm.esi.iso2.riego.dominio;

/**
 * Se ha recibido una hora nula.
 */
public class HoraNulaException extends LecturaInvalidaException {

    public HoraNulaException() {
        super("La hora de la lectura es obligatoria.");
    }
}
