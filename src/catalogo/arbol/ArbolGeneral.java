package catalogo.arbol;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.function.Function;

/**
 * Árbol general: cada nodo puede tener cualquier cantidad de hijos.
 * Los nodos se identifican por una clave que se obtiene del dato
 * (en el catálogo, el código del elemento).
 */
public class ArbolGeneral<T> {

    private final NodoArbol<T> raiz;
    private final Function<T, String> clave;
    private int tamanio = 1;

    public ArbolGeneral(T datoRaiz, Function<T, String> clave) {
        this.raiz = new NodoArbol<>(Objects.requireNonNull(datoRaiz));
        this.clave = Objects.requireNonNull(clave);
    }

    public NodoArbol<T> getRaiz() {
        return raiz;
    }

    public int tamanio() {
        return tamanio;
    }

    /**
     * Inserta el dato como hijo del nodo cuya clave es claveP.
     *
     * @throws IllegalArgumentException si el padre no existe o la clave ya está en el árbol
     */
    public NodoArbol<T> insertar(String claveP, T dato) {
        NodoArbol<T> padre = buscar(claveP);
        if (padre == null) {
            throw new IllegalArgumentException("No existe el elemento padre " + claveP);
        }
        if (buscar(clave.apply(dato)) != null) {
            throw new IllegalArgumentException("Ya existe un elemento con código " + clave.apply(dato));
        }
        NodoArbol<T> nuevo = new NodoArbol<>(dato);
        padre.agregarHijo(nuevo);
        tamanio++;
        return nuevo;
    }

    /**
     * Busca un nodo por su clave recorriendo el árbol en profundidad con una pila.
     *
     * @return el nodo encontrado o null si no existe
     */
    public NodoArbol<T> buscar(String claveBuscada) {
        if (claveBuscada == null) return null;
        Deque<NodoArbol<T>> pila = new ArrayDeque<>();
        pila.push(raiz);
        while (!pila.isEmpty()) {
            NodoArbol<T> actual = pila.pop();
            if (clave.apply(actual.getDato()).equalsIgnoreCase(claveBuscada.trim())) {
                return actual;
            }
            for (NodoArbol<T> hijo : actual.getHijos()) {
                pila.push(hijo);
            }
        }
        return null;
    }

    public boolean contiene(String claveBuscada) {
        return buscar(claveBuscada) != null;
    }
}
