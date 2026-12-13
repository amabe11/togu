# Algoritmo de Dijkstra: explicación para la defensa (módulo Sedes, C)

Código: `src/main/kotlin/mercadito/sedes/Dijkstra.kt`. Es la traducción fiel del código visto en clase: `docs/referencia-cpp/Clase08-Dijkstra.cpp`.

---

## 1. La idea del algoritmo
En el módulo de Sedes se busca calcular la distancia mínima desde una sede central (origen) hacia todas las demás sedes del sistema logístico, además de construir la matriz completa de distancias mínimas (All-Pairs Shortest Path).

El algoritmo de Dijkstra resuelve el problema de caminos mínimos desde un único origen (**Single-Source Shortest Path**) en grafos ponderados con pesos no negativos.

- **Estrategia voraz (Greedy)**: En cada paso selecciona el nodo alcanzable no procesado que posea la menor distancia acumulada hasta ese momento.
- **Relajación de aristas**: Para el nodo seleccionado, revisa todas sus aristas incidentes `(nodo, vecino)` con peso `peso`. Si `dist[nodo] + peso < dist[vecino]`, se ha encontrado un camino más corto hacia `vecino`, por lo que se actualiza su distancia y su predecesor `p[vecino] = nodo`.

---

## 2. Traducción Fiel del Código de Clase (`Clase08-Dijkstra.cpp`)

En la versión de C++ vista en clase, la cola de prioridad se implementa con `std::set<pair<int, int>>` donde cada elemento es la pareja `(distancia, nodo)`. En Kotlin se replica exactamente usando un `TreeSet` ordenado vía `sortedSetOf(compareBy({ it.first }, { it.second }))`.

| Concepto C++ (`Clase08-Dijkstra.cpp`) | Traducción Kotlin (`Dijkstra.kt`) | Propósito |
|---|---|---|
| `vector<vector<pair<int,int>>> G` | `G: List<List<Pair<Int, Int>>>` | Lista de adyacencia del grafo |
| `p.assign(nodos, -1)` | `p = MutableList(G.size) { -1 }` | Arreglo de predecesores para caminos |
| `dist.assign(nodos, INT_MAX)` | `dist = MutableList(G.size) { Int.MAX_VALUE }` | Distancias mínimas conocidas |
| `set<pair<int,int>> pq` | `pq = sortedSetOf(...)` | Cola de prioridad ordenada por distancia |
| `pq.erase(make_pair(dist[nodoVecino], nodoVecino))` | `pq.remove(Pair(dist[nodoVecino], nodoVecino))` | Simulación de *decrease-key* |
| `*(pq.begin())` / `pq.erase(pq.begin())` | `pq.first()` / `pq.remove(par)` | Extracción del nodo con menor distancia |

---

## 3. Preguntas Clave para la Defensa

### ¿Por qué se borra el par viejo del `set` antes de insertar el nuevo?
En C++, `std::set` (y en Kotlin `TreeSet`) almacena los elementos ordenados y **no permite modificar las claves** de los elementos ya insertados sin romper el orden interno del árbol rojo-negro.

Cuando se descubre un camino más corto hacia un nodo `nodoVecino` cuya distancia anterior era `dist[nodoVecino] != INT_MAX`, en el set ya existe la pareja `(distVieja, nodoVecino)`.
- Si insertáramos la nueva pareja `(distNueva, nodoVecino)` sin borrar la anterior, tendríamos **duplicados** del mismo nodo en la cola con distancias distintas.
- Por ello, se invoca `pq.remove(Pair(dist[nodoVecino], nodoVecino))` para eliminar la pareja obsoleta antes de insertar `(distNueva, nodoVecino)`. Esto simula eficientemente la operación de **decrease-key** mantenida en tamaño máximo de $V$ elementos.

---

### ¿Por qué cada nodo se extrae una sola vez de la cola?
Dijkstra opera bajo el principio de que los pesos de las aristas son estrictamente **no negativos** ($w(u, v) \ge 0$).

1. En cada iteración se extrae el par $(d, u)$ con menor distancia actual de toda la cola $pq$.
2. Dado que todos los pesos de las aristas restantes son $\ge 0$, cualquier otro camino alternativo para llegar a $u$ pasando por otros nodos no procesados tendría una distancia acumulada $\ge d$.
3. Por lo tanto, en el instante en que un nodo $u$ es extraído por primera vez de $pq$, la distancia `dist[u]` queda **finalizada y garantizada como la mínima global**.
4. Cada uno de los $V$ nodos es extraído de $pq$ exactamente 1 vez.

---

## 4. Análisis de Complejidad

- **Complejidad Temporal**:
  - Insertar y borrar en el `set` / `TreeSet` toma $O(\log V)$.
  - Se realizan $V$ extracciones de la cola: $O(V \log V)$.
  - Se examinan $E$ aristas en total. En el peor caso, cada arista genera un borrado e inserción en el set: $O(E \log V)$.
  - Complejidad total de `dijkstra`: **$O((V + E) \log V)$**.
  - Complejidad de `matrizDistancias` (ejecutar Dijkstra desde cada nodo): **$O(V \cdot (V + E) \log V)$**.

- **Complejidad Espacial**:
  - `dist` y `p`: $O(V)$.
  - Cola `pq`: máximo $V$ pares, $O(V)$.
  - Lista de adyacencia `G`: $O(V + E)$.
  - Espacio auxiliar total: **$O(V + E)$**.

---

## 5. Reconstrucción del Camino y Matriz de Distancias

1. **Reconstrucción de Caminos (`reproducirCamino`)**:
   - Inicia en el nodo `destino` y retrocede iterativamente usando el arreglo `p` (`curr = p[curr]`) hasta alcanzar el `origen` (donde `p[origen] == origen`).
   - Invierte la lista acumulada para obtener la secuencia correcta desde el origen hacia el destino.
   - Si `dist[destino] == Int.MAX_VALUE`, retorna una lista vacía (destino inalcanzable).

2. **Matriz de Distancias (`matrizDistancias`)**:
   - Ejecuta `dijkstra(i)` para cada nodo $i \in [0, V-1]$.
   - Recolecta las filas `dist` en una matriz $V \times V$ que representa la distancia mínima directa o indirecta entre cualquier par de sedes.
