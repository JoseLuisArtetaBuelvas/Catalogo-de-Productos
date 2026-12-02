package catalogo;

import catalogo.datos.DatosPrueba;
import catalogo.servicio.CatalogoProductos;
import catalogo.ui.MenuConsola;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Punto de entrada: crea el catálogo, ofrece cargar los datos de prueba y abre el menú. */
public class App {

    public static void main(String[] args) {
        // UTF-8 para que las tildes y las ramas del árbol se vean bien en la consola
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner entrada = new Scanner(System.in, StandardCharsets.UTF_8);

        CatalogoProductos catalogo = new CatalogoProductos("Catálogo TecnoHogar");
        System.out.print("¿Cargar los datos de prueba? (s/n): ");
        if (entrada.hasNextLine() && entrada.nextLine().trim().equalsIgnoreCase("s")) {
            DatosPrueba.cargar(catalogo);
            System.out.println("Datos cargados: " + catalogo.getArbol().tamanio() + " elementos en el catálogo, "
                    + catalogo.getRelaciones().cantidadVertices() + " productos y "
                    + catalogo.getRelaciones().cantidadAristas() + " relaciones.");
        }
        new MenuConsola(catalogo, entrada).iniciar();
    }
}
