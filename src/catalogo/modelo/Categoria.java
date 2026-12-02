package catalogo.modelo;

import java.util.Objects;

/** Agrupación del catálogo: el catálogo raíz, un departamento, una categoría o una subcategoría. */
public class Categoria extends ElementoCatalogo {

    private final NivelCatalogo nivel;

    public Categoria(String codigo, String nombre, NivelCatalogo nivel) {
        super(codigo, nombre);
        this.nivel = Objects.requireNonNull(nivel);
    }

    public NivelCatalogo getNivel() {
        return nivel;
    }

    @Override
    public String getTipo() {
        return nivel.getEtiqueta();
    }

    @Override
    public boolean esProducto() {
        return false;
    }

    @Override
    public String toString() {
        return "[" + getTipo() + "] " + super.toString();
    }
}
