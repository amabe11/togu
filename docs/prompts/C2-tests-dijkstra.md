# C2 · Tests de Dijkstra y explicación para estudiar
Responsable: C · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: dom 13/12, 10:00–12:30
Adjuntar: @src/main/kotlin/mercadito/sedes/Dijkstra.kt @docs/referencia-cpp/Clase08-Dijkstra.cpp

---

1) Crea src/test/kotlin/mercadito/sedes/DijkstraTest.kt (kotlin.test) para el archivo adjunto.

GRAFO DE EJEMPLO
- 6 sedes con índices 0..5 = Almacén Central, Sede Norte, Sede Sur, Sede Centro, Sede Este, Sede Feria.
- Aristas no dirigidas, en este orden: 0-1:4, 0-2:2, 1-2:1, 1-3:5, 2-3:8, 2-5:10, 3-4:3, 3-5:2, 4-5:6.

CASOS
- Desde 0:
  - dist = [0, 3, 2, 8, 11, 10]
  - p = [0, 2, 0, 1, 3, 3]
  - reconstruirCamino(4) = [0, 2, 1, 3, 4]
- Con pasos:
  - Los pasos EXTRAER aparecen en el orden 0, 2, 1, 3, 5, 4, y cada nodo se extrae una sola vez.
  - Hay exactamente 3 pasos MEJORA con parBorrado != null: Norte 4→3, Centro 10→8 y Feria 12→10.
- matrizDistancias, que además debe ser simétrica:

  | Fila | Distancias |
  |---|---|
  | 0 | [0, 3, 2, 8, 11, 10] |
  | 1 | [3, 0, 1, 5, 8, 7] |
  | 2 | [2, 1, 0, 6, 9, 8] |
  | 3 | [8, 5, 6, 0, 3, 2] |
  | 4 | [11, 8, 9, 3, 0, 5] |
  | 5 | [10, 7, 8, 2, 5, 0] |
- Nodo aislado (grafo de 7 nodos con las mismas aristas): dist[6] = Int.MAX_VALUE, p[6] = -1 y reconstruirCamino(6) vacío.
- Prueba aleatoria: 200 grafos con semilla fija y hasta 9 nodos. matrizDistancias debe ser igual a Floyd–Warshall. Implementa Floyd–Warshall solo dentro del test.
- Con y sin pasos el resultado es el mismo.
- construirGrafo con peso 0 o negativo lanza IllegalArgumentException.

2) Crea docs/explicacion-dijkstra.md (para estudiar), con:
- la idea voraz;
- por qué el set funciona como cola de prioridad y cómo borrar el par viejo + insertar el nuevo simula decrease-key;
- por qué la complejidad es O((V + E) · log V): hay V extracciones y como máximo 2E relajaciones, cada una O(log V) en el set;
- por qué cada nodo sale una sola vez, sin arreglo de visitados;
- por qué no sirve con pesos negativos;
- la reconstrucción del camino con p;
- la matriz con V ejecuciones, O(V · (V + E) · log V), comparada con Floyd–Warshall, O(V³);
- la traza del ejemplo desde Almacén Central en una tabla (paso, nodo extraído, dist, p, contenido del set).

Si no puedes editar archivos, entrega ambos archivos completos. Dime también cómo correr los tests desde Android Studio.
