package es.uclm.esi.iso2.riego.dominio;

import java.time.LocalTime;

/**
 * Datos de entrada de una recomendacion: humedad del suelo, temperatura
 * ambiente, prevision de lluvia y hora del dia.
 *
 * Es inmutable y valida sus datos al construirse, de modo que una
 * LecturaSensores existente siempre es correcta.
 */
public final class LecturaSensores {

    // Rango valido de la humedad del suelo (%)
    public static final double HUMEDAD_MINIMA = 0.0;
    public static final double HUMEDAD_MAXIMA = 100.0;

    // Rango valido de la temperatura ambiente (grados C), el de un sensor
    // de invernadero habitual
    public static final double TEMPERATURA_MINIMA = -50.0;
    public static final double TEMPERATURA_MAXIMA = 60.0;

    private final double humedad;
    private final double temperatura;
    private final boolean lluviaPrevista;
    private final LocalTime hora;

    // Lanza HumedadFueraDeRangoException, TemperaturaFueraDeRangoException
    // u HoraNulaException si algun dato no es valido
    public LecturaSensores(double humedad, double temperatura,
                           boolean lluviaPrevista, LocalTime hora) {

        if (Double.isNaN(humedad)
                || humedad < HUMEDAD_MINIMA
                || humedad > HUMEDAD_MAXIMA) {
            throw new HumedadFueraDeRangoException(humedad);
        }

        if (Double.isNaN(temperatura)
                || temperatura < TEMPERATURA_MINIMA
                || temperatura > TEMPERATURA_MAXIMA) {
            throw new TemperaturaFueraDeRangoException(temperatura);
        }

        if (hora == null) {
            throw new HoraNulaException();
        }

        this.humedad = humedad;
        this.temperatura = temperatura;
        this.lluviaPrevista = lluviaPrevista;
        this.hora = hora;
    }

    public double getHumedad() {
        return humedad;
    }

    public double getTemperatura() {
        return temperatura;
    }

    // true si hay prevision de lluvia en las proximas 24 horas
    public boolean isLluviaPrevista() {
        return lluviaPrevista;
    }

    public LocalTime getHora() {
        return hora;
    }
}
