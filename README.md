# Sistema Mercadito

Proyecto Final de **Algorítmica II**: aplicación de escritorio en **Kotlin + Compose Multiplatform Desktop (Material 3)** con persistencia en **SQLite**.  
Gestiona tres áreas operativas de un mercadito —inventario por rangos, planificación de envíos y rutas entre sedes— aplicando tres algoritmos vistos en clase y **animando su ejecución real paso a paso**.

---

## Capturas de pantalla

| Inicio | Inventario (Segment Tree) |
|---|---|
| ![Pantalla de inicio](docs/capturas/inicio.png) | ![Módulo de Inventario](docs/capturas/inventario.png) |

| Envíos (Búsqueda Binaria) | Sedes (Dijkstra) |
|---|---|
| ![Módulo de Envíos](docs/capturas/envios.png) | ![Módulo de Sedes](docs/capturas/sedes.png) |

---

## Módulos y algoritmos

| Módulo | Problema que resuelve | Algoritmo | Código de clase (`docs/referencia-cpp/`) | Complejidad | Archivo Kotlin principal |
|---|---|---|---|---|---|
| **Inventario** | Consultar stock total o mínimo en un rango de estantes `[a, b]` y actualizar stock ante ventas o reposiciones. | Segment Tree (suma y mínimo) con actualización puntual | `segment_tree.cpp` y `segment_tree_min.cpp` | Construcción `O(n)`, consulta y actualización `O(log n)`, memoria `4n` | [`SegmentTree.kt`](src/main/kotlin/mercadito/inventario/SegmentTree.kt) |
| **Envíos** | Calcular la capacidad mínima del camión para despachar `N` paquetes en orden estricto dentro de `D` días. | Búsqueda binaria sobre el espacio de respuestas + factibilidad voraz | `BusquedaBinaria.cpp` | Temporal `O(n · log(suma − máx))`, espacial auxiliar `O(1)` | [`CapacidadMinima.kt`](src/main/kotlin/mercadito/envios/CapacidadMinima.kt) |
| **Sedes** | Encontrar la distancia y ruta más corta entre sedes y calcular la matriz completa de distancias. | Dijkstra con `set<pair>` (`TreeSet` ordenado en Kotlin) | `Clase08-Dijkstra.cpp` | Por origen `O((V + E) · log V)`; matriz completa `O(V · (V + E) · log V)` | [`Dijkstra.kt`](src/main/kotlin/mercadito/sedes/Dijkstra.kt) |

Explicaciones detalladas para la defensa de cada módulo:
- [`docs/explicacion-segment-tree.md`](docs/explicacion-segment-tree.md)
- [`docs/explicacion-busqueda-binaria.md`](docs/explicacion-busqueda-binaria.md)
- [`docs/explicacion-dijkstra.md`](docs/explicacion-dijkstra.md)

---

## Requisitos

- **JDK 21 o posterior**, o el **JBR** incluido con Android Studio (por ejemplo `C:\Program Files\Android\Android Studio\jbr`).
- **No es necesario instalar Gradle**: el proyecto incluye el Gradle Wrapper (`gradlew.bat` en Windows / `./gradlew` en Linux o macOS).

---

## Cómo ejecutar y correr los tests

### Ejecutar la aplicación
```powershell
.\gradlew.bat run
```
Al iniciar por primera vez, la app crea automáticamente la base de datos SQLite en `~/.mercadito/mercadito.db` con las tablas y los datos de ejemplo. Desde la pantalla de **Inicio** también se puede usar **"Restaurar datos de ejemplo"** para restablecer el estado inicial antes de una prueba o demostración.

### Ejecutar los tests automatizados
```powershell
.\gradlew.bat test
```
Actualmente la suite cuenta con **73 tests** distribuidos en 9 clases de prueba (lógica pura contra fuerza bruta/Floyd-Warshall, controlador de animación y repositorios SQLite con base temporal).

### Compilar y empaquetar (opcional)
```powershell
.\gradlew.bat build
.\gradlew.bat createDistributable
```
`createDistributable` genera una distribución autocontenida en `build/compose/binaries/main/app/Mercadito/` con su propio runtime Java 21 (incluyendo `java.sql`).

---

## Estructura de carpetas

```text
togu/
├── build.gradle.kts
├── README.md
├── AGENTS.md
├── docs/
│   ├── capturas/                       # Capturas de la aplicación (inicio, inventario, envios, sedes)
│   ├── referencia-cpp/                 # Códigos originales de clase en C++
│   │   ├── segment_tree.cpp
│   │   ├── segment_tree_min.cpp
│   │   ├── BusquedaBinaria.cpp
│   │   └── Clase08-Dijkstra.cpp
│   ├── prompts/                        # Prompts estructurados usados en el desarrollo
│   ├── explicacion-segment-tree.md     # Guía de defensa - Inventario (A)
│   ├── explicacion-busqueda-binaria.md # Guía de defensa - Envíos (B)
│   ├── explicacion-dijkstra.md         # Guía de defensa - Sedes (C)
│   ├── framework-animacion.md          # Documentación del framework común de animación
│   ├── plan-pruebas.md                 # Plan de pruebas manuales (INV, ENV, SED, GEN)
│   ├── reporte-integracion.md          # Reporte de integración y estado v1.0
│   ├── guion-exposicion.md             # Guion de exposición (15 minutos)
│   └── diapositivas.md                 # Contenido de las 9 diapositivas
└── src/
    ├── main/kotlin/mercadito/
    │   ├── Main.kt                     # Ventana principal (1280x800) e inicialización de BD
    │   ├── app/                        # Navegación, tema Material 3 y PantallaInicio
    │   ├── datos/                      # BaseDeDatos.kt (conexión SQLite, esquema y datos de ejemplo)
    │   ├── animacion/                  # PasoAnimacion, ControladorAnimacion, PlantillaVisualizacion, colores
    │   ├── inventario/                 # Módulo A: SegmentTree, Modelos, InventarioRepositorio, Estado, UI
    │   ├── envios/                     # Módulo B: CapacidadMinima, Modelos, EnviosRepositorio, UI y gráfico
    │   └── sedes/                      # Módulo C: Dijkstra, Modelos, SedesRepositorio, Grafo, Animación y Matriz
    └── test/kotlin/mercadito/
        ├── animacion/                  # ControladorAnimacionTest
        ├── datos/                      # BaseDeDatosTest
        ├── inventario/                 # SegmentTreeTest, EstadoInventarioTest, InventarioRepositorioTest
        ├── envios/                     # CapacidadMinimaTest, EnviosRepositorioTest
        └── sedes/                      # DijkstraTest, SedesRepositorioTest
```

---

## Base de datos (SQLite)

El archivo se almacena en `~/.mercadito/mercadito.db`. Todas las conexiones se abren con `BaseDeDatos.conexion()` (activando `PRAGMA foreign_keys = ON`), cerrándolas con `.use { }` y usando `PreparedStatement`.

```mermaid
erDiagram
    estante {
        INTEGER id PK
        INTEGER posicion
        TEXT categoria
        TEXT producto
        INTEGER stock
    }

    movimiento_inventario {
        INTEGER id PK
        INTEGER estante_id FK
        TEXT tipo
        INTEGER cantidad
        INTEGER stock_resultante
        TEXT fecha
    }

    paquete {
        INTEGER id PK
        INTEGER orden
        TEXT descripcion
        INTEGER peso
    }

    calculo_envio {
        INTEGER id PK
        INTEGER dias
        INTEGER cantidad_paquetes
        INTEGER capacidad_minima
        INTEGER iteraciones
        TEXT fecha
    }

    sede {
        INTEGER id PK
        TEXT nombre UK
        REAL x
        REAL y
    }

    ruta {
        INTEGER id PK
        INTEGER origen_id FK
        INTEGER destino_id FK
        INTEGER distancia
    }

    estante ||--o{ movimiento_inventario : "registra"
    sede ||--o{ ruta : "origen"
    sede ||--o{ ruta : "destino"
```

---

## Cómo se generan las animaciones

El proyecto evita simular animaciones con lógica duplicada: **cada animación nace de la ejecución real del algoritmo**.

1. **Separación pura**: los archivos de algoritmos (`SegmentTree.kt`, `CapacidadMinima.kt`, `Dijkstra.kt`) no importan Compose ni `java.sql`.
2. **Parámetro opcional `pasos`**: las funciones algorítmicas reciben `pasos: MutableList<PasoX>? = null`.
    - Si `pasos == null`, ejecutan el cálculo directo.
    - Si `pasos != null`, en puntos exactos de la ejecución real agregan una "foto" inmutable (`data class` que implementa `PasoAnimacion`), copiando colecciones con `.toList()` e indicando la descripción en español, la `lineaCodigo` activa y si el paso `esHito`.
    - Los tests verifican que el resultado final con y sin `pasos` sea **idéntico**.
3. **Reproducción común (`mercadito.animacion`)**:
    - `ControladorAnimacion<T>` administra la reproducción automática (`velocidadMs` configurable), pausa, paso a paso, saltos entre hitos y navegación libre por índice.
    - `PlantillaVisualizacion` coordina en una misma vista la leyenda (`ColoresAnimacion`), el lienzo interactivo (`Canvas`), el panel de código resaltado línea por línea, la descripción histórica de pasos y la barra de controles.

---

## Integrantes y responsabilidades

| Integrante | Responsabilidades | Paquete / Entregables |
|---|---|---|
| **Integrante A** *Alvin Alejo* | Base del proyecto, conexión SQLite (`datos/`), framework común de animación (`animacion/`), integración general y módulo de **Inventario** (Segment Tree suma/mínimo) | `app/`, `datos/`, `animacion/`, `inventario/` |
| **Integrante B** *Diego Machicao* | Módulo de **Envíos** (Búsqueda binaria sobre la respuesta + factibilidad, tabla y gráfico de iteraciones), README, guion de exposición y diapositivas | `envios/`, `README.md`, `docs/guion-exposicion.md`, `docs/diapositivas.md` |
| **Integrante C** *Paolo Elias* | Módulo de **Sedes** (Dijkstra con `TreeSet`, lienzo interactivo de grafo, animación de relajaciones y matriz completa de distancias) | `sedes/` |

---

## Uso de asistentes de IA

Por transparencia académica, el equipo documenta que durante el desarrollo se utilizaron asistentes de IA (como **Gemini en Android Studio**, **Claude Code** y **ChatGPT**) guiados por las reglas estrictas definidas en [`AGENTS.md`](AGENTS.md) y los prompts de [`docs/prompts/`](docs/prompts/).

Las restricciones clave fueron:
- Traducir fielmente los algoritmos de clase (`docs/referencia-cpp/`) manteniendo nombres, estructuras y casos base.
- No introducir librerías externas de grafos ni reemplazar las estructuras vistas en clase.
- Mantener la lógica algorítmica separada de la interfaz gráfica y de la base de datos.

**Todo el código generado, las pruebas unitarias, la persistencia en SQLite y la documentación técnica fueron revisados, depurados, probados y comprendidos en su totalidad por los integrantes del equipo**, quienes pueden explicar y defender cada línea de implementación.
