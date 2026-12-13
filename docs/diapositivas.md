# Diapositivas — Sistema Mercadito (9 diapositivas)

---

## Diapositiva 1 · Portada
**Título:** Sistema Mercadito — Algoritmos de Algorítmica II aplicados con animación real

**Viñetas:**
- Proyecto Final de Algorítmica II · Aplicación de escritorio en Kotlin + Compose Multiplatform Desktop (Material 3) + SQLite.
- Tres problemas reales de un negocio resueltos con algoritmos clásicos vistos en clase.
- Visualización paso a paso generada desde la ejecución real de cada algoritmo.
- Equipo: Integrante A *(Completar nombre)* · Integrante B *(Completar nombre)* · Integrante C *(Completar nombre)*.

**Imagen o captura sugerida:**
- Captura de la pantalla de bienvenida (`docs/capturas/inicio.png`).

---

## Diapositiva 2 · El problema del mercadito
**Título:** Tres desafíos operativos resueltos con algorítmica

**Viñetas:**
- **Inventario por rangos:** calcular stock total o mínimo entre estantes `[a, b]` y actualizarlo al instante tras ventas o reposiciones.
- **Planificación de envíos:** hallar la capacidad mínima de camión para despachar `N` paquetes en orden estricto dentro de `D` días.
- **Red de sedes:** obtener la distancia y ruta más corta entre sedes y construir la matriz completa de distancias.
- **Persistencia real:** toda la operación se guarda en una base de datos SQLite local (`~/.mercadito/mercadito.db`).

**Imagen o captura sugerida:**
- Diagrama entidad-relación de las 6 tablas SQLite (bloque Mermaid de `README.md`) junto a los íconos de los 3 módulos.

---

## Diapositiva 3 · Módulo Inventario: Segment Tree
**Título:** Segment Tree (suma y mínimo) con actualización puntual

**Viñetas:**
- Traducción fiel de `segment_tree.cpp` y `segment_tree_min.cpp` unificados mediante `Operacion` (`neutro` y `combinar`).
- Cada nodo resume un segmento `[izq, der]`: los 3 casos de `consulta` son *fuera de rango* (neutro), *totalmente dentro* (`st[nodo]`) y *parcial* (dividir y combinar).
- `actualizar(pos, valor)` completa la función recursiva del `.cpp`: baja solo por el hijo que contiene `pos` y recalcula sus ancestros al volver.
- **Complejidad:** construcción `O(n)`, consulta y actualización `O(log n)`, memoria `4n`. Ejemplo `[2, 5]`: suma = `100` visitando solo 7 de 15 nodos.

**Imagen o captura sugerida:**
- Captura del módulo Inventario animando la consulta Suma `[2, 5]` (`docs/capturas/inventario.png`).

---

## Diapositiva 4 · Módulo Envíos: Búsqueda Binaria sobre la Respuesta
**Título:** Capacidad mínima del camión mediante búsqueda binaria

**Viñetas:**
- Adaptación de `BusquedaBinaria.cpp` (`obtenerRespuesta` + `factibilidad`): los paquetes mantienen su orden estricto de despacho.
- **Espacio de búsqueda acotado:** `izq = máx(pesos)` y `der = suma(pesos)`. La factibilidad es monótona: `[false, ..., false, true, ..., true]`.
- **Invariante:** la respuesta óptima siempre permanece en `[izq, der]`; si `mid` es factible se asigna `der = mid` (no `mid - 1`); si no, `izq = mid + 1`.
- **Complejidad:** `O(n · log(suma − máx))`. Con `D = 5` y 10 paquetes (`10..100` kg), halla `150 kg` en **9 iteraciones** frente a **51** de la búsqueda lineal.

**Imagen o captura sugerida:**
- Captura del módulo Envíos mostrando la recta `[izq, der]`, la tabla de 9 iteraciones y la comparación contra búsqueda lineal (`docs/capturas/envios.png`).

---

## Diapositiva 5 · Módulo Sedes: Dijkstra con `set<pair>` (`TreeSet`)
**Título:** Rutas más cortas entre sedes con Dijkstra

**Viñetas:**
- Traducción directa de `Clase08-Dijkstra.cpp`: lista de adyacencia `G`, arreglos `dist` y `p`, y `TreeSet` de pares `(distancia, nodo)`.
- **Simulación de *decrease-key*:** al mejorar la distancia de un vecino, se elimina el par viejo `(distVieja, vecino)` y se inserta `(distNueva, vecino)` en `O(log V)`.
- Al trabajar con pesos positivos (`distancia > 0`), cada nodo se extrae una sola vez con su distancia definitiva (sin arreglo de visitados).
- **Complejidad:** `O((V + E) · log V)` por origen y `O(V · (V + E) · log V)` para la matriz completa. Ejemplo Almacén Central → Sede Este = `11 km`.

**Imagen o captura sugerida:**
- Captura del módulo Sedes mostrando el grafo con el camino resaltado y el estado de `pq`, `dist` y `p` (`docs/capturas/sedes.png`).

---

## Diapositiva 6 · Arquitectura del sistema
**Título:** Arquitectura modular y separación de responsabilidades

**Viñetas:**
- **Lógica pura aislada:** `SegmentTree.kt`, `CapacidadMinima.kt` y `Dijkstra.kt` no importan Compose ni `java.sql`.
- **Capa de datos (`mercadito.datos` + repositorios):** SQLite con `PreparedStatement`, claves foráneas activas y transacciones en operaciones compuestas.
- **Interfaz y framework común (`mercadito.app` + `mercadito.animacion`):** Material 3, navegación lateral y plantilla visual unificada en los 3 módulos.
- **Trabajo por paquetes:** cada integrante desarrolló su módulo y tests de forma independiente e integró vía Pull Request a `main`.

**Imagen o captura sugerida:**
- Diagrama de capas simple: `UI (Compose M3)` → `Framework de Animación / Repositorios` → `Algoritmos Puros` + `SQLite (BaseDeDatos)`.

---

## Diapositiva 7 · Animaciones desde la ejecución real
**Título:** Cómo animamos sin duplicar ni simular lógica

**Viñetas:**
- Cada algoritmo recibe un parámetro opcional `pasos: MutableList<PasoX>? = null`.
- Durante la ejecución real captura "fotos" inmutables (`toList()`), la línea de código activa (`lineaCodigo`), una descripción en español y si el paso `esHito`.
- `ControladorAnimacion` reproduce la traza como un reproductor (play/pausa, paso anterior/siguiente, salto entre hitos y control de velocidad).
- `PlantillaVisualizacion` sincroniza el lienzo `Canvas`, el código resaltado y la leyenda común (`ColoresAnimacion`).

**Imagen o captura sugerida:**
- Composición lateral mostrando la barra de controles de animación, el panel de código resaltado y la paleta `ColoresAnimacion` (`ACTUAL`, `ACEPTADO`, `DESCARTADO`, `PARCIAL`, `CAMINO`).

---

## Diapositiva 8 · Pruebas y resultados
**Título:** Verificación automática y pruebas manuales cruzadas

**Viñetas:**
- **71 tests automatizados en verde (`.\gradlew.bat test`):** 9 clases cubriendo algoritmos, animación, base de datos y repositorios.
- **Validación contra algoritmos de referencia:**
  - Segment Tree probado contra fuerza bruta en **300 arreglos aleatorios**.
  - Búsqueda binaria probada contra búsqueda lineal en **500 instancias aleatorias** + verificación de monotonicidad.
  - Dijkstra y matriz de distancias probados contra Floyd-Warshall en **200 grafos aleatorios**.
- **Invariante de animación:** verificado por test que ejecutar con o sin `pasos` produce exactamente el mismo resultado.
- **QA manual cruzado:** 23 casos documentados en `docs/plan-pruebas.md` (Inventario, Envíos, Sedes y General).

**Imagen o captura sugerida:**
- Captura de la salida exitosa de `.\gradlew.bat test` (71 tests, 0 fallos) junto a la tabla resumen de pruebas por módulo.

---

## Diapositiva 9 · Conclusiones
**Título:** Conclusiones y aprendizajes del proyecto

**Viñetas:**
- Los algoritmos vistos en clase (`Segment Tree`, `Búsqueda Binaria`, `Dijkstra`) resuelven problemas concretos de negocio con garantías claras de complejidad.
- Mantener una arquitectura limpia y separación lógica/UI permitió probar los algoritmos en aislamiento y reutilizar un mismo motor de animación.
- Visualizar cada paso en tiempo real convierte conceptos abstractos (casos parciales, invariante `[izq, der]`, reemplazo en `TreeSet`) en trazas verificables.
- Trabajo colaborativo ordenado con Git, pruebas automatizadas e IA usada con criterio técnico y validación completa del equipo.

**Imagen o captura sugerida:**
- Mosaico compacto con las 4 capturas del sistema funcionando (`inicio`, `inventario`, `envios`, `sedes`).
