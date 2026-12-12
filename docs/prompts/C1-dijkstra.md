# C1 · Algoritmo: Dijkstra (traducción fiel de la clase)
Responsable: C · Herramienta: Gemini (Agent Mode) o ChatGPT · Cuándo: sáb 12/12, 14:30–18:30
Adjuntar: @docs/referencia-cpp/Clase08-Dijkstra.cpp @src/main/kotlin/mercadito/animacion/PasoAnimacion.kt

---

Soy C. Crea src/main/kotlin/mercadito/sedes/Dijkstra.kt (package mercadito.sedes) como traducción FIEL de Clase08-Dijkstra.cpp.

1. enum class TipoPasoDijkstra { INICIO, EXTRAER, REVISAR_ARISTA, MEJORA, FIN }

2. data class PasoDijkstra(val tipo: TipoPasoDijkstra, val dist: List<Int>, val p: List<Int>, val cola: List<Pair<Int, Int>>, val nodoActual: Int?, val aristaActual: Pair<Int, Int>?, val candidata: Int?, val mejora: Boolean?, val parBorrado: Pair<Int, Int>?, val extraidos: Set<Int>, val camino: List<Int>, override val descripcion: String, override val lineaCodigo: Int, override val esHito: Boolean = false) : PasoAnimacion
   - Importa mercadito.animacion.PasoAnimacion.
   - cola = el contenido del set, en orden.

3. class Dijkstra(val G: List<List<Pair<Int, Int>>>, val nombres: List<String> = List(G.size) { "Nodo $it" })
   - G[nodo] es la lista de (nodoVecino, peso), igual que vector<vector<pair<int,int>>> G.
   - nombres solo se usa en las descripciones de los pasos.
   - val p = MutableList(G.size) { -1 } y val dist = MutableList(G.size) { Int.MAX_VALUE }, como p.assign(nodos, -1) y dist.assign(nodos, INT_MAX).
   - fun dijkstra(origen: Int, pasos: MutableList<PasoDijkstra>? = null), con EXACTAMENTE la lógica de la clase:
     var nodo = origen; p[nodo] = nodo; dist[nodo] = 0
     val pq = sortedSetOf(compareBy<Pair<Int, Int>>({ it.first }, { it.second }))   // equivale a set<pair<int,int>>
     pq.add(Pair(0, nodo))
     while (pq.isNotEmpty()) {
       val par = pq.first()            // el menor, como *(pq.begin())
       val distancia = par.first; nodo = par.second
       pq.remove(par)                  // como pq.erase(pq.begin())
       for (vecino in G[nodo]) {
         val nodoVecino = vecino.first; val peso = vecino.second
         if (distancia + peso < dist[nodoVecino]) {
           if (dist[nodoVecino] != Int.MAX_VALUE) pq.remove(Pair(dist[nodoVecino], nodoVecino))   // borrar el par viejo (simula decrease-key)
           dist[nodoVecino] = distancia + peso; p[nodoVecino] = nodo
           pq.add(Pair(dist[nodoVecino], nodoVecino))
         }
       }
     }
     Mantén esos nombres: par, distancia, nodo, vecino, nodoVecino, peso, pq.
   - fun reconstruirCamino(destino: Int): List<Int>. Sigue p desde el destino hasta el origen (el origen cumple p[x] == x) e invierte la lista. Si dist[destino] == Int.MAX_VALUE, devuelve una lista vacía.

4. Funciones de nivel superior
   - fun construirGrafo(nodos: Int, aristas: List<Triple<Int, Int, Int>>): List<List<Pair<Int, Int>>>
     - No dirigido: agrega cada arista en ambos sentidos, como el main del .cpp.
     - require(peso > 0) con el mensaje "Dijkstra no admite pesos negativos ni cero en este proyecto".
   - fun matrizDistancias(G: List<List<Pair<Int, Int>>>): List<List<Int>>. Ejecuta Dijkstra desde cada nodo (V ejecuciones) y junta las filas dist.

5. REGISTRO DE PASOS
   Solo si pasos != null. Con o sin pasos, el resultado es el mismo.
   - INICIO: "dist[Almacén Central] = 0; se inserta (0, Almacén Central) en el set".
   - EXTRAER (esHito = true): "Se extrae (3, Sede Norte): es el menor del set".
   - REVISAR_ARISTA, con la comparación: "3 + 5 = 8 < 10 → mejora" o "3 + 4 = 7 ≥ 0 → no mejora".
   - MEJORA: con parBorrado = el par viejo (null si era la primera vez) y el par nuevo ya insertado en la cola.
   - FIN (esHito = true).

6. val CODIGO_DIJKSTRA: List<String>
   - El código Kotlin de dijkstra tal como se verá en pantalla (sin el parámetro pasos).
   - El lineaCodigo de cada paso es el índice de la línea que se está ejecutando.

Crea solo ese archivo. Si no puedes editar archivos, entrégamelo completo con su ruta.

Al final, explícame por qué se borra el par viejo del set antes de insertar el nuevo y por qué cada nodo se extrae una sola vez.
