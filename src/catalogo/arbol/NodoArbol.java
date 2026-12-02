package catalogo.arbol;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Nodo de un árbol general: guarda un dato, la referencia a su padre
 * y la lista de sus hijos directos (sin límite de cantidad).
 */
public class NodoArbol<T> {

    private T dato;
    private NodoArbol<T> padre;
    private final List<NodoArbol<T>> hijos = new ArrayList<>();

    public NodoArbol(T dato) {
        this.dato = dato;
    }

    public T getDato() {
        return dato;
    }

    /** Cambia el dato sin tocar las referencias a padre e hijos. */
    void setDato(T dato) {
        this.dato = dato;
    }

    public NodoArbol<T> getPadre() {
        return padre;
    }

    /** Vista de solo lectura: los hijos solo se agregan o quitan desde el árbol. */
    public List<NodoArbol<T>> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    void agregarHijo(NodoArbol<T> hijo) {
        hijo.padre = this;
        hijos.add(hijo);
    }

    void quitarHijo(NodoArbol<T> hijo) {
        if (hijos.remove(hijo)) {
            hijo.padre = null;
        }
    }

    public boolean esRaiz() {
        return padre == null;
    }

    public boolean esHoja() {
        return hijos.isEmpty();
    }

    @Override
    public String toString() {
        return String.valueOf(dato);
    }
}
