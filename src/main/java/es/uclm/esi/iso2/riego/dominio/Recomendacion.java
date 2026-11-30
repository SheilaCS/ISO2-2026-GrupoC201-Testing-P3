package es.uclm.esi.iso2.riego.dominio;

/**
 * Recomendaciones que puede dar el sistema.
 *
 * Las cinco primeras salen del enunciado. RIEGO_POSPUESTO y SIN_ACCION
 * se han anadido para los casos que el enunciado no nombra: un riego
 * aplazado por la franja de maxima insolacion y una lectura que no
 * cumple ninguna regla.
 */
public enum Recomendacion {

    RIEGO_INTENSO("Riego Intenso", true),
    RIEGO_LIGERO("Riego Ligero", true),
    NO_REGAR("No Regar", false),
    DRENAJE_EMERGENCIA("Drenaje de Emergencia", false),
    RIEGO_CRITICO("Riego Critico", true),
    RIEGO_POSPUESTO("Riego Pospuesto", false),
    SIN_ACCION("Sin Accion", false);

    private final String descripcion;
    private final boolean activaRiego;

    Recomendacion(String descripcion, boolean activaRiego) {
        this.descripcion = descripcion;
        this.activaRiego = activaRiego;
    }

    // Texto que se muestra al usuario
    public String getDescripcion() {
        return descripcion;
    }

    // true si la recomendacion pone en marcha el riego
    public boolean activaRiego() {
        return activaRiego;
    }
}
