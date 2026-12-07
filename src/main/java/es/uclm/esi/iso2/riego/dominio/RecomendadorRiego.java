package es.uclm.esi.iso2.riego.dominio;

import java.time.LocalTime;

/**
 * Genera la recomendacion de riego para una lectura de los sensores.
 *
 * Se trabaja en dos pasos:
 *  1. Recomendacion base, con las cuatro primeras reglas del enunciado.
 *     Las cuatro son excluyentes entre si, asi que el orden en que se
 *     comprueban no cambia el resultado. Si no se cumple ninguna, la
 *     recomendacion es SIN_ACCION.
 *  2. Franja de maxima insolacion [12:00, 16:00). Si la recomendacion base
 *     activa el riego, se pospone (RIEGO_POSPUESTO), salvo que la humedad
 *     sea inferior al 10 %, en cuyo caso se activa RIEGO_CRITICO. Las
 *     recomendaciones que no son riego (No Regar, Drenaje, Sin Accion) no
 *     cambian.
 *
 * Cada regla esta en su propio metodo para poder probarla por separado.
 */
public final class RecomendadorRiego {

    // Umbrales de humedad del suelo (%)
    public static final double HUMEDAD_CRITICA = 10.0;
    public static final double HUMEDAD_MUY_BAJA = 20.0;
    public static final double HUMEDAD_BAJA = 40.0;
    public static final double HUMEDAD_ALTA = 60.0;

    // Umbrales de temperatura (grados C)
    public static final double TEMPERATURA_CALOR = 25.0;
    public static final double TEMPERATURA_HELADA = 5.0;

    // Franja de maxima insolacion: incluye las 12:00 y excluye las 16:00
    public static final LocalTime INICIO_INSOLACION = LocalTime.of(12, 0);
    public static final LocalTime FIN_INSOLACION = LocalTime.of(16, 0);

    // Recomendacion a partir de los datos sueltos. Lanza las excepciones de
    // LecturaSensores si algun dato no es valido
    public Recomendacion recomendar(double humedad, double temperatura,
                                    boolean lluviaPrevista, LocalTime hora) {
        return recomendar(
                new LecturaSensores(humedad, temperatura, lluviaPrevista, hora));
    }

    // Recomendacion para una lectura ya validada
    public Recomendacion recomendar(LecturaSensores lectura) {

        if (lectura == null) {
            throw new LecturaInvalidaException(
                    "La lectura de los sensores no puede ser nula.");
        }

        Recomendacion base = recomendacionBase(lectura);

        if (base.activaRiego() && enFranjaInsolacion(lectura.getHora())) {

            if (lectura.getHumedad() < HUMEDAD_CRITICA) {
                return Recomendacion.RIEGO_CRITICO;
            }

            return Recomendacion.RIEGO_POSPUESTO;
        }

        return base;
    }

    // Paso 1: reglas que no dependen de la hora
    Recomendacion recomendacionBase(LecturaSensores lectura) {

        if (esRiegoIntenso(lectura)) {
            return Recomendacion.RIEGO_INTENSO;
        }

        if (esRiegoLigero(lectura)) {
            return Recomendacion.RIEGO_LIGERO;
        }

        if (esNoRegar(lectura)) {
            return Recomendacion.NO_REGAR;
        }

        if (esDrenajeEmergencia(lectura)) {
            return Recomendacion.DRENAJE_EMERGENCIA;
        }

        return Recomendacion.SIN_ACCION;
    }

    // Regla 1: humedad < 20 %, temperatura > 25 C y sin lluvia prevista
    boolean esRiegoIntenso(LecturaSensores lectura) {
        return lectura.getHumedad() < HUMEDAD_MUY_BAJA
                && lectura.getTemperatura() > TEMPERATURA_CALOR
                && !lectura.isLluviaPrevista();
    }

    // Regla 2: 20 % <= humedad <= 40 %, temperatura > 25 C y sin lluvia
    boolean esRiegoLigero(LecturaSensores lectura) {
        return lectura.getHumedad() >= HUMEDAD_MUY_BAJA
                && lectura.getHumedad() <= HUMEDAD_BAJA
                && lectura.getTemperatura() > TEMPERATURA_CALOR
                && !lectura.isLluviaPrevista();
    }

    // Regla 3: humedad < 40 % y lluvia prevista
    boolean esNoRegar(LecturaSensores lectura) {
        return lectura.getHumedad() < HUMEDAD_BAJA
                && lectura.isLluviaPrevista();
    }

    // Regla 4: humedad > 60 % y temperatura < 5 C
    boolean esDrenajeEmergencia(LecturaSensores lectura) {
        return lectura.getHumedad() > HUMEDAD_ALTA
                && lectura.getTemperatura() < TEMPERATURA_HELADA;
    }

    // Regla 5 (franja): de 12:00 incluidas a 16:00 sin incluir
    boolean enFranjaInsolacion(LocalTime hora) {
        return !hora.isBefore(INICIO_INSOLACION)
                && hora.isBefore(FIN_INSOLACION);
    }
}
