package catalogo;

import catalogo.datos.DatosPrueba;
import catalogo.grafo.Arista;
import catalogo.modelo.ElementoCatalogo;
import catalogo.modelo.Producto;
import catalogo.modelo.TipoRelacion;
import catalogo.servicio.CatalogoException;
import catalogo.servicio.CatalogoProductos;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Casos de prueba del catálogo sin librerías externas.
 * Cada prueba parte de un catálogo nuevo con los datos de prueba.
 */
public class PruebasCatalogo {

    private static int aprobadas;
    private static final List<String> fallidas = new ArrayList<>();

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        // ---------- árbol
        prueba("insertar categoría y producto en niveles diferentes", () -> {
            CatalogoProductos c = nuevo();
            c.registrarCategoria("C3", "S9", "Parlantes");
            c.registrarProducto("S9", "P19", "Parlante Flip 6", "JBL", 499_000);
            igual(3, c.nivel("S9"), "nivel de la subcategoría");
            igual(4, c.nivel("P19"), "nivel del producto");
            igual("C3", c.padre("S9").getCodigo(), "padre de S9");
            verdadero(c.getRelaciones().contieneVertice(c.producto("P19")), "el producto nuevo es vértice del grafo");
        });

        prueba("buscar elemento existente e inexistente", () -> {
            CatalogoProductos c = nuevo();
            igual("Audífonos WH-CH720N", c.buscar("p12").getDato().getNombre(), "búsqueda sin importar mayúsculas");
            verdadero(!c.existe("P99"), "P99 no existe");
            lanza(() -> c.buscar("P99"), "buscar inexistente");
        });

        prueba("hijos de un nodo intermedio y padre de una hoja", () -> {
            CatalogoProductos c = nuevo();
            igual(List.of("S1", "S2"), codigos(c.hijos("C1")), "hijos de Computación");
            igual("S4", c.padre("P08").getCodigo(), "padre de la funda");
            verdadero(c.padre("CAT") == null, "la raíz no tiene padre");
        });

        prueba("nivel y altura", () -> {
            CatalogoProductos c = nuevo();
            igual(4, c.alturaCatalogo(), "altura del catálogo");
            igual(0, c.nivel("CAT"), "nivel de la raíz");
            igual(1, c.nivel("D2"), "nivel de un departamento");
            igual(2, c.altura("C2"), "altura del subárbol Telefonía");
            igual(0, c.altura("P01"), "altura de una hoja");
        });

        prueba("no se elimina una categoría con contenido", () -> {
            CatalogoProductos c = nuevo();
            lanza(() -> c.eliminar("S2"), "eliminar S2 con 3 productos");
            igual(34, c.getArbol().tamanio(), "el árbol no cambia");
        });

        prueba("eliminar producto quita también sus relaciones", () -> {
            CatalogoProductos c = nuevo();
            Producto galaxy = c.producto("P06");
            igual(5, c.eliminar("P06"), "relaciones eliminadas con el producto");
            igual(33, c.getArbol().tamanio(), "tamaño del árbol");
            verdadero(!c.getRelaciones().contieneVertice(galaxy), "P06 ya no es vértice");
            igual(17, c.getRelaciones().cantidadAristas(), "relaciones restantes");
            igual(1, c.grado("P08"), "la funda perdió su relación con P06");
        });

        prueba("eliminar una subcategoría vacía", () -> {
            CatalogoProductos c = nuevo();
            c.eliminar("P18");
            c.eliminar("S8");
            verdadero(c.hijos("C5").isEmpty(), "Iluminación queda vacía");
        });

        prueba("modificar conserva ubicación y relaciones", () -> {
            CatalogoProductos c = nuevo();
            c.modificarProducto("P06", "Celular Galaxy A55 5G", "Samsung", 1_699_000);
            igual("S3", c.padre("P06").getCodigo(), "sigue en Celulares");
            igual(5, c.grado("P06"), "conserva sus relaciones");
            igual("Celular Galaxy A55 5G", c.relacionDirecta("P08", "P06").getDestino().getNombre(),
                    "el grafo ve el nombre nuevo (mismo objeto)");
            lanza(() -> c.modificarProducto("P06", "X", "Y", -5), "precio negativo");
            igual(1_699_000.0, c.producto("P06").getPrecio(), "un cambio inválido no deja el producto a medias");
        });

        prueba("mover producto y subcategoría respetando niveles", () -> {
            CatalogoProductos c = nuevo();
            c.mover("P05", "S1");
            igual("S1", c.padre("P05").getCodigo(), "la base refrigerante pasa a Portátiles");
            c.mover("S5", "C2");
            igual(List.of("S3", "S4", "S5"), codigos(c.hijos("C2")), "Audífonos pasa a Telefonía");
            igual(4, c.nivel("P11"), "los productos se mueven con su subcategoría");
            lanza(() -> c.mover("P01", "C1"), "producto directamente en una categoría");
            lanza(() -> c.mover("D1", "S1"), "departamento dentro de una subcategoría");
        });

        prueba("reglas de registro en la jerarquía", () -> {
            CatalogoProductos c = nuevo();
            lanza(() -> c.registrarProducto("C1", "P50", "X", "Y", 10), "producto en una categoría");
            lanza(() -> c.registrarCategoria("S1", "Z1", "Algo"), "categoría dentro de subcategoría");
            lanza(() -> c.registrarCategoria("P01", "Z1", "Algo"), "categoría dentro de un producto");
            lanza(() -> c.registrarProducto("S1", "P01", "Repetido", "Y", 10), "código repetido");
            lanza(() -> c.registrarCategoria("X9", "Z1", "Algo"), "padre inexistente");
        });

        prueba("no se aceptan códigos vacíos ni con espacios", () -> {
            CatalogoProductos c = nuevo();
            lanza(() -> c.registrarCategoria("CAT", "", "Sin código"), "código vacío");
            lanza(() -> c.registrarCategoria("CAT", "   ", "Sin código"), "código en blanco");
            lanza(() -> c.registrarProducto("S1", "P 30", "Portátil", "Acer", 10), "código con espacio");
            igual(34, c.getArbol().tamanio(), "no se agregó nada");
        });

        prueba("recorridos del árbol", () -> {
            CatalogoProductos c = nuevo();
            var pre = c.getArbol().preorden();
            var post = c.getArbol().postorden();
            igual("CAT", pre.get(0).getDato().getCodigo(), "preorden empieza en la raíz");
            igual("CAT", post.get(post.size() - 1).getDato().getCodigo(), "postorden termina en la raíz");
            igual(List.of("CAT", "D1", "C1", "S1", "P01"), codigosNodos(pre.subList(0, 5)), "preorden baja por la primera rama");
            var niveles = c.getArbol().porNiveles();
            igual(5, niveles.size(), "cinco niveles");
            igual(18, niveles.get(4).size(), "todos los productos en el nivel 4");
        });

        // ---------- grafo
        prueba("datos mínimos del grafo", () -> {
            CatalogoProductos c = nuevo();
            verdadero(c.getRelaciones().cantidadVertices() >= 12, "al menos 12 vértices");
            verdadero(c.getRelaciones().cantidadAristas() >= 18, "al menos 18 conexiones");
        });

        prueba("crear y eliminar relación en ambos sentidos", () -> {
            CatalogoProductos c = nuevo();
            c.relacionar("P07", "P11", TipoRelacion.COMPRADO_JUNTO, 9);
            verdadero(c.relacionDirecta("P11", "P07") != null, "la relación existe desde el otro extremo");
            igual(23, c.getRelaciones().cantidadAristas(), "una relación más");
            c.eliminarRelacion("P11", "P07");
            verdadero(c.relacionDirecta("P07", "P11") == null, "desapareció en ambos sentidos");
            igual(22, c.getRelaciones().cantidadAristas(), "vuelve a 22");
            lanza(() -> c.eliminarRelacion("P07", "P11"), "eliminar relación inexistente");
        });

        prueba("relaciones inválidas", () -> {
            CatalogoProductos c = nuevo();
            lanza(() -> c.relacionar("P06", "P06", TipoRelacion.SUSTITUTO, 1), "lazo");
            lanza(() -> c.relacionar("P08", "P06", TipoRelacion.SUSTITUTO, 1), "relación repetida");
            lanza(() -> c.relacionar("P06", "S3", TipoRelacion.SUSTITUTO, 1), "con una categoría");
            lanza(() -> c.relacionar("P06", "P07", TipoRelacion.SUSTITUTO, -1), "frecuencia negativa");
        });

        prueba("vecinos, grado y conexión directa", () -> {
            CatalogoProductos c = nuevo();
            igual(5, c.grado("P06"), "grado del Galaxy");
            igual(0, c.grado("P18"), "bombillo aislado");
            verdadero(c.relacionDirecta("P06", "P08") != null, "conexión existente");
            verdadero(c.relacionDirecta("P06", "P13") == null, "conexión inexistente");
        });

        prueba("cambiar frecuencia en ambos sentidos", () -> {
            CatalogoProductos c = nuevo();
            c.modificarFrecuencia("P06", "P11", 70);
            igual(70, c.relacionDirecta("P11", "P06").getPeso(), "peso visto desde P11");
            igual("P11", c.recomendaciones("P06").get(0).getDestino().getCodigo(), "ahora es la primera recomendación");
        });

        prueba("BFS y DFS desde el mismo inicio dan órdenes diferentes", () -> {
            CatalogoProductos c = nuevo();
            List<List<Producto>> niveles = c.bfs("P06");
            igual(List.of("P07", "P08", "P09", "P10", "P11"), codigosP(niveles.get(1)), "nivel 1 = vecinos directos");
            igual(List.of("P06", "P07", "P09", "P10", "P08", "P11", "P12", "P01", "P03", "P02", "P05", "P04"),
                    codigosP(c.dfs("P06")), "orden DFS");
            List<String> ordenBfs = new ArrayList<>();
            niveles.forEach(n -> ordenBfs.addAll(codigosP(n)));
            verdadero(!ordenBfs.equals(codigosP(c.dfs("P06"))), "los órdenes son distintos");
            igual(12, ordenBfs.size(), "ambos alcanzan los mismos 12 productos");
        });

        prueba("cadena más corta y cadena inexistente", () -> {
            CatalogoProductos c = nuevo();
            igual(List.of("P05", "P01", "P12", "P11", "P06", "P08"), codigosP(c.cadenaMasCorta("P05", "P08")),
                    "cadena de 5 conexiones");
            verdadero(c.cadenaMasCorta("P05", "P14").isEmpty(), "no hay cadena entre tecnología y cocina");
            c.relacionar("P05", "P06", TipoRelacion.COMPRADO_JUNTO, 3);
            igual(List.of("P05", "P06", "P08"), codigosP(c.cadenaMasCorta("P05", "P08")), "la nueva relación acorta la cadena");
        });

        prueba("grupos de productos relacionados", () -> {
            CatalogoProductos c = nuevo();
            List<List<Producto>> grupos = c.gruposRelacionados();
            igual(3, grupos.size(), "tres grupos");
            igual(List.of(12, 5, 1), List.of(grupos.get(0).size(), grupos.get(1).size(), grupos.get(2).size()), "tamaños");
            c.relacionar("P16", "P18", TipoRelacion.COMPRADO_JUNTO, 2);
            igual(2, c.gruposRelacionados().size(), "el bombillo se une al grupo de cocina");
        });

        prueba("recomendaciones excluyen sustitutos y van por frecuencia", () -> {
            CatalogoProductos c = nuevo();
            List<Arista<Producto, TipoRelacion>> r = c.recomendaciones("P06");
            igual(List.of("P08", "P10", "P09", "P11"), r.stream().map(a -> a.getDestino().getCodigo()).toList(),
                    "orden por frecuencia sin el sustituto P07");
        });

        System.out.println();
        System.out.println("Pruebas aprobadas: " + aprobadas + " de " + (aprobadas + fallidas.size()));
        fallidas.forEach(f -> System.out.println("  FALLÓ: " + f));
        if (!fallidas.isEmpty()) System.exit(1);
    }

    // ------------------------------------------------------------------ utilidades

    private static CatalogoProductos nuevo() {
        CatalogoProductos c = new CatalogoProductos("Catálogo TecnoHogar");
        DatosPrueba.cargar(c);
        return c;
    }

    private static void prueba(String nombre, Runnable cuerpo) {
        try {
            cuerpo.run();
            aprobadas++;
            System.out.println("[OK]    " + nombre);
        } catch (AssertionError | RuntimeException e) {
            fallidas.add(nombre + " -> " + e.getMessage());
            System.out.println("[FALLA] " + nombre + " -> " + e.getMessage());
        }
    }

    private static void igual(Object esperado, Object obtenido, String que) {
        if (!esperado.equals(obtenido)) {
            throw new AssertionError(que + ": se esperaba " + esperado + " y se obtuvo " + obtenido);
        }
    }

    private static void verdadero(boolean condicion, String que) {
        if (!condicion) throw new AssertionError(que);
    }

    private static void lanza(Runnable accion, String que) {
        try {
            accion.run();
        } catch (CatalogoException e) {
            return;
        }
        throw new AssertionError(que + ": se esperaba CatalogoException");
    }

    private static List<String> codigos(List<ElementoCatalogo> elementos) {
        return elementos.stream().map(ElementoCatalogo::getCodigo).toList();
    }

    private static List<String> codigosNodos(List<catalogo.arbol.NodoArbol<ElementoCatalogo>> nodos) {
        return nodos.stream().map(n -> n.getDato().getCodigo()).toList();
    }

    private static List<String> codigosP(List<Producto> productos) {
        return productos.stream().map(Producto::getCodigo).toList();
    }
}
