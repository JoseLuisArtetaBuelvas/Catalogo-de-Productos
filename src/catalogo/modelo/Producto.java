package catalogo.modelo;

import java.util.Locale;

/**
 * Artículo que se vende. Es una hoja del árbol del catálogo y, al mismo tiempo,
 * un vértice del grafo de relaciones entre productos.
 */
public class Producto extends ElementoCatalogo {

    private String marca;
    private double precio;

    public Producto(String codigo, String nombre, String marca, double precio) {
        super(codigo, nombre);
        setMarca(marca);
        setPrecio(precio);
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía");
        }
        this.marca = marca.trim();
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero");
        }
        this.precio = precio;
    }

    @Override
    public String getTipo() {
        return "Producto";
    }

    @Override
    public boolean esProducto() {
        return true;
    }

    @Override
    public String toString() {
        return super.toString() + " (" + marca + ", $" + String.format(Locale.US, "%,.0f", precio) + ")";
    }
}
