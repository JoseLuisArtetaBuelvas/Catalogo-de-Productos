package catalogo.datos;

import catalogo.servicio.CatalogoProductos;

import static catalogo.modelo.TipoRelacion.COMPLEMENTARIO;
import static catalogo.modelo.TipoRelacion.COMPRADO_JUNTO;
import static catalogo.modelo.TipoRelacion.SUSTITUTO;

/**
 * Datos de prueba del catálogo de la tienda TecnoHogar.
 * Árbol: 1 catálogo, 2 departamentos, 5 categorías, 8 subcategorías y 18 productos (34 nodos, altura 4).
 * Grafo: 18 productos y 22 relaciones; P18 queda sin relaciones (vértice aislado).
 */
public final class DatosPrueba {

    private DatosPrueba() {
    }

    public static void cargar(CatalogoProductos c) {
        cargarJerarquia(c);
        cargarRelaciones(c);
    }

    private static void cargarJerarquia(CatalogoProductos c) {
        // Nivel 1: departamentos
        c.registrarCategoria("CAT", "D1", "Tecnología");
        c.registrarCategoria("CAT", "D2", "Hogar");

        // Nivel 2: categorías
        c.registrarCategoria("D1", "C1", "Computación");
        c.registrarCategoria("D1", "C2", "Telefonía");
        c.registrarCategoria("D1", "C3", "Audio");
        c.registrarCategoria("D2", "C4", "Cocina");
        c.registrarCategoria("D2", "C5", "Iluminación");

        // Nivel 3: subcategorías
        c.registrarCategoria("C1", "S1", "Portátiles");
        c.registrarCategoria("C1", "S2", "Periféricos");
        c.registrarCategoria("C2", "S3", "Celulares");
        c.registrarCategoria("C2", "S4", "Accesorios para celular");
        c.registrarCategoria("C3", "S5", "Audífonos");
        c.registrarCategoria("C4", "S6", "Preparación de café");
        c.registrarCategoria("C4", "S7", "Pequeños electrodomésticos");
        c.registrarCategoria("C5", "S8", "Bombillos LED");

        // Nivel 4: productos
        c.registrarProducto("S1", "P01", "Portátil IdeaPad 5", "Lenovo", 2_899_000);
        c.registrarProducto("S1", "P02", "Portátil Pavilion 15", "HP", 3_199_000);
        c.registrarProducto("S2", "P03", "Mouse inalámbrico M185", "Logitech", 69_900);
        c.registrarProducto("S2", "P04", "Teclado mecánico Kumara", "Redragon", 189_000);
        c.registrarProducto("S2", "P05", "Base refrigerante para portátil", "Klip Xtreme", 95_000);
        c.registrarProducto("S3", "P06", "Celular Galaxy A55", "Samsung", 1_749_000);
        c.registrarProducto("S3", "P07", "Celular Redmi Note 13", "Xiaomi", 999_000);
        c.registrarProducto("S4", "P08", "Funda para Galaxy A55", "Spigen", 79_000);
        c.registrarProducto("S4", "P09", "Cargador rápido USB-C 25 W", "Samsung", 89_000);
        c.registrarProducto("S4", "P10", "Protector de pantalla templado", "Genérico", 25_000);
        c.registrarProducto("S5", "P11", "Audífonos Bluetooth Tune 520", "JBL", 229_000);
        c.registrarProducto("S5", "P12", "Audífonos WH-CH720N", "Sony", 549_000);
        c.registrarProducto("S6", "P13", "Cafetera de goteo 12 tazas", "Oster", 159_000);
        c.registrarProducto("S6", "P14", "Café molido 500 g", "Juan Valdez", 32_000);
        c.registrarProducto("S6", "P15", "Filtros de papel para cafetera", "Melitta", 12_500);
        c.registrarProducto("S7", "P16", "Licuadora 3 velocidades", "Oster", 239_000);
        c.registrarProducto("S7", "P17", "Olla arrocera 1.8 L", "Imusa", 149_000);
        c.registrarProducto("S8", "P18", "Bombillo LED 9 W", "Philips", 9_900);
    }

    private static void cargarRelaciones(CatalogoProductos c) {
        // Computación: portátiles con sus periféricos
        c.relacionar("P01", "P03", COMPLEMENTARIO, 42);
        c.relacionar("P01", "P04", COMPLEMENTARIO, 18);
        c.relacionar("P01", "P05", COMPLEMENTARIO, 25);
        c.relacionar("P02", "P03", COMPLEMENTARIO, 37);
        c.relacionar("P02", "P05", COMPLEMENTARIO, 20);
        c.relacionar("P01", "P02", SUSTITUTO, 28);
        c.relacionar("P03", "P04", COMPRADO_JUNTO, 15);

        // Telefonía: celulares con sus accesorios
        c.relacionar("P06", "P07", SUSTITUTO, 31);
        c.relacionar("P06", "P08", COMPLEMENTARIO, 55);
        c.relacionar("P06", "P09", COMPLEMENTARIO, 40);
        c.relacionar("P06", "P10", COMPLEMENTARIO, 47);
        c.relacionar("P07", "P09", COMPLEMENTARIO, 22);
        c.relacionar("P07", "P10", COMPLEMENTARIO, 29);
        c.relacionar("P08", "P10", COMPRADO_JUNTO, 33);

        // Audio, que une telefonía con computación
        c.relacionar("P06", "P11", COMPRADO_JUNTO, 19);
        c.relacionar("P11", "P12", SUSTITUTO, 26);
        c.relacionar("P01", "P12", COMPRADO_JUNTO, 12);

        // Cocina: un grupo aparte, sin relación con tecnología
        c.relacionar("P13", "P14", COMPLEMENTARIO, 60);
        c.relacionar("P13", "P15", COMPLEMENTARIO, 48);
        c.relacionar("P14", "P15", COMPRADO_JUNTO, 35);
        c.relacionar("P16", "P17", COMPRADO_JUNTO, 14);
        c.relacionar("P13", "P16", COMPRADO_JUNTO, 10);
    }
}
