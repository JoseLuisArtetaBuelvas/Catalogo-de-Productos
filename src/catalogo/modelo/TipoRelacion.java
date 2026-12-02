package catalogo.modelo;

/**
 * Significado de una conexión entre dos productos del grafo.
 * Las tres relaciones son simétricas: si A complementa a B, B complementa a A.
 */
public enum TipoRelacion {
    COMPLEMENTARIO("Complementario", "se usan juntos"),
    SUSTITUTO("Sustituto", "uno reemplaza al otro"),
    COMPRADO_JUNTO("Comprado junto", "aparecen juntos en los pedidos");

    private final String etiqueta;
    private final String descripcion;

    TipoRelacion(String etiqueta, String descripcion) {
        this.etiqueta = etiqueta;
        this.descripcion = descripcion;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /** Los sustitutos compiten con el producto, así que no se recomiendan como compra adicional. */
    public boolean sirveParaRecomendar() {
        return this != SUSTITUTO;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
