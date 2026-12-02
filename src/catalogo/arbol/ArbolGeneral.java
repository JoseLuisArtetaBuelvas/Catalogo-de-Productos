package catalogo.arbol;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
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

    /**
     * Nivel de un nodo: cantidad de aristas desde la raíz.
     * La raíz está en el nivel 0; se sube por la referencia al padre.
     */
    public int nivel(NodoArbol<T> nodo) {
        int nivel = 0;
        for (NodoArbol<T> actual = nodo; !actual.esRaiz(); actual = actual.getPadre()) {
            nivel++;
        }
        return nivel;
    }

    /** Altura del árbol completo. */
    public int altura() {
        return altura(raiz);
    }

    /**
     * Altura del subárbol: aristas del camino más largo desde el nodo hasta una hoja.
     * Una hoja tiene altura 0; un nodo interno, 1 + la mayor altura de sus hijos.
     */
    public int altura(NodoArbol<T> nodo) {
        int mayor = -1;
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            mayor = Math.max(mayor, altura(hijo));
        }
        return mayor + 1;
    }

    /** Camino desde la raíz hasta el nodo, en ese orden. */
    public List<T> rutaDesdeRaiz(NodoArbol<T> nodo) {
        LinkedList<T> ruta = new LinkedList<>();
        for (NodoArbol<T> actual = nodo; actual != null; actual = actual.getPadre()) {
            ruta.addFirst(actual.getDato());
        }
        return ruta;
    }

    /**
     * Reemplaza el dato de un nodo conservando su padre y sus hijos.
     * La nueva clave debe ser la misma, para no romper las búsquedas.
     */
    public void modificar(String claveNodo, T nuevoDato) {
        NodoArbol<T> nodo = buscar(claveNodo);
        if (nodo == null) {
            throw new IllegalArgumentException("No existe el elemento " + claveNodo);
        }
        if (!clave.apply(nuevoDato).equalsIgnoreCase(clave.apply(nodo.getDato()))) {
            throw new IllegalArgumentException("El código de un elemento no se puede cambiar");
        }
        nodo.setDato(nuevoDato);
    }

    /**
     * Elimina una hoja. Política: no se elimina un nodo que tenga descendientes,
     * para no perder en silencio todo lo que cuelga de él; primero hay que vaciarlo o mover sus hijos.
     *
     * @return el dato eliminado
     */
    public T eliminar(String claveNodo) {
        NodoArbol<T> nodo = buscar(claveNodo);
        if (nodo == null) {
            throw new IllegalArgumentException("No existe el elemento " + claveNodo);
        }
        if (nodo.esRaiz()) {
            throw new IllegalArgumentException("No se puede eliminar la raíz del árbol");
        }
        if (!nodo.esHoja()) {
            throw new IllegalArgumentException(clave.apply(nodo.getDato()) + " tiene "
                    + nodo.getHijos().size() + " elemento(s) dentro; muévalos o elimínelos primero");
        }
        nodo.getPadre().quitarHijo(nodo);
        tamanio--;
        return nodo.getDato();
    }

    /**
     * Cambia de padre a un nodo junto con todo su subárbol.
     * Se impide mover un nodo dentro de sí mismo o de sus descendientes, porque formaría un ciclo.
     */
    public void mover(String claveNodo, String claveNuevoPadre) {
        NodoArbol<T> nodo = buscar(claveNodo);
        NodoArbol<T> nuevoPadre = buscar(claveNuevoPadre);
        if (nodo == null || nuevoPadre == null) {
            throw new IllegalArgumentException("No existe " + (nodo == null ? claveNodo : claveNuevoPadre));
        }
        if (nodo.esRaiz()) {
            throw new IllegalArgumentException("No se puede mover la raíz del árbol");
        }
        if (esDescendiente(nuevoPadre, nodo)) {
            throw new IllegalArgumentException("No se puede mover un elemento dentro de sí mismo o de sus descendientes");
        }
        nodo.getPadre().quitarHijo(nodo);
        nuevoPadre.agregarHijo(nodo);
    }

    // ------------------------------------------------------------------ recorridos

    /**
     * Preorden (profundidad): primero el nodo y luego, de izquierda a derecha, el subárbol de cada hijo.
     * Cada categoría aparece antes que todo su contenido.
     */
    public List<NodoArbol<T>> preorden() {
        List<NodoArbol<T>> resultado = new ArrayList<>();
        preorden(raiz, resultado);
        return resultado;
    }

    private void preorden(NodoArbol<T> nodo, List<NodoArbol<T>> resultado) {
        resultado.add(nodo);
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            preorden(hijo, resultado);
        }
    }

    /**
     * Postorden (profundidad): primero los subárboles de los hijos y al final el nodo.
     * Cada categoría aparece después de todo su contenido; la raíz queda de última.
     */
    public List<NodoArbol<T>> postorden() {
        List<NodoArbol<T>> resultado = new ArrayList<>();
        postorden(raiz, resultado);
        return resultado;
    }

    private void postorden(NodoArbol<T> nodo, List<NodoArbol<T>> resultado) {
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            postorden(hijo, resultado);
        }
        resultado.add(nodo);
    }

    /**
     * Por niveles (amplitud): usa una cola; se visita la raíz, luego todos los nodos del nivel 1,
     * luego los del nivel 2, etc. El resultado viene agrupado por nivel.
     */
    public List<List<NodoArbol<T>>> porNiveles() {
        List<List<NodoArbol<T>>> niveles = new ArrayList<>();
        Queue<NodoArbol<T>> cola = new ArrayDeque<>();
        cola.add(raiz);
        while (!cola.isEmpty()) {
            int enEsteNivel = cola.size();
            List<NodoArbol<T>> nivel = new ArrayList<>();
            for (int i = 0; i < enEsteNivel; i++) {
                NodoArbol<T> actual = cola.poll();
                nivel.add(actual);
                cola.addAll(actual.getHijos());
            }
            niveles.add(nivel);
        }
        return niveles;
    }

    // ------------------------------------------------------------------ representación

    /** Dibuja el árbol completo con ramas de texto. */
    public String dibujar(Function<T, String> formato) {
        return dibujar(raiz, formato);
    }

    /** Dibuja el subárbol que empieza en el nodo indicado. */
    public String dibujar(NodoArbol<T> desde, Function<T, String> formato) {
        StringBuilder sb = new StringBuilder(formato.apply(desde.getDato())).append('\n');
        List<NodoArbol<T>> hijos = desde.getHijos();
        for (int i = 0; i < hijos.size(); i++) {
            dibujar(hijos.get(i), "", i == hijos.size() - 1, formato, sb);
        }
        return sb.toString();
    }

    private void dibujar(NodoArbol<T> nodo, String prefijo, boolean ultimo,
                         Function<T, String> formato, StringBuilder sb) {
        sb.append(prefijo).append(ultimo ? "└── " : "├── ").append(formato.apply(nodo.getDato())).append('\n');
        String prefijoHijos = prefijo + (ultimo ? "    " : "│   ");
        List<NodoArbol<T>> hijos = nodo.getHijos();
        for (int i = 0; i < hijos.size(); i++) {
            dibujar(hijos.get(i), prefijoHijos, i == hijos.size() - 1, formato, sb);
        }
    }

    /** Verifica si posibleDescendiente está dentro del subárbol de ancestro (o es el mismo nodo). */
    public boolean esDescendiente(NodoArbol<T> posibleDescendiente, NodoArbol<T> ancestro) {
        for (NodoArbol<T> actual = posibleDescendiente; actual != null; actual = actual.getPadre()) {
            if (actual == ancestro) return true;
        }
        return false;
    }
}
