package es.uclm.esi.iso2.riego.interfaz;

import es.uclm.esi.iso2.riego.dominio.RecomendadorRiego;

/**
 * Punto de entrada de la aplicacion de linea de comandos.
 */
public class Main {

    public static void main(String[] args) {

        new AplicacionInterfaz(
                new LectorInterfaz(System.in),
                new EscritorInterfaz(System.out),
                new RecomendadorRiego()).ejecutar();
    }
}
