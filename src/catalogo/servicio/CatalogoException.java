package catalogo.servicio;

/** Error de una regla del catálogo; el menú muestra su mensaje al usuario. */
public class CatalogoException extends RuntimeException {

    public CatalogoException(String mensaje) {
        super(mensaje);
    }
}
