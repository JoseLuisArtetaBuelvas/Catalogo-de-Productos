package catalogo.modelo;

import java.util.Objects;

/**
 * Todo lo que puede ocupar una posición en la jerarquía del catálogo:
 * una categoría (de cualquier nivel) o un producto.
 * El código identifica al elemento y no cambia; el nombre sí puede corregirse.
 */
public abstract class ElementoCatalogo {

    private final String codigo;
    private String nombre;

    protected ElementoCatalogo(String codigo, String nombre) {
        String limpio = Objects.requireNonNull(codigo).trim().toUpperCase();
        if (limpio.isEmpty() || limpio.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("El código no puede estar vacío ni contener espacios");
        }
        this.codigo = limpio;
        setNombre(nombre);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    /** Texto corto con el tipo de elemento, para mostrar en el árbol. */
    public abstract String getTipo();

    public abstract boolean esProducto();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ElementoCatalogo otro)) return false;
        return codigo.equals(otro.codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
