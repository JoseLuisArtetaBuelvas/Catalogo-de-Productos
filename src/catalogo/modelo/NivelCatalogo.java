package catalogo.modelo;

/**
 * Niveles de clasificación del catálogo, de la raíz hacia abajo.
 * Cada nivel solo puede contener elementos del nivel siguiente;
 * los productos se ubican únicamente dentro de una subcategoría.
 */
public enum NivelCatalogo {
    CATALOGO("Catálogo"),
    DEPARTAMENTO("Departamento"),
    CATEGORIA("Categoría"),
    SUBCATEGORIA("Subcategoría");

    private final String etiqueta;

    NivelCatalogo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Nivel que deben tener las categorías hijas, o null si el siguiente nivel son productos. */
    public NivelCatalogo siguiente() {
        return switch (this) {
            case CATALOGO -> DEPARTAMENTO;
            case DEPARTAMENTO -> CATEGORIA;
            case CATEGORIA -> SUBCATEGORIA;
            case SUBCATEGORIA -> null;
        };
    }
}
