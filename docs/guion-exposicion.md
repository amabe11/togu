# Guion de exposición — Sistema Mercadito (15 minutos)

Este guion está pensado como guía de apoyo en viñetas (no para leer ni memorizar palabra por palabra).

## Preparación previa (antes de empezar a hablar)
1. Abrir la app con `.\gradlew.bat run` (o `Mercadito.exe` de respaldo) en resolución `1280×800` o pantalla completa.
2. En **Inicio**, hacer clic en **"Restaurar datos de ejemplo"** → **"Restaurar"** para asegurar que los 8 estantes, 10 paquetes y 6 sedes tengan los valores exactos de la demo.
3. Tener abiertas las pestañas/diapositivas de respaldo por si falla el proyector.

---

## Reparto del tiempo

| Minutos | Parte | Responsable |
|---:|---|---|
| 1 | Introducción | A |
| 4 | Inventario / Segment Tree | A |
| 4 | Envíos / Búsqueda binaria | B |
| 4 | Sedes / Dijkstra | C |
| 2 | Arquitectura y cierre | B |

---

## 1. Introducción (1 min — Integrante A, Alvin Alejo)

**Qué explicar:**
- Contexto: un mercadito real tiene tres necesidades operativas diarias: controlar stock por sectores de estantes, calcular qué camión necesita para despachar pedidos y encontrar rutas cortas entre sus sedes.
- Solución: aplicación de escritorio en **Kotlin + Compose Multiplatform Desktop** con **SQLite**, donde cada módulo aplica directamente un algoritmo de **Algorítmica II** y anima su **ejecución real** paso a paso.
- Principio clave del equipo: no se simula la animación aparte; el mismo algoritmo va registrando fotos de su estado mientras resuelve el problema.

**Clics en la demo:**
- Mostrar la pantalla **Inicio**: señalar las 3 tarjetas de módulos (problema, algoritmo y complejidad) y la barra lateral de navegación.

---

## 2. Inventario / Segment Tree (4 min — Integrante A, Alvin Alejo)

**Qué explicar:**
- **El problema:** tenemos `n = 8` estantes con sus stocks (`[25, 40, 12, 30, 8, 50, 15, 22]`) y queremos consultar suma o mínimo en cualquier rango `[a, b]` y actualizar stock cuando hay ventas o reposiciones.
- **Por qué Segment Tree:** fuerza bruta tarda `O(n)` en consultar; sumas de prefijos tardan `O(n)` en actualizar (y no sirven para mínimo). Segment Tree logra **`O(log n)` en ambas**.
- **Fidelidad al C++ de clase:** traducción directa de `segment_tree.cpp` y `segment_tree_min.cpp` con `crearSegmentTree`, `consulta` y `actualizar` (esta última completada de forma recursiva). Se unifican suma y mínimo con `Operacion` (`neutro` y `combinar`).
- **Los 3 casos de `consulta`:**
  1. Fuera de rango (`der < a || b < izq`) → devuelve neutro (`0` o `∞`).
  2. Totalmente dentro (`a <= izq && der <= b`) → devuelve `st[nodo]` sin bajar.
  3. Parcial → divide en `medio = (izq + der) / 2` y combina ambos hijos.
  - Por nivel hay a lo más 2 nodos parciales (los bordes `a` y `b`), así que visita `≤ 4 · (log n + 1)` nodos.

**Clics en la demo:**
1. Ir a **Inventario** en la barra lateral.
2. Seleccionar operación **Suma**, rango **desde 2 hasta 5**, y hacer clic en **"Consultar"**.
3. Mostrar el resultado **100** y usar la animación (**Siguiente** o **Reproducir**) para mostrar los **7 nodos visitados** (de 15): `[0,7]` parcial → `[0,3]` parcial → `[0,1]` fuera (`0`) → `[2,3]` dentro (**42**) → `[4,7]` parcial → `[4,5]` dentro (**58**) → `[6,7]` fuera (`0`) → resultado `42 + 58 = 100`.
4. (Opcional si da tiempo, ~30 s) Cambiar a **Mínimo** en `[2, 5]` → **8** (Arroz 1 kg), o registrar una venta de 3 unidades en Arroz y mostrar cómo `actualizar` baja solo por una rama (`1 → 3 → 6 → 12`) y recalcula al subir.

---

## 3. Envíos / Búsqueda Binaria sobre la Respuesta (4 min — Integrante B, Diego Machicao)

**Qué explicar:**
- **El problema:** despachar `N = 10` paquetes (`10, 20, ..., 100` kg) en **orden estricto de cola** y en máximo **`D = 5` días**. No se puede partir un paquete ni reordenarlos (reordenar cambia la agrupación diaria).
- **Conexión con la clase:** adaptación directa de `BusquedaBinaria.cpp` (problema de ánforas): `factibilidad(capacidad)` + `obtenerRespuesta(A, B)`.
- **Límites del espacio de búsqueda:**
  - `A = máx(pesos) = 100` kg (el paquete más pesado debe caber).
  - `B = suma(pesos) = 550` kg (todos los paquetes en 1 día).
- **Monotonicidad e invariante:** la factibilidad forma `[false, ..., false, true, ..., true]`. Buscamos el primer `true` manteniendo la respuesta óptima siempre en `[izq, der]`. Si `factibilidad(mid)` es `true`, hacemos `der = mid` (no `mid - 1`, porque `mid` podría ser la respuesta); si es `false`, `izq = mid + 1`. Termina siempre porque `izq <= mid < der`.
- **Complejidad:** `O(n · log(suma − máx))` vs `O(n · (suma − máx))` de búsqueda lineal.

**Clics en la demo:**
1. Ir a **Envíos** en la barra lateral.
2. Verificar en la tabla izquierda la cola de 10 paquetes (`10..100` kg).
3. En **Parámetros**, asegurar **`D = 5`** y pulsar **"Calcular capacidad mínima"**.
4. Mostrar el resultado **`150 kg`** en **9 iteraciones** (`mids`: `325, 212, 156, 128, 142, 149, 153, 151, 150`) y el reparto por días (`Día 1: 1–5 = 150`, `Día 2: 6–7 = 130`, `Día 3: 8 = 80`, `Día 4: 9 = 90`, `Día 5: 10 = 100`).
5. Usar la barra de animación (**Siguiente hito** / **Reproducir**) para mostrar cómo la barra `[izq, der]` se va cerrando sobre `150` y cómo la tabla/gráfico compara **9 evaluaciones contra 51** que requeriría la búsqueda lineal.

---

## 4. Sedes / Dijkstra (4 min — Integrante C, Paolo Elias)

**Qué explicar:**
- **El problema:** red de **6 sedes** y **9 rutas** bidireccionales con distancias en km. Queremos la ruta más corta entre dos sedes y la matriz completa de distancias.
- **Traducción fiel de `Clase08-Dijkstra.cpp`:** lista de adyacencia `G`, arreglos `dist` y `p`, y cola de prioridad implementada con `TreeSet` ordenado de pares `(distancia, nodo)` —equivalente exacto a `std::set<pair<int, int>> pq`—.
- **Preguntas clave de algoritmo:**
  - *Decrease-key:* como el `set` no permite mutar claves ordenadas, al mejorar `dist[vecino]` se borra el par viejo `(distVieja, vecino)` y se inserta `(distNueva, vecino)` en `O(log V)`.
  - *Sin arreglo de visitados:* como los pesos son no negativos (`distancia > 0` validado también por `CHECK` en SQLite), el primer momento en que un nodo sale de `pq` su distancia es óptima y definitiva.
  - *Complejidad:* `O((V + E) log V)` desde un origen; `O(V · (V + E) log V)` para la matriz completa (mejor que `O(V³)` de Floyd-Warshall en grafos dispersos).

**Clics en la demo:**
1. Ir a **Sedes** en la barra lateral.
2. En **Ruta más corta (Dijkstra)**, elegir origen **Almacén Central** y destino **Sede Este** y pulsar **"Calcular"**.
3. Mostrar el resultado: **11 km** por el camino **Almacén Central → Sede Sur → Sede Norte → Sede Centro → Sede Este** (`[0, 2, 1, 3, 4]`), resaltado en el grafo.
4. Cambiar a la pestaña **"Animación"** y pulsar **"Animar"** (avanzar por hitos): mostrar el orden de extracción (`Almacén, Sur, Norte, Centro, Feria, Este`) y destacar las **3 mejoras** con reemplazo en el `TreeSet` (Norte `4→3`, Centro `10→8`, Feria `12→10`).
5. Cambiar a la pestaña **"Matriz"** y pulsar **"Calcular matriz"** para mostrar la matriz simétrica `6×6` completa (y mencionar que desde cualquier fila se puede lanzar la animación de Dijkstra).

---

## 5. Arquitectura y cierre (2 min — Integrante B, Diego Machicao)

**Qué explicar:**
- **Arquitectura en capas limpias:**
  - *Lógica algorítmica pura* (`SegmentTree`, `CapacidadMinima`, `Dijkstra`): sin dependencias de UI ni SQL.
  - *Persistencia SQLite* (`BaseDeDatos` + repositorios con `PreparedStatement` y transacciones): los cambios en estantes, paquetes o rutas persisten entre sesiones.
  - *Framework de animación reutilizable* (`mercadito.animacion`): `PasoAnimacion`, `ControladorAnimacion` y `PlantillaVisualizacion` garantizan consistencia visual en los 3 módulos.
- **Calidad y pruebas:**
  - **73 tests automatizados** (contra fuerza bruta en 300 arreglos para Segment Tree y 500 instancias para Envíos; contra Floyd-Warshall en 200 grafos aleatorios para Dijkstra; más tests de repositorios SQLite y del controlador).
  - Plan de pruebas manuales cruzadas (`INV`, `ENV`, `SED`, `GEN`).
- **Cierre:** el sistema demuestra cómo estructuras y algoritmos clásicos de Algorítmica II resuelven problemas reales de negocio de forma eficiente, verificable y visual. Abrir turno de preguntas.
