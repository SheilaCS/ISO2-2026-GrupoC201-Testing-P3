package es.uclm.esi.iso2.riego.interfaz;

import java.util.ArrayList;
import java.util.List;

public class FakeEscritor implements IEscritorPantalla {

    private final List<String> mensajes = new ArrayList<>();
    private final List<String> errores = new ArrayList<>();

    @Override
    public void mostrar(String texto) {
        mensajes.add(texto);
    }

    @Override
    public void mostrarError(String texto) {
        errores.add(texto);
    }

    public List<String> getMensajes() {
        return mensajes;
    }

    public List<String> getErrores() {
        return errores;
    }
}