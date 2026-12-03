# Catálogo de productos con árboles y grafos

Examen final de la Unidad 4 de **Estructuras de Datos** (Universidad de Cartagena):
*Árboles y grafos aplicados a la solución de problemas*.
Caso asignado: **3 – Catálogo de Productos**.

**Autor:** José Luis Arteta Buelvas

## Problema

La tienda **TecnoHogar** organiza sus productos en departamentos, categorías y subcategorías,
y además necesita saber qué productos se relacionan entre sí para recomendar compras:
una funda **complementa** a un celular, dos celulares de gama media son **sustitutos**, y el café
y los filtros suelen **comprarse juntos**.

| Parte del problema | Estructura | Por qué |
|---|---|---|
| Catálogo → Departamento → Categoría → Subcategoría → Producto | **Árbol general** | Cada elemento pertenece a una sola categoría (un único padre) y una categoría puede tener cualquier cantidad de hijos. |
| Relaciones entre productos | **Grafo no dirigido y ponderado** (lista de adyacencia) | Un producto se relaciona con muchos otros, de cualquier rama del catálogo, y las relaciones pueden formar ciclos: no hay jerarquía. |

Cada **producto es a la vez una hoja del árbol y un vértice del grafo** (el mismo objeto). Registrar un
producto lo agrega a las dos estructuras; eliminarlo lo quita del árbol y borra todas sus relaciones.

## Versión de Java

JDK 17, sin librerías externas ni herramientas de construcción.

## Cómo compilar y ejecutar

En PowerShell, desde la carpeta del proyecto:

```powershell
# Si java no está en el PATH
$env:JAVA_HOME="$env:USERPROFILE\.jdks\ms-17.0.20.1"
$env:Path="$env:JAVA_HOME\bin;$env:Path"

# Compilar
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src, test).FullName

# Ejecutar (al iniciar pregunta si carga los datos de prueba)
java -cp out catalogo.App

# Casos de prueba
java -cp out catalogo.PruebasCatalogo
```

En Linux/macOS: `javac -d out $(find src test -name "*.java")`.

## Árbol (jerarquía del catálogo)

- **Tipo:** árbol general (`NodoArbol<T>` con `List<NodoArbol<T>> hijos` y referencia al `padre`).
- **Raíz:** `CAT – Catálogo TecnoHogar` (nivel 0). Niveles: departamento (1), categoría (2), subcategoría (3), producto (4).
- **Operaciones:** insertar bajo un padre, buscar por código, modificar, eliminar, mover, hijos, padre, nivel, altura, ruta desde la raíz.
- **Política de eliminación:** no se elimina un elemento que tenga contenido; primero hay que moverlo o vaciarlo.
- **Recorridos:** preorden, postorden (profundidad) y por niveles (amplitud con cola).
- **Datos de prueba:** 34 nodos, altura 4.

## Grafo (relaciones entre productos)

- **Vértice:** producto. **Arista:** relación `COMPLEMENTARIO`, `SUSTITUTO` o `COMPRADO_JUNTO`.
- **No dirigido**, porque las tres relaciones son mutuas; **ponderado**, con la frecuencia (pedidos o comparaciones en que aparecen juntos).
- **Adyacencias:** `Map<T, List<Arista<T, R>>>` (`LinkedHashMap` + `ArrayList`).
- **Recorridos:** BFS con cola (agrupado por niveles de distancia) y DFS recursivo.
- **Problemas que resuelve:** cadena de recomendación más corta entre dos productos (BFS con predecesores),
  grupos de productos relacionados (componentes conexos) y recomendaciones ordenadas por frecuencia.
- **Datos de prueba:** 18 vértices y 22 relaciones, 3 grupos (uno es un producto aislado).

## Estructura

```
src/catalogo/
  App.java                  Punto de entrada
  modelo/                   ElementoCatalogo, Categoria, Producto, NivelCatalogo, TipoRelacion
  arbol/                    NodoArbol, ArbolGeneral
  grafo/                    Arista, Grafo
  servicio/                 CatalogoProductos (integra árbol y grafo), CatalogoException
  datos/                    DatosPrueba
  ui/                       MenuConsola
test/catalogo/
  PruebasCatalogo.java      Casos de prueba sin librerías externas
```

## Documentación de la actividad

Guía: *Estructuras de datos – Unidad 4 – Examen final de asignatura* (SIMA-PESAD).
