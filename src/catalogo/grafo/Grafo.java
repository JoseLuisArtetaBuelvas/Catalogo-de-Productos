package catalogo.grafo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Grafo no dirigido y ponderado implementado con lista de adyacencia.
 * Cada vértice tiene su propia lista de aristas; como el grafo es no dirigido,
 * una conexión A-B se guarda dos veces: en la lista de A y en la de B.
 *
 * @param <T> tipo de los vértices (debe implementar equals y hashCode)
 * @param <R> tipo de la información de cada relación
 */
public class Grafo<T, R> {

    /** LinkedHashMap: conserva el orden de registro y así los recorridos son predecibles. */
    private final Map<T, List<Arista<T, R>>> adyacencias = new LinkedHashMap<>();
    private int cantidadAristas;

    public boolean agregarVertice(T vertice) {
        if (adyacencias.containsKey(vertice)) return false;
        adyacencias.put(vertice, new ArrayList<>());
        return true;
    }

    public boolean contieneVertice(T vertice) {
        return adyacencias.containsKey(vertice);
    }

    public Set<T> vertices() {
        return Collections.unmodifiableSet(adyacencias.keySet());
    }

    public int cantidadVertices() {
        return adyacencias.size();
    }

    public int cantidadAristas() {
        return cantidadAristas;
    }

    /**
     * Crea la conexión a-b en las dos listas.
     *
     * @throws IllegalArgumentException si falta un vértice, es un lazo o la conexión ya existe
     */
    public void agregarArista(T a, T b, R relacion, int peso) {
        validarVertice(a);
        validarVertice(b);
        if (a.equals(b)) {
            throw new IllegalArgumentException("Un elemento no se puede relacionar consigo mismo");
        }
        if (existeArista(a, b)) {
            throw new IllegalArgumentException("Ya existe una relación entre " + a + " y " + b);
        }
        if (peso < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo");
        }
        adyacencias.get(a).add(new Arista<>(b, relacion, peso));
        adyacencias.get(b).add(new Arista<>(a, relacion, peso));
        cantidadAristas++;
    }

    /** Quita la conexión a-b de las dos listas. */
    public boolean eliminarArista(T a, T b) {
        validarVertice(a);
        validarVertice(b);
        boolean quitada = adyacencias.get(a).removeIf(e -> e.getDestino().equals(b));
        adyacencias.get(b).removeIf(e -> e.getDestino().equals(a));
        if (quitada) cantidadAristas--;
        return quitada;
    }

    /** Cambia el peso de la conexión a-b en las dos listas. */
    public void modificarPeso(T a, T b, int nuevoPeso) {
        Arista<T, R> ida = buscarArista(a, b);
        Arista<T, R> vuelta = buscarArista(b, a);
        if (ida == null || vuelta == null) {
            throw new IllegalArgumentException("No existe una relación entre " + a + " y " + b);
        }
        if (nuevoPeso < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo");
        }
        ida.setPeso(nuevoPeso);
        vuelta.setPeso(nuevoPeso);
    }

    /**
     * Elimina el vértice y todas las conexiones que llegan a él desde sus vecinos,
     * para que ninguna lista quede apuntando a un vértice inexistente.
     */
    public boolean eliminarVertice(T vertice) {
        List<Arista<T, R>> propias = adyacencias.remove(vertice);
        if (propias == null) return false;
        for (Arista<T, R> arista : propias) {
            adyacencias.get(arista.getDestino()).removeIf(e -> e.getDestino().equals(vertice));
        }
        cantidadAristas -= propias.size();
        return true;
    }

    // ------------------------------------------------------------------ consultas

    public List<Arista<T, R>> aristasDe(T vertice) {
        validarVertice(vertice);
        return Collections.unmodifiableList(adyacencias.get(vertice));
    }

    public List<T> vecinos(T vertice) {
        List<T> vecinos = new ArrayList<>();
        for (Arista<T, R> arista : aristasDe(vertice)) {
            vecinos.add(arista.getDestino());
        }
        return vecinos;
    }

    /** Verifica si existe una conexión directa recorriendo la lista de a. */
    public boolean existeArista(T a, T b) {
        return buscarArista(a, b) != null;
    }

    public Arista<T, R> buscarArista(T a, T b) {
        List<Arista<T, R>> lista = adyacencias.get(a);
        if (lista == null) return null;
        for (Arista<T, R> arista : lista) {
            if (arista.getDestino().equals(b)) return arista;
        }
        return null;
    }

    /** Grado: número de conexiones del vértice (en un grafo no dirigido entrada = salida). */
    public int grado(T vertice) {
        return aristasDe(vertice).size();
    }

    private void validarVertice(T vertice) {
        if (!adyacencias.containsKey(vertice)) {
            throw new IllegalArgumentException("No existe el vértice " + vertice);
        }
    }
}
