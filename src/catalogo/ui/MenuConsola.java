package catalogo.ui;

import catalogo.arbol.NodoArbol;
import catalogo.grafo.Arista;
import catalogo.modelo.ElementoCatalogo;
import catalogo.modelo.Producto;
import catalogo.modelo.TipoRelacion;
import catalogo.servicio.CatalogoException;
import catalogo.servicio.CatalogoProductos;

import java.util.List;
import java.util.Scanner;
import java.util.StringJoiner;

/** Interacción por consola: pide datos, llama al catálogo y muestra los resultados. */
public class MenuConsola {

    private final CatalogoProductos catalogo;
    private final Scanner entrada;

    public MenuConsola(CatalogoProductos catalogo, Scanner entrada) {
        this.catalogo = catalogo;
        this.entrada = entrada;
    }

    public void iniciar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Opción: ");
            try {
                ejecutar(opcion);
            } catch (CatalogoException e) {
                System.out.println("  ✗ " + e.getMessage());
            }
        } while (opcion != 0);
        System.out.println("Hasta pronto.");
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("=============== CATÁLOGO DE PRODUCTOS ===============");
        System.out.println(" Jerarquía del catálogo (árbol)");
        System.out.println("  1. Registrar departamento, categoría o subcategoría");
        System.out.println("  2. Registrar producto en una subcategoría");
        System.out.println("  3. Ver el catálogo completo");
        System.out.println("  4. Buscar elemento por código");
        System.out.println("  5. Ver contenido directo de una categoría");
        System.out.println("  6. Consultar a qué categoría pertenece un elemento");
        System.out.println("  7. Consultar nivel y altura");
        System.out.println("  8. Recorrer el catálogo (preorden, postorden, por niveles)");
        System.out.println("  9. Modificar datos de un elemento");
        System.out.println(" 10. Mover elemento a otra categoría");
        System.out.println(" 11. Eliminar elemento del catálogo");
        System.out.println(" Relaciones entre productos (grafo)");
        System.out.println(" 12. Crear relación entre productos");
        System.out.println(" 13. Eliminar relación entre productos");
        System.out.println(" 14. Ver productos relacionados y grado");
        System.out.println(" 15. Verificar relación directa entre dos productos");
        System.out.println(" 16. Cambiar la frecuencia de una relación");
        System.out.println(" 17. Explorar relaciones por cercanía (BFS)");
        System.out.println(" 18. Explorar relaciones en profundidad (DFS)");
        System.out.println(" 19. Cadena de recomendación más corta entre dos productos");
        System.out.println(" 20. Grupos de productos relacionados");
        System.out.println(" 21. Recomendaciones de compra para un producto");
        System.out.println(" 22. Resumen del sistema");
        System.out.println("  0. Salir");
    }

    private void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrarCategoria();
            case 2 -> registrarProducto();
            case 3 -> System.out.print(catalogo.getArbol().dibujar(ElementoCatalogo::toString));
            case 4 -> buscarElemento();
            case 5 -> verContenido();
            case 6 -> verPadre();
            case 7 -> verNivelYAltura();
            case 8 -> recorrerCatalogo();
            case 9 -> modificarElemento();
            case 10 -> moverElemento();
            case 11 -> eliminarElemento();
            case 12 -> crearRelacion();
            case 13 -> eliminarRelacion();
            case 14 -> verRelacionados();
            case 15 -> verificarRelacion();
            case 16 -> cambiarFrecuencia();
            case 17 -> explorarBfs();
            case 18 -> explorarDfs();
            case 19 -> cadenaMasCorta();
            case 20 -> gruposRelacionados();
            case 21 -> recomendaciones();
            case 22 -> resumen();
            case 0 -> { }
            default -> System.out.println("  Opción no válida");
        }
    }

    // ------------------------------------------------------------------ árbol

    private void registrarCategoria() {
        String padre = leerTexto("Código de la categoría padre (CAT para un departamento): ");
        String codigo = leerTexto("Código nuevo: ");
        String nombre = leerTexto("Nombre: ");
        System.out.println("  ✓ Registrado " + catalogo.registrarCategoria(padre, codigo, nombre)
                + " en el nivel " + catalogo.nivel(codigo));
    }

    private void registrarProducto() {
        String sub = leerTexto("Código de la subcategoría: ");
        String codigo = leerTexto("Código del producto: ");
        String nombre = leerTexto("Nombre: ");
        String marca = leerTexto("Marca: ");
        double precio = leerDecimal("Precio: ");
        Producto p = catalogo.registrarProducto(sub, codigo, nombre, marca, precio);
        System.out.println("  ✓ Registrado " + p + " en " + rutaTexto(codigo));
        System.out.println("    También quedó como vértice (sin relaciones) en la red de productos.");
    }

    private void buscarElemento() {
        String codigo = leerTexto("Código a buscar: ");
        if (!catalogo.existe(codigo)) {
            System.out.println("  ✗ No existe ningún elemento con código " + codigo);
            return;
        }
        NodoArbol<ElementoCatalogo> nodo = catalogo.buscar(codigo);
        System.out.println("  Encontrado: " + nodo.getDato());
        System.out.println("  Ubicación:  " + rutaTexto(codigo));
        System.out.println("  Nivel " + catalogo.nivel(codigo) + ", " + nodo.getHijos().size() + " hijo(s) directo(s)");
    }

    private void verContenido() {
        String codigo = leerTexto("Código de la categoría: ");
        List<ElementoCatalogo> hijos = catalogo.hijos(codigo);
        if (hijos.isEmpty()) {
            System.out.println("  " + catalogo.buscar(codigo).getDato() + " no tiene elementos dentro (es una hoja)");
            return;
        }
        System.out.println("  Contenido directo de " + catalogo.buscar(codigo).getDato() + ":");
        hijos.forEach(h -> System.out.println("   - " + h));
    }

    private void verPadre() {
        String codigo = leerTexto("Código del elemento: ");
        ElementoCatalogo padre = catalogo.padre(codigo);
        System.out.println(padre == null
                ? "  " + codigo + " es la raíz: no pertenece a ninguna categoría"
                : "  " + catalogo.buscar(codigo).getDato() + " pertenece a " + padre);
    }

    private void verNivelYAltura() {
        System.out.println("  Altura del catálogo completo: " + catalogo.alturaCatalogo());
        String codigo = leerTexto("Código de un elemento (Enter para omitir): ");
        if (codigo.isEmpty()) return;
        System.out.println("  " + catalogo.buscar(codigo).getDato());
        System.out.println("  Nivel: " + catalogo.nivel(codigo) + "  (la raíz es nivel 0)");
        System.out.println("  Altura de su subárbol: " + catalogo.altura(codigo) + "  (una hoja tiene altura 0)");
    }

    private void recorrerCatalogo() {
        System.out.println("  Preorden (cada categoría antes que su contenido):");
        System.out.println("   " + codigos(catalogo.getArbol().preorden()));
        System.out.println("  Postorden (cada categoría después de su contenido):");
        System.out.println("   " + codigos(catalogo.getArbol().postorden()));
        System.out.println("  Por niveles (primero lo cercano a la raíz):");
        List<List<NodoArbol<ElementoCatalogo>>> niveles = catalogo.getArbol().porNiveles();
        for (int i = 0; i < niveles.size(); i++) {
            System.out.println("   Nivel " + i + ": " + codigos(niveles.get(i)));
        }
    }

    private void modificarElemento() {
        String codigo = leerTexto("Código del elemento: ");
        ElementoCatalogo e = catalogo.buscar(codigo).getDato();
        System.out.println("  Actual: " + e);
        if (e.esProducto()) {
            Producto p = (Producto) e;
            String nombre = leerTexto("Nuevo nombre (Enter = igual): ");
            String marca = leerTexto("Nueva marca (Enter = igual): ");
            String precio = leerTexto("Nuevo precio (Enter = igual): ");
            catalogo.modificarProducto(codigo,
                    nombre.isEmpty() ? p.getNombre() : nombre,
                    marca.isEmpty() ? p.getMarca() : marca,
                    precio.isEmpty() ? p.getPrecio() : convertirDecimal(precio));
        } else {
            catalogo.renombrar(codigo, leerTexto("Nuevo nombre: "));
        }
        System.out.println("  ✓ Ahora: " + catalogo.buscar(codigo).getDato() + " (conserva su ubicación y relaciones)");
    }

    private void moverElemento() {
        String codigo = leerTexto("Código del elemento a mover: ");
        String destino = leerTexto("Código de la nueva categoría: ");
        catalogo.mover(codigo, destino);
        System.out.println("  ✓ Nueva ubicación: " + rutaTexto(codigo));
    }

    private void eliminarElemento() {
        String codigo = leerTexto("Código del elemento a eliminar: ");
        String descripcion = catalogo.buscar(codigo).getDato().toString();
        int relaciones = catalogo.eliminar(codigo);
        System.out.println("  ✓ Eliminado " + descripcion);
        if (relaciones > 0) {
            System.out.println("    También se eliminaron sus " + relaciones + " relación(es) con otros productos.");
        }
    }

    // ------------------------------------------------------------------ grafo

    private void crearRelacion() {
        String a = leerTexto("Código del primer producto: ");
        String b = leerTexto("Código del segundo producto: ");
        TipoRelacion tipo = leerTipoRelacion();
        int frecuencia = leerEntero("Frecuencia (pedidos o comparaciones en que aparecen juntos): ");
        catalogo.relacionar(a, b, tipo, frecuencia);
        System.out.println("  ✓ Relación creada: " + catalogo.producto(a).getNombre() + " ── " + tipo
                + " (" + frecuencia + ") ── " + catalogo.producto(b).getNombre());
    }

    private void eliminarRelacion() {
        String a = leerTexto("Código del primer producto: ");
        String b = leerTexto("Código del segundo producto: ");
        catalogo.eliminarRelacion(a, b);
        System.out.println("  ✓ Relación eliminada entre " + a.toUpperCase() + " y " + b.toUpperCase());
    }

    private void verRelacionados() {
        String codigo = leerTexto("Código del producto: ");
        List<Arista<Producto, TipoRelacion>> aristas = catalogo.relacionesDe(codigo);
        System.out.println("  " + catalogo.producto(codigo) + " — grado " + aristas.size());
        if (aristas.isEmpty()) System.out.println("   (sin relaciones)");
        aristas.forEach(a -> System.out.println("   ── " + a.getRelacion() + " (" + a.getPeso() + ") ── "
                + a.getDestino().getCodigo() + " " + a.getDestino().getNombre()));
    }

    private void verificarRelacion() {
        String a = leerTexto("Código del primer producto: ");
        String b = leerTexto("Código del segundo producto: ");
        Arista<Producto, TipoRelacion> arista = catalogo.relacionDirecta(a, b);
        System.out.println(arista == null
                ? "  ✗ No hay relación directa entre " + a.toUpperCase() + " y " + b.toUpperCase()
                : "  ✓ Sí: " + a.toUpperCase() + " y " + b.toUpperCase() + " son " + arista.getRelacion()
                  + " (frecuencia " + arista.getPeso() + ")");
    }

    private void cambiarFrecuencia() {
        String a = leerTexto("Código del primer producto: ");
        String b = leerTexto("Código del segundo producto: ");
        int frecuencia = leerEntero("Nueva frecuencia: ");
        catalogo.modificarFrecuencia(a, b, frecuencia);
        System.out.println("  ✓ Frecuencia actualizada en ambos sentidos");
    }

    private void explorarBfs() {
        String codigo = leerTexto("Producto de inicio: ");
        List<List<Producto>> niveles = catalogo.bfs(codigo);
        System.out.println("  BFS desde " + catalogo.producto(codigo).getNombre() + " (cola, por distancia):");
        for (int i = 0; i < niveles.size(); i++) {
            System.out.println("   Nivel " + i + ": " + codigosProductos(niveles.get(i)));
        }
    }

    private void explorarDfs() {
        String codigo = leerTexto("Producto de inicio: ");
        System.out.println("  DFS desde " + catalogo.producto(codigo).getNombre() + " (recursivo, una rama hasta el fondo):");
        System.out.println("   " + codigosProductos(catalogo.dfs(codigo)));
    }

    private void cadenaMasCorta() {
        String a = leerTexto("Producto de origen: ");
        String b = leerTexto("Producto de destino: ");
        List<Producto> camino = catalogo.cadenaMasCorta(a, b);
        if (camino.isEmpty()) {
            System.out.println("  ✗ No existe ninguna cadena de relaciones entre " + a.toUpperCase() + " y " + b.toUpperCase()
                    + ": pertenecen a grupos distintos");
            return;
        }
        System.out.println("  Cadena de " + (camino.size() - 1) + " conexión(es):");
        for (int i = 0; i < camino.size(); i++) {
            Producto p = camino.get(i);
            String flecha = i == 0 ? "   " : "   └─ " + catalogo.getRelaciones()
                    .buscarArista(camino.get(i - 1), p).getRelacion() + " → ";
            System.out.println(flecha + p.getCodigo() + " " + p.getNombre());
        }
    }

    private void gruposRelacionados() {
        List<List<Producto>> grupos = catalogo.gruposRelacionados();
        System.out.println("  " + grupos.size() + " grupo(s) de productos relacionados:");
        for (int i = 0; i < grupos.size(); i++) {
            List<Producto> g = grupos.get(i);
            System.out.println("   Grupo " + (i + 1) + " (" + g.size() + "): " + codigosProductos(g)
                    + (g.size() == 1 ? "  ← producto sin relaciones" : ""));
        }
    }

    private void recomendaciones() {
        String codigo = leerTexto("Código del producto que el cliente va a comprar: ");
        List<Arista<Producto, TipoRelacion>> recomendadas = catalogo.recomendaciones(codigo);
        System.out.println("  Quien compra " + catalogo.producto(codigo).getNombre() + " también lleva:");
        if (recomendadas.isEmpty()) System.out.println("   (no hay recomendaciones)");
        for (Arista<Producto, TipoRelacion> a : recomendadas) {
            System.out.println("   " + a.getPeso() + " veces → " + a.getDestino() + " [" + a.getRelacion() + "]");
        }
    }

    private void resumen() {
        System.out.println("  Elementos en el catálogo: " + catalogo.getArbol().tamanio()
                + "   Altura: " + catalogo.alturaCatalogo());
        System.out.println("  Productos en la red: " + catalogo.getRelaciones().cantidadVertices()
                + "   Relaciones: " + catalogo.getRelaciones().cantidadAristas()
                + "   Grupos: " + catalogo.gruposRelacionados().size());
        System.out.println();
        System.out.print(catalogo.getArbol().dibujar(ElementoCatalogo::toString));
        System.out.println();
        System.out.println("  Lista de adyacencia:");
        for (Producto p : catalogo.getRelaciones().vertices()) {
            StringJoiner sj = new StringJoiner(", ");
            catalogo.getRelaciones().aristasDe(p).forEach(a -> sj.add(a.getDestino().getCodigo()
                    + "(" + abreviatura(a.getRelacion()) + "," + a.getPeso() + ")"));
            System.out.println("   " + p.getCodigo() + " → [" + sj + "]");
        }
        System.out.println("   CO = complementario, SU = sustituto, CJ = comprado junto");
    }

    private static String abreviatura(TipoRelacion tipo) {
        return switch (tipo) {
            case COMPLEMENTARIO -> "CO";
            case SUSTITUTO -> "SU";
            case COMPRADO_JUNTO -> "CJ";
        };
    }

    // ------------------------------------------------------------------ utilidades

    private String rutaTexto(String codigo) {
        StringJoiner sj = new StringJoiner(" > ");
        catalogo.ruta(codigo).forEach(e -> sj.add(e.getNombre()));
        return sj.toString();
    }

    private static String codigos(List<NodoArbol<ElementoCatalogo>> nodos) {
        StringJoiner sj = new StringJoiner(" ");
        nodos.forEach(n -> sj.add(n.getDato().getCodigo()));
        return sj.toString();
    }

    private static String codigosProductos(List<Producto> productos) {
        StringJoiner sj = new StringJoiner(" ");
        productos.forEach(p -> sj.add(p.getCodigo()));
        return sj.toString();
    }

    private TipoRelacion leerTipoRelacion() {
        TipoRelacion[] tipos = TipoRelacion.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println("   " + (i + 1) + ". " + tipos[i] + " (" + tipos[i].getDescripcion() + ")");
        }
        while (true) {
            int n = leerEntero("Tipo de relación: ");
            if (n >= 1 && n <= tipos.length) return tipos[n - 1];
            System.out.println("  Escriba un número entre 1 y " + tipos.length);
        }
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return entrada.hasNextLine() ? entrada.nextLine().trim() : "";
    }

    private int leerEntero(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty() && !entrada.hasNextLine()) return 0;
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("  Escriba un número entero");
            }
        }
    }

    private double leerDecimal(String mensaje) {
        while (true) {
            try {
                return convertirDecimal(leerTexto(mensaje));
            } catch (CatalogoException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private static double convertirDecimal(String texto) {
        try {
            return Double.parseDouble(texto.replace(",", ""));
        } catch (NumberFormatException e) {
            throw new CatalogoException("Escriba un número válido");
        }
    }
}
