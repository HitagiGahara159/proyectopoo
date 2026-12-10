package finanzasestudiantes;

import java.util.ArrayList;
import java.util.List;

public class GestorGenerico<T> {
    private final List<T> elementos = new ArrayList<>();

    public void agregar(T elemento) {
        elementos.add(elemento);
    }

    public List<T> obtenerTodos() {
        return elementos;
    }

    public T obtenerPorIndice(int index) {
        return elementos.get(index);
    }

    public int tamano() {
        return elementos.size();
    }

    public boolean estaVacio() {
        return elementos.isEmpty();
    }
}