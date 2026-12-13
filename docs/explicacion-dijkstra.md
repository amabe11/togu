# Algoritmo de Dijkstra: explicación para la defensa (módulo Sedes, C)

Código: `src/main/kotlin/mercadito/sedes/Dijkstra.kt`. Es la traducción fiel del código visto en clase: `docs/referencia-cpp/Clase08-Dijkstra.cpp`.

---

## 1. La Idea Voraz (Greedy)
En el módulo de Sedes se busca calcular la distancia mínima desde una sede central (origen) hacia todas las demás sedes del sistema logístico, además de construir la matriz completa de distancias mínimas (All-Pairs Shortest Path).

El algoritmo de Dijkstra resuelve el problema de caminos mínimos desde un único origen (**Single-Source Shortest Path**) en grafos ponderados con pesos no negativos.

- **Estrategia voraz**: En cada paso selecciona el nodo alcanzable no procesado que posea la menor distancia acumulada hasta ese momento.
- **Relajación de aristas**: Para el nodo seleccionado `nodo`, examina cada arista incidente `(nodo, vecino)` con peso `peso`. Si `dist[nodo] + peso < dist[vecino]`, se ha encontrado un camino más corto hacia `vecino`, por lo que se actualiza su distancia `dist[vecino] = dist[nodo] + peso` y su predecesor `p[vecino] = nodo`.

---

## 2. Traducción Fiel del Código de Clase (`Clase08-Dijkstra.cpp`)

En C++ la cola de prioridad se implementa mediante `std::set<pair<int, int>>` donde cada elemento es el par `(distancia, nodo)`. En Kotlin se replica idénticamente usando `TreeSet` ordenado vía `sortedSetOf(compareBy({ it.first }, { it.second }))`.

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

### ¿Por qué el `set` funciona como cola de prioridad y cómo borrar el par viejo simula *decrease-key*?
`std::set` en C++ (y `TreeSet` en Kotlin) almacena sus elementos ordenados y **no permite modificar las claves** de elementos que ya residen en la estructura sin romper su orden interno (árbol rojo-negro).

Cuando se encuentra un camino más corto hacia un nodo `nodoVecino` que ya poseía una distancia previa (`dist[nodoVecino] != INT_MAX`), la pareja `(distVieja, nodoVecino)` se encuentra en el set.
- Para actualizar el valor, invocamos `pq.remove(Pair(dist[nodoVecino], nodoVecino))` eliminando la pareja obsoleta.
- Luego insertamos la pareja actualizada `(distNueva, nodoVecino)`.
- Esto simula la operación **decrease-key** en $O(\log V)$, manteniendo el tamaño del conjunto acotado a un máximo de $V$ elementos sin generar copias duplicadas obsoletas.

### ¿Por qué cada nodo se extrae una sola vez (sin arreglo de visitados)?
Dijkstra presupone que los pesos de todas las aristas son estrictamente **no negativos** ($w(u, v) \ge 0$).
1. En cada paso se extrae de la cola el nodo $u$ con menor distancia acumulada actual $d$.
2. Como todas las aristas no recorridas tienen pesos $\ge 0$, ningún camino alternativo que pase por nodos no procesados podrá ofrecer una distancia menor hacia $u$.
3. Por ello, la distancia `dist[u]` al momento de ser extraído queda **garantizada y confirmada como la mínima global**.
4. Cada nodo es extraído exactamente 1 vez y se puede llevar un registro de nodos extraídos en lugar de una tabla de visitados explícita.

### ¿Por qué no sirve con pesos negativos?
Si existieran aristas con pesos negativos, una ruta posterior podría reducir la distancia total acumulada de un nodo que **ya fue extraído** de la cola de prioridad. Como Dijkstra asume que una vez extraído un nodo su distancia es final, ignorará reducciones posteriores, produciendo resultados incorrectos o ciclos infinitos.

---

## 4. Análisis de Complejidad

- **Complejidad Temporal**:
  - Insertar y borrar en el `set` / `TreeSet` toma $O(\log V)$.
  - Hay $V$ extracciones de la cola: $O(V \log V)$.
  - Hay $E$ aristas que se examinan (hasta $2E$ relajaciones en grafos no dirigidos). En el peor caso, cada relajación ejecuta un borrado e inserción en el set: $O(E \log V)$.
  - Complejidad total de `dijkstra`: **$O((V + E) \log V)$**.
  - Complejidad de `matrizDistancias` ($V$ ejecuciones de Dijkstra): **$O(V \cdot (V + E) \log V)$**.

- **Comparación con Floyd-Warshall**:
  - **Floyd-Warshall** calcula todas las parejas en **$O(V^3)$** con matriz de adyacencia.
  - Para grafos dispersos ($E \ll V^2$), $V$ ejecuciones de Dijkstra toman **$O(V^2 \log V)$**, lo cual es significativamente más rápido que $O(V^3)$.

- **Complejidad Espacial**:
  - `dist` y `p`: $O(V)$.
  - Cola `pq`: $O(V)$.
  - Lista de adyacencia `G`: $O(V + E)$.
  - Espacio auxiliar total: **$O(V + E)$**.

---

## 5. Reconstrucción del Camino

Siguiendo el arreglo `p` desde el `destino` hacia atrás:
```kotlin
fun reconstruirCamino(destino: Int): List<Int> {
    if (dist[destino] == Int.MAX_VALUE) return emptyList()
    val camino = mutableListOf<Int>()
    var curr = destino
    while (true) {
        camino.add(curr)
        if (p[curr] == curr || p[curr] == -1) break
        curr = p[curr]
    }
    return camino.reversed()
}
```
Si `dist[destino] == Int.MAX_VALUE`, no existe ruta y devuelve una lista vacía.

---

## 6. Traza del Ejemplo desde Almacén Central (Nodo 0)

Sedes: 0: Almacén Central, 1: Sede Norte, 2: Sede Sur, 3: Sede Centro, 4: Sede Este, 5: Sede Feria.

| Paso | Accion / Extraido | `dist` | `p` | Contenido del Set `pq` |
|:---:|---|---|---|---|
| **0** | **INICIO** | `[0, ∞, ∞, ∞, ∞, ∞]` | `[0, -1, -1, -1, -1, -1]` | `{(0, Almacén)}` |
| **1** | Extrae **(0, Almacén)** | `[0, 4, 2, ∞, ∞, ∞]` | `[0, 0, 0, -1, -1, -1]` | `{(2, Sur), (4, Norte)}` |
| **2** | Extrae **(2, Sur)** | `[0, 3, 2, 10, ∞, 12]` | `[0, 2, 0, 2, -1, 2]` | `{(3, Norte), (10, Centro), (12, Feria)}` |
| **3** | Extrae **(3, Norte)** | `[0, 3, 2, 8, ∞, 12]` | `[0, 2, 0, 1, -1, 2]` | `{(8, Centro), (12, Feria)}` |
| **4** | Extrae **(8, Centro)** | `[0, 3, 2, 8, 11, 10]` | `[0, 2, 0, 1, 3, 3]` | `{(10, Feria), (11, Este)}` |
| **5** | Extrae **(10, Feria)** | `[0, 3, 2, 8, 11, 10]` | `[0, 2, 0, 1, 3, 3]` | `{(11, Este)}` |
| **6** | Extrae **(11, Este)** | `[0, 3, 2, 8, 11, 10]` | `[0, 2, 0, 1, 3, 3]` | `{}` |
| **7** | **FIN** | `[0, 3, 2, 8, 11, 10]` | `[0, 2, 0, 1, 3, 3]` | `{}` |

> **Observación sobre las mejoras (reemplazos en el set):**
> 1. En el Paso 2 (al relajar la arista Sur-Norte 2-1), la distancia a Norte baja de 4 a 3: se borra (4, Norte) e inserta (3, Norte).
> 2. En el Paso 3 (al relajar Norte-Centro 1-3), la distancia a Centro baja de 10 a 8: se borra (10, Centro) e inserta (8, Centro).
> 3. En el Paso 4 (al relajar Centro-Feria 3-5), la distancia a Feria baja de 12 a 10: se borra (12, Feria) e inserta (10, Feria).
