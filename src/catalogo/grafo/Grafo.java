package catalogo.grafo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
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

    // ------------------------------------------------------------------ recorridos

    /**
     * Recorrido en amplitud (BFS). Usa una cola: primero salen los vecinos directos del inicio
     * (nivel 1), luego los vecinos de esos vecinos (nivel 2), y así sucesivamente.
     * El conjunto de visitados evita volver a encolar un vértice alcanzado por otro camino.
     *
     * @return los vértices agrupados por su distancia (en saltos) al inicio
     */
    public List<List<T>> bfsPorNiveles(T inicio) {
        validarVertice(inicio);
        List<List<T>> niveles = new ArrayList<>();
        Set<T> visitados = new HashSet<>();
        Queue<T> cola = new ArrayDeque<>();
        visitados.add(inicio);
        cola.add(inicio);
        while (!cola.isEmpty()) {
            int enEsteNivel = cola.size();
            List<T> nivel = new ArrayList<>();
            for (int i = 0; i < enEsteNivel; i++) {
                T actual = cola.poll();
                nivel.add(actual);
                for (Arista<T, R> arista : adyacencias.get(actual)) {
                    if (visitados.add(arista.getDestino())) {
                        cola.add(arista.getDestino());
                    }
                }
            }
            niveles.add(nivel);
        }
        return niveles;
    }

    /** Orden de visita del BFS en una sola lista. */
    public List<T> bfs(T inicio) {
        List<T> orden = new ArrayList<>();
        for (List<T> nivel : bfsPorNiveles(inicio)) {
            orden.addAll(nivel);
        }
        return orden;
    }

    /**
     * Recorrido en profundidad (DFS) recursivo. Desde cada vértice se sigue al primer vecino
     * no visitado y se continúa desde él tan lejos como se pueda; solo cuando un vértice ya no
     * tiene vecinos sin visitar se regresa (la pila de llamadas hace de pila) y se prueba el siguiente.
     */
    public List<T> dfs(T inicio) {
        validarVertice(inicio);
        List<T> orden = new ArrayList<>();
        dfs(inicio, new HashSet<>(), orden);
        return orden;
    }

    private void dfs(T actual, Set<T> visitados, List<T> orden) {
        visitados.add(actual);
        orden.add(actual);
        for (Arista<T, R> arista : adyacencias.get(actual)) {
            if (!visitados.contains(arista.getDestino())) {
                dfs(arista.getDestino(), visitados, orden);
            }
        }
    }

    // ------------------------------------------------------------------ problemas sobre el grafo

    /**
     * Camino con la menor cantidad de conexiones entre origen y destino.
     * Es un BFS que además guarda, para cada vértice descubierto, desde qué vértice se llegó
     * (su predecesor). Como BFS descubre los vértices en orden de distancia, la primera vez que
     * aparece el destino se llegó por un camino mínimo; se reconstruye siguiendo los predecesores.
     *
     * @return la lista de vértices del camino (origen ... destino) o una lista vacía si no hay camino
     */
    public List<T> caminoMasCorto(T origen, T destino) {
        validarVertice(origen);
        validarVertice(destino);
        Map<T, T> predecesor = new HashMap<>();
        Set<T> visitados = new HashSet<>();
        Queue<T> cola = new ArrayDeque<>();
        visitados.add(origen);
        cola.add(origen);
        while (!cola.isEmpty()) {
            T actual = cola.poll();
            if (actual.equals(destino)) {
                LinkedList<T> camino = new LinkedList<>();
                for (T paso = destino; paso != null; paso = predecesor.get(paso)) {
                    camino.addFirst(paso);
                }
                return camino;
            }
            for (Arista<T, R> arista : adyacencias.get(actual)) {
                if (visitados.add(arista.getDestino())) {
                    predecesor.put(arista.getDestino(), actual);
                    cola.add(arista.getDestino());
                }
            }
        }
        return new ArrayList<>();
    }

    public boolean existeCamino(T origen, T destino) {
        return !caminoMasCorto(origen, destino).isEmpty();
    }

    /**
     * Componentes conexos: grupos de vértices entre los que existe algún camino.
     * Se lanza un DFS desde cada vértice que todavía no pertenece a ningún grupo;
     * todo lo que ese DFS alcanza forma un componente.
     */
    public List<List<T>> componentesConexos() {
        List<List<T>> componentes = new ArrayList<>();
        Set<T> visitados = new HashSet<>();
        for (T vertice : adyacencias.keySet()) {
            if (!visitados.contains(vertice)) {
                List<T> componente = new ArrayList<>();
                dfs(vertice, visitados, componente);
                componentes.add(componente);
            }
        }
        return componentes;
    }

    private void validarVertice(T vertice) {
        if (!adyacencias.containsKey(vertice)) {
            throw new IllegalArgumentException("No existe el vértice " + vertice);
        }
    }
}
