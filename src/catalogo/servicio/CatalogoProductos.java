package catalogo.servicio;

import catalogo.arbol.ArbolGeneral;
import catalogo.arbol.NodoArbol;
import catalogo.grafo.Arista;
import catalogo.grafo.Grafo;
import catalogo.modelo.Categoria;
import catalogo.modelo.ElementoCatalogo;
import catalogo.modelo.NivelCatalogo;
import catalogo.modelo.Producto;
import catalogo.modelo.TipoRelacion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

/**
 * Une las dos estructuras del catálogo:
 * <ul>
 *   <li>el árbol general organiza departamentos, categorías, subcategorías y productos;</li>
 *   <li>el grafo relaciona productos entre sí (complementarios, sustitutos, comprados juntos).</li>
 * </ul>
 * Cada producto es el mismo objeto en la hoja del árbol y en el vértice del grafo,
 * por eso registrar o eliminar un producto actualiza las dos estructuras.
 */
public class CatalogoProductos {

    public static final String CODIGO_RAIZ = "CAT";

    private final ArbolGeneral<ElementoCatalogo> arbol;
    private final Grafo<Producto, TipoRelacion> relaciones = new Grafo<>();

    public CatalogoProductos(String nombreCatalogo) {
        Categoria raiz = new Categoria(CODIGO_RAIZ, nombreCatalogo, NivelCatalogo.CATALOGO);
        arbol = new ArbolGeneral<>(raiz, ElementoCatalogo::getCodigo);
    }

    public ArbolGeneral<ElementoCatalogo> getArbol() {
        return arbol;
    }

    public Grafo<Producto, TipoRelacion> getRelaciones() {
        return relaciones;
    }

    // ================================================================== jerarquía (árbol)

    /** Registra una categoría dentro de otra; su nivel es el siguiente al del padre. */
    public Categoria registrarCategoria(String codigoPadre, String codigo, String nombre) {
        Categoria padre = categoria(codigoPadre);
        NivelCatalogo nivel = padre.getNivel().siguiente();
        if (nivel == null) {
            throw new CatalogoException(padre.getCodigo() + " es una subcategoría: dentro de ella solo van productos");
        }
        Categoria nueva = ejecutar(() -> new Categoria(codigo, nombre, nivel));
        ejecutar(() -> arbol.insertar(codigoPadre, nueva));
        return nueva;
    }

    /** Registra un producto en una subcategoría y lo agrega como vértice de la red de relaciones. */
    public Producto registrarProducto(String codigoSubcategoria, String codigo, String nombre,
                                      String marca, double precio) {
        Categoria padre = categoria(codigoSubcategoria);
        if (padre.getNivel() != NivelCatalogo.SUBCATEGORIA) {
            throw new CatalogoException("Los productos se registran dentro de una subcategoría; "
                    + padre.getCodigo() + " es " + padre.getTipo());
        }
        Producto producto = ejecutar(() -> new Producto(codigo, nombre, marca, precio));
        ejecutar(() -> arbol.insertar(codigoSubcategoria, producto));
        relaciones.agregarVertice(producto);
        return producto;
    }

    public NodoArbol<ElementoCatalogo> buscar(String codigo) {
        NodoArbol<ElementoCatalogo> nodo = arbol.buscar(codigo);
        if (nodo == null) {
            throw new CatalogoException("No existe ningún elemento con código " + codigo);
        }
        return nodo;
    }

    public boolean existe(String codigo) {
        return arbol.contiene(codigo);
    }

    public Producto producto(String codigo) {
        ElementoCatalogo elemento = buscar(codigo).getDato();
        if (!elemento.esProducto()) {
            throw new CatalogoException(codigo + " no es un producto, es " + elemento.getTipo());
        }
        return (Producto) elemento;
    }

    public Categoria categoria(String codigo) {
        ElementoCatalogo elemento = buscar(codigo).getDato();
        if (elemento.esProducto()) {
            throw new CatalogoException(codigo + " es un producto, no una categoría");
        }
        return (Categoria) elemento;
    }

    public List<ElementoCatalogo> hijos(String codigo) {
        List<ElementoCatalogo> hijos = new ArrayList<>();
        for (NodoArbol<ElementoCatalogo> hijo : buscar(codigo).getHijos()) {
            hijos.add(hijo.getDato());
        }
        return hijos;
    }

    /** Categoría a la que pertenece directamente el elemento, o null si es la raíz. */
    public ElementoCatalogo padre(String codigo) {
        NodoArbol<ElementoCatalogo> padre = buscar(codigo).getPadre();
        return padre == null ? null : padre.getDato();
    }

    public int nivel(String codigo) {
        return arbol.nivel(buscar(codigo));
    }

    public int altura(String codigo) {
        return arbol.altura(buscar(codigo));
    }

    public int alturaCatalogo() {
        return arbol.altura();
    }

    public List<ElementoCatalogo> ruta(String codigo) {
        return arbol.rutaDesdeRaiz(buscar(codigo));
    }

    /**
     * Cambia el nombre de cualquier elemento. Se modifica el mismo objeto, así que el árbol
     * conserva sus relaciones padre-hijo y el grafo sus conexiones.
     */
    public void renombrar(String codigo, String nuevoNombre) {
        ElementoCatalogo elemento = buscar(codigo).getDato();
        ejecutar(() -> { elemento.setNombre(nuevoNombre); return null; });
    }

    public void modificarProducto(String codigo, String nombre, String marca, double precio) {
        Producto producto = producto(codigo);
        ejecutar(() -> {
            // se valida todo antes de cambiar algo, para no dejar el producto a medias
            new Producto(codigo, nombre, marca, precio);
            producto.setNombre(nombre);
            producto.setMarca(marca);
            producto.setPrecio(precio);
            return null;
        });
    }

    /**
     * Mueve un elemento (con todo su contenido) a otra categoría.
     * El nuevo padre debe ser del nivel que corresponde: un producto va a una subcategoría,
     * una subcategoría a una categoría, etc.
     */
    public void mover(String codigo, String codigoNuevoPadre) {
        ElementoCatalogo elemento = buscar(codigo).getDato();
        Categoria nuevoPadre = categoria(codigoNuevoPadre);
        boolean nivelCorrecto = elemento.esProducto()
                ? nuevoPadre.getNivel() == NivelCatalogo.SUBCATEGORIA
                : nuevoPadre.getNivel().siguiente() == ((Categoria) elemento).getNivel();
        if (!nivelCorrecto) {
            throw new CatalogoException("Un elemento de tipo " + elemento.getTipo()
                    + " no puede quedar dentro de un(a) " + nuevoPadre.getTipo());
        }
        ejecutar(() -> { arbol.mover(codigo, codigoNuevoPadre); return null; });
    }

    /**
     * Elimina un elemento según la política del árbol: solo si no tiene contenido.
     * Si es un producto, también se elimina su vértice y todas sus relaciones del grafo.
     *
     * @return cantidad de relaciones que se eliminaron junto con el producto
     */
    public int eliminar(String codigo) {
        ElementoCatalogo elemento = ejecutar(() -> arbol.eliminar(codigo));
        if (!elemento.esProducto()) {
            return 0;
        }
        Producto producto = (Producto) elemento;
        int relacionesQuitadas = relaciones.grado(producto);
        relaciones.eliminarVertice(producto);
        return relacionesQuitadas;
    }

    // ================================================================== relaciones (grafo)

    public void relacionar(String codigoA, String codigoB, TipoRelacion tipo, int frecuencia) {
        Producto a = producto(codigoA);
        Producto b = producto(codigoB);
        ejecutar(() -> { relaciones.agregarArista(a, b, tipo, frecuencia); return null; });
    }

    public void eliminarRelacion(String codigoA, String codigoB) {
        if (!relaciones.eliminarArista(producto(codigoA), producto(codigoB))) {
            throw new CatalogoException("No existe una relación entre " + codigoA + " y " + codigoB);
        }
    }

    public void modificarFrecuencia(String codigoA, String codigoB, int frecuencia) {
        Producto a = producto(codigoA);
        Producto b = producto(codigoB);
        ejecutar(() -> { relaciones.modificarPeso(a, b, frecuencia); return null; });
    }

    public List<Arista<Producto, TipoRelacion>> relacionesDe(String codigo) {
        return relaciones.aristasDe(producto(codigo));
    }

    public Arista<Producto, TipoRelacion> relacionDirecta(String codigoA, String codigoB) {
        return relaciones.buscarArista(producto(codigoA), producto(codigoB));
    }

    public int grado(String codigo) {
        return relaciones.grado(producto(codigo));
    }

    public List<List<Producto>> bfs(String codigo) {
        return relaciones.bfsPorNiveles(producto(codigo));
    }

    public List<Producto> dfs(String codigo) {
        return relaciones.dfs(producto(codigo));
    }

    /** Cadena de relaciones más corta (en saltos) entre dos productos; vacía si no hay ninguna. */
    public List<Producto> cadenaMasCorta(String codigoOrigen, String codigoDestino) {
        return relaciones.caminoMasCorto(producto(codigoOrigen), producto(codigoDestino));
    }

    /** Grupos de productos relacionados entre sí, de mayor a menor tamaño. */
    public List<List<Producto>> gruposRelacionados() {
        List<List<Producto>> grupos = relaciones.componentesConexos();
        grupos.sort(Comparator.comparingInt((List<Producto> g) -> g.size()).reversed());
        return grupos;
    }

    /**
     * Recomendaciones de compra adicional: vecinos directos complementarios o comprados juntos,
     * ordenados por frecuencia (los sustitutos se excluyen porque competirían con la compra).
     */
    public List<Arista<Producto, TipoRelacion>> recomendaciones(String codigo) {
        List<Arista<Producto, TipoRelacion>> recomendadas = new ArrayList<>();
        for (Arista<Producto, TipoRelacion> arista : relacionesDe(codigo)) {
            if (arista.getRelacion().sirveParaRecomendar()) {
                recomendadas.add(arista);
            }
        }
        recomendadas.sort(Comparator.comparingInt((Arista<Producto, TipoRelacion> a) -> a.getPeso()).reversed());
        return recomendadas;
    }

    // ================================================================== utilidades

    /** Ejecuta una operación de las estructuras y traduce sus errores a mensajes del catálogo. */
    private static <V> V ejecutar(Supplier<V> operacion) {
        try {
            return operacion.get();
        } catch (IllegalArgumentException e) {
            throw new CatalogoException(e.getMessage());
        }
    }
}
