# AGENTS.md: Sistema Mercadito (Proyecto Final de Algorítmica II)

Instrucciones para cualquier asistente de IA (Gemini en Android Studio, Claude Code, Copilot, ChatGPT). Léelas antes de cada tarea.

## Qué es el proyecto
App de escritorio en **Kotlin + Compose Multiplatform Desktop (Material 3)** con **SQLite**. Tiene 3 módulos. Cada uno resuelve una situación práctica con un algoritmo visto en clase y **anima su ejecución paso a paso**:

| Módulo | Algoritmo | Paquete | Responsable | Código de clase |
|---|---|---|---|---|
| Inventario por rangos: stock total o mínimo en los estantes [a, b] | Segment Tree (suma y mínimo) con actualización puntual | `mercadito.inventario` | A | `docs/referencia-cpp/segment_tree.cpp` y `segment_tree_min.cpp` |
| Envíos: capacidad mínima del camión para despachar los paquetes, en orden, en D días | Búsqueda binaria sobre la respuesta + factibilidad | `mercadito.envios` | B | `docs/referencia-cpp/BusquedaBinaria.cpp` |
| Sedes: distancia mínima entre sedes y matriz completa | Dijkstra con `set<pair>` (TreeSet en Kotlin) | `mercadito.sedes` | C | `docs/referencia-cpp/Clase08-Dijkstra.cpp` |

## Reglas de oro
1. **Traducción fiel.** Los algoritmos replican el código de clase con los mismos nombres de funciones y variables (`crearSegmentTree`, `consulta`, `actualizar`, `factibilidad`, `obtenerRespuesta`, `dijkstra`, `pq`, `dist`, `p`, `izq`, `der`, `medio`, `mid`...), la misma estructura y los mismos casos base. Solo cambia la sintaxis. No reemplazar por otra técnica: nada de PriorityQueue en lugar del set, ni segment tree iterativo, ni librerías de grafos.
2. **Lógica pura separada de la UI.** Los archivos de algoritmo no importan Compose ni java.sql.
3. **La animación sale de la ejecución real.** Las funciones del algoritmo reciben un parámetro opcional `pasos: MutableList<PasoX>? = null`. Si no es null, agregan una "foto" inmutable del estado (copias con `toList()`). Nunca simular la animación con lógica aparte. Con o sin pasos, el resultado debe ser idéntico.
4. **Todo en español.** Nombres, comentarios y textos van en español; los identificadores, sin tildes. Los comentarios explican el porqué (sirven para la defensa).
5. **Cada integrante toca solo su paquete:** `src/main/kotlin/mercadito/<paquete>/`, sus tests y su `docs/explicacion-*.md`. Los archivos compartidos (`Main.kt`, `app/`, `datos/`, `animacion/`, `build.gradle.kts`, `AGENTS.md`) solo los cambia A.
6. **Sin dependencias nuevas.** Solo las ya configuradas: Compose Desktop, Material 3, iconos, sqlite-jdbc y kotlin-test.
7. Si no puedes editar archivos directamente, entrega **cada archivo completo** con su ruta, listo para copiar.

## Estructura
```
src/main/kotlin/mercadito/
  Main.kt               (A) ventana principal
  app/                  (A) App, navegación, tema, PantallaInicio
  datos/BaseDeDatos.kt  (A) conexión SQLite, esquema, datos de ejemplo
  animacion/            (A) framework común de animación
  inventario/           (A) SegmentTree, InventarioRepositorio, PantallaInventario, VistaSegmentTree
  envios/               (B) CapacidadMinima, EnviosRepositorio, PantallaEnvios, VistaBusquedaBinaria, PanelIteraciones
  sedes/                (C) Dijkstra, SedesRepositorio, VistaGrafo, PantallaSedes, VistaDijkstra, VistaMatriz
src/test/kotlin/mercadito/<paquete>/   tests de cada módulo
```

## APIs compartidas (no cambiar sus firmas)
- `BaseDeDatos.conexion(): java.sql.Connection`: úsala con `.use { }` y siempre con `PreparedStatement`.
  - `BaseDeDatos.rutaArchivo` (var) se cambia en los tests para usar una BD temporal.
  - `BaseDeDatos.inicializar()` crea las tablas y los datos de ejemplo.
- `interface PasoAnimacion { val descripcion: String; val lineaCodigo: Int; val esHito: Boolean get() = false }`.
- `ControladorAnimacion<T : PasoAnimacion>`:
  - se crea con `rememberControladorAnimacion<T>()`;
  - métodos: `cargar(pasos)`, `reproducir()`, `pausar()`, `siguiente()`, `anterior()`, `irA(i)`;
  - propiedades: `pasoActual`, `indice`, `velocidadMs`.
- `PlantillaVisualizacion(controlador, titulo, lineasCodigo, leyenda, panelExtra = { paso -> ... }) { paso -> lienzo }`.
- `ItemLeyenda(color, texto)`.
- `ColoresAnimacion`: ACTUAL azul, ACEPTADO verde, DESCARTADO rojo, PARCIAL ámbar, INACTIVO gris, CAMINO morado.
- Guía con ejemplo: `docs/framework-animacion.md`.

## Base de datos (SQLite, archivo ~/.mercadito/mercadito.db)
| Tabla | Columnas |
|---|---|
| estante | id, posicion, categoria, producto, stock |
| movimiento_inventario | id, estante_id, tipo, cantidad, stock_resultante, fecha |
| paquete | id, orden, descripcion, peso |
| calculo_envio | id, dias, cantidad_paquetes, capacidad_minima, iteraciones, fecha |
| sede | id, nombre, x, y |
| ruta | id, origen_id, destino_id, distancia |

El esquema exacto y los datos de ejemplo están en `src/main/kotlin/mercadito/datos/BaseDeDatos.kt`.

## Comandos (Windows)
- Compilar: `.\gradlew.bat build`
- Tests: `.\gradlew.bat test`
- Ejecutar la app: `.\gradlew.bat run`. Lo hace la persona; un agente NO debe ejecutar `run`, porque abre una ventana y se queda esperando.

## Git
- Ramas: `feature/animacion`, `feature/inventario` y `feature/integracion` (A), `feature/envios` (B) y `feature/sedes` (C).
- Commits en español y en imperativo ("Agrega ...").
- A `main` solo se integra por Pull Request, después de que compile y pasen los tests. La única excepción es el kit y la base del proyecto, que A sube directo el primer día.
- El asistente no hace commit ni push: lo hace la persona.
