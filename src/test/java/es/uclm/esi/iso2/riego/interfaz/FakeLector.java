package es.uclm.esi.iso2.riego.interfaz;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FakeLector implements ILectorDatos {

    private final List<String> entradas;
    private int indice = 0;

    public FakeLector(String... entradas) {
        this.entradas = new ArrayList<>(Arrays.asList(entradas));
    }

    @Override
    public String leerLinea() {

        if (indice >= entradas.size()) {
            throw new FinDeEntradaException();
        }

        return entradas.get(indice++);
    }
}
