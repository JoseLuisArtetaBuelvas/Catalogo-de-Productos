package catalogo.grafo;

/**
 * Conexión que sale de un vértice hacia {@code destino}.
 * Además del destino guarda el tipo de relación y un peso
 * (en el catálogo, la cantidad de pedidos en que aparecieron juntos).
 *
 * @param <T> tipo de los vértices
 * @param <R> tipo de la información de la relación
 */
public class Arista<T, R> {

    private final T destino;
    private final R relacion;
    private int peso;

    public Arista(T destino, R relacion, int peso) {
        this.destino = destino;
        this.relacion = relacion;
        this.peso = peso;
    }

    public T getDestino() {
        return destino;
    }

    public R getRelacion() {
        return relacion;
    }

    public int getPeso() {
        return peso;
    }

    void setPeso(int peso) {
        this.peso = peso;
    }

    @Override
    public String toString() {
        return destino + " [" + relacion + ", peso " + peso + "]";
    }
}
