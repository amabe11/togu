package mercadito.sedes

import mercadito.animacion.PasoAnimacion

/**
 * Enumeración que representa los tipos de pasos ejecutados durante la animación de Dijkstra.
 */
enum class TipoPasoDijkstra {
    /** Inicio del algoritmo con la inicialización del nodo origen. */
    INICIO,

    /** Extracción del nodo con menor distancia tentativa del set (hito de la animación). */
    EXTRAER,

    /** Evaluación y relajación de una arista incidente al nodo actual. */
    REVISAR_ARISTA,

    /** Actualización exitosa de la distancia más corta hacia un nodo vecino. */
    MEJORA,

    /** Finalización del algoritmo tras procesar todos los nodos alcanzables (hito). */
    FIN
}

/**
 * Foto inmutable del estado del algoritmo Dijkstra en un instante dado de su ejecución.
 *
 * @property tipo Categoría del paso para la representación visual en la UI.
 * @property dist Copia inmutable del arreglo de distancias mínimas conocidas hasta el momento.
 * @property p Copia inmutable del arreglo de predecesores para reconstruir caminos.
 * @property cola Estado ordenado de la cola de prioridad (TreeSet de pares distancia a nodo).
 * @property nodoActual Nodo que se está procesando actualmente (extraído de la cola).
 * @property aristaActual Arista (origen, destino) que se está examinando.
 * @property candidata Nodo vecino candidato a mejorar su distancia.
 * @property mejora Indica si la arista examinada logró reducir la distancia al vecino.
 * @property parBorrado Par viejo (distanciaVieja, nodo) eliminado del set en una actualización (null si no existía).
 * @property extraidos Conjunto de nodos cuya distancia mínima final ya fue confirmada.
 * @property camino Camino desde el origen hasta el nodo recién extraído (solo en pasos EXTRAER).
 *   dijkstra() no conoce el destino: el camino final lo pinta la vista con reconstruirCamino.
 * @property descripcion Explicación textual en español detallando la acción ejecutada.
 * @property lineaCodigo Número de línea del pseudocódigo a resaltar en la UI.
 * @property esHito Indica si este paso representa un momento clave (ej. extracción de nodo o fin).
 */
data class PasoDijkstra(
    val tipo: TipoPasoDijkstra,
    val dist: List<Int>,
    val p: List<Int>,
    val cola: List<Pair<Int, Int>>,
    val nodoActual: Int?,
    val aristaActual: Pair<Int, Int>?,
    val candidata: Int?,
    val mejora: Boolean?,
    val parBorrado: Pair<Int, Int>?,
    val extraidos: Set<Int>,
    val camino: List<Int>,
    override val descripcion: String,
    override val lineaCodigo: Int,
    override val esHito: Boolean = false
) : PasoAnimacion

/**
 * Código de [Dijkstra.dijkstra] tal como se muestra en el panel de la animación (sin el parámetro
 * pasos). Cada paso guarda en `lineaCodigo` la línea (desde 1) que se acaba de ejecutar, usando
 * las constantes L_* de abajo para que código y pasos no se desfasen si se edita una línea.
 */
val CODIGO_DIJKSTRA: List<String> = listOf(
    "fun dijkstra(origen: Int) {",                                          // 1
    "    var nodo = origen",                                                 // 2
    "    p[nodo] = nodo; dist[nodo] = 0",                                    // 3
    "    val pq = sortedSetOf(compareBy({ it.first }, { it.second }))",      // 4
    "    pq.add(Pair(0, nodo))",                                             // 5
    "    while (pq.isNotEmpty()) {",                                         // 6
    "        val par = pq.first()",                                          // 7
    "        val distancia = par.first; nodo = par.second",                  // 8
    "        pq.remove(par)",                                                // 9
    "        for (vecino in G[nodo]) {",                                     // 10
    "            val nodoVecino = vecino.first; val peso = vecino.second",   // 11
    "            if (distancia + peso < dist[nodoVecino]) {",                // 12
    "                if (dist[nodoVecino] != Int.MAX_VALUE)",                // 13
    "                    pq.remove(Pair(dist[nodoVecino], nodoVecino))",     // 14
    "                dist[nodoVecino] = distancia + peso; p[nodoVecino] = nodo", // 15
    "                pq.add(Pair(dist[nodoVecino], nodoVecino))",            // 16
    "            }",                                                         // 17
    "        }",                                                             // 18
    "    }",                                                                 // 19
    "}"                                                                      // 20
)

/** Líneas de [CODIGO_DIJKSTRA] que resalta cada tipo de paso. */
internal const val L_INSERTAR_ORIGEN = 5
internal const val L_EXTRAER = 9
internal const val L_COMPARAR = 12
internal const val L_INSERTAR_NUEVO = 16
internal const val L_FIN = 20

/**
 * Implementación fiel del algoritmo de Dijkstra basada en el código de clase (Clase08-Dijkstra.cpp).
 *
 * Utiliza un [java.util.TreeSet] (vía [sortedSetOf]) para simular la estructura `std::set<pair<int,int>>` de C++,
 * manteniendo los nodos ordenados prioritariamente por distancia y desempatando por índice de nodo.
 *
 * @param G Grafo representado como lista de adyacencia, donde G[u] contiene pares (vecino, peso).
 * @param nombres Lista opcional con los nombres descriptivos de cada nodo (para la animación).
 */
class Dijkstra(
    val G: List<List<Pair<Int, Int>>>,
    val nombres: List<String> = List(G.size) { "Nodo $it" }
) {
    /** Arreglo de predecesores p[i] para reconstruir el camino más corto hacia i. */
    val p: MutableList<Int> = MutableList(G.size) { -1 }

    /** Arreglo de distancias mínimas dist[i] desde el nodo origen hacia i. */
    val dist: MutableList<Int> = MutableList(G.size) { Int.MAX_VALUE }

    /**
     * Ejecución del algoritmo de Dijkstra desde un nodo [origen].
     *
     * Si se provee la lista [pasos], registra en ella una secuencia inmutable de [PasoDijkstra]
     * para reproducir la animación en la UI sin alterar el resultado del algoritmo.
     *
     * @param origen Índice del nodo inicial (0 <= origen < G.size).
     * @param pasos Lista opcional donde se acumularán las fotos de cada estado.
     */
    fun dijkstra(origen: Int, pasos: MutableList<PasoDijkstra>? = null) {
        // Reinicialización de estructuras (equivalente a assign en C++)
        for (i in G.indices) {
            p[i] = -1
            dist[i] = Int.MAX_VALUE
        }

        var nodo = origen
        p[nodo] = nodo
        dist[nodo] = 0

        // set<pair<int,int>> pq en C++; ordena primero por distancia y luego por ID de nodo
        val pq = sortedSetOf(compareBy<Pair<Int, Int>>({ it.first }, { it.second }))
        pq.add(Pair(0, nodo))

        val extraidos = mutableSetOf<Int>()

        // Paso inicial: Registro de la configuración inicial
        pasos?.add(
            PasoDijkstra(
                tipo = TipoPasoDijkstra.INICIO,
                dist = dist.toList(),
                p = p.toList(),
                cola = pq.toList(),
                nodoActual = null,
                aristaActual = null,
                candidata = null,
                mejora = null,
                parBorrado = null,
                extraidos = extraidos.toSet(),
                camino = emptyList(),
                descripcion = "dist[${nombres[origen]}] = 0; se inserta (0, ${nombres[origen]}) en el set",
                lineaCodigo = L_INSERTAR_ORIGEN,
                esHito = false
            )
        )

        while (pq.isNotEmpty()) {
            val par = pq.first() // Elemento con menor distancia (equivalente a *pq.begin())
            val distancia = par.first
            nodo = par.second
            pq.remove(par) // Equivalente a pq.erase(pq.begin())
            extraidos.add(nodo)

            // Paso: Extracción del nodo con menor distancia estimada (Hito)
            pasos?.add(
                PasoDijkstra(
                    tipo = TipoPasoDijkstra.EXTRAER,
                    dist = dist.toList(),
                    p = p.toList(),
                    cola = pq.toList(),
                    nodoActual = nodo,
                    aristaActual = null,
                    candidata = null,
                    mejora = null,
                    parBorrado = null,
                    extraidos = extraidos.toSet(),
                    camino = reconstruirCamino(nodo),
                    descripcion = "Se extrae ($distancia, ${nombres[nodo]}): es el menor del set",
                    lineaCodigo = L_EXTRAER,
                    esHito = true
                )
            )

            // Relajación de las aristas del nodo actual
            for (vecino in G[nodo]) {
                val nodoVecino = vecino.first
                val peso = vecino.second
                val dActual = dist[nodoVecino]
                val nuevaDist = distancia + peso
                val esMejora = nuevaDist < dActual

                // Paso: Revisión de la arista candidata
                pasos?.add(
                    PasoDijkstra(
                        tipo = TipoPasoDijkstra.REVISAR_ARISTA,
                        dist = dist.toList(),
                        p = p.toList(),
                        cola = pq.toList(),
                        nodoActual = nodo,
                        aristaActual = Pair(nodo, nodoVecino),
                        candidata = nodoVecino,
                        mejora = esMejora,
                        parBorrado = null,
                        extraidos = extraidos.toSet(),
                        camino = emptyList(),
                        descripcion = if (esMejora) {
                            val viejoTexto = if (dActual == Int.MAX_VALUE) "∞" else dActual.toString()
                            "$distancia + $peso = $nuevaDist < $viejoTexto → mejora"
                        } else {
                            "$distancia + $peso = $nuevaDist ≥ $dActual → no mejora"
                        },
                        lineaCodigo = L_COMPARAR,
                        esHito = false
                    )
                )

                if (esMejora) {
                    var parViejo: Pair<Int, Int>? = null
                    if (dist[nodoVecino] != Int.MAX_VALUE) {
                        parViejo = Pair(dist[nodoVecino], nodoVecino)
                        pq.remove(parViejo) // Elimina la pareja obsoleta antes de actualizar
                    }
                    dist[nodoVecino] = nuevaDist
                    p[nodoVecino] = nodo
                    val parNuevo = Pair(dist[nodoVecino], nodoVecino)
                    pq.add(parNuevo)

                    // Paso: Confirmación del cambio de distancia
                    pasos?.add(
                        PasoDijkstra(
                            tipo = TipoPasoDijkstra.MEJORA,
                            dist = dist.toList(),
                            p = p.toList(),
                            cola = pq.toList(),
                            nodoActual = nodo,
                            aristaActual = Pair(nodo, nodoVecino),
                            candidata = nodoVecino,
                            mejora = true,
                            parBorrado = parViejo,
                            extraidos = extraidos.toSet(),
                            camino = emptyList(),
                            descripcion = if (parViejo != null) {
                                "Se reemplaza (${parViejo.first}, ${nombres[nodoVecino]}) por (${parNuevo.first}, ${nombres[nodoVecino]}) en el set"
                            } else {
                                "Se inserta (${parNuevo.first}, ${nombres[nodoVecino]}) en el set"
                            },
                            lineaCodigo = L_INSERTAR_NUEVO,
                            esHito = false
                        )
                    )
                }
            }
        }

        // Paso final: Terminación completa de Dijkstra
        pasos?.add(
            PasoDijkstra(
                tipo = TipoPasoDijkstra.FIN,
                dist = dist.toList(),
                p = p.toList(),
                cola = pq.toList(),
                nodoActual = null,
                aristaActual = null,
                candidata = null,
                mejora = null,
                parBorrado = null,
                extraidos = extraidos.toSet(),
                camino = emptyList(),
                descripcion = "Dijkstra finalizado. Todas las distancias mínimas han sido calculadas.",
                lineaCodigo = L_FIN,
                esHito = true
            )
        )
    }

    /**
     * Reconstruye la ruta mínima desde el nodo origen hacia [destino].
     *
     * Siguiendo la cadena de predecesores p[x] hasta llegar al origen (donde p[origen] == origen),
     * invierte el resultado para obtener el camino de origen a destino.
     *
     * @param destino Nodo final de la ruta.
     * @return Lista de nodos en orden desde origen a destino, o lista vacía si el destino es inalcanzable.
     */
    fun reconstruirCamino(destino: Int): List<Int> {
        if (dist[destino] == Int.MAX_VALUE) return emptyList()
        val camino = mutableListOf<Int>()
        var actual = destino
        while (true) {
            camino.add(actual)
            if (p[actual] == actual || p[actual] == -1) break
            actual = p[actual]
        }
        return camino.reversed()
    }
}

/**
 * Construye una lista de adyacencia para un grafo no dirigido a partir de una lista de aristas.
 *
 * Cada arista se representa como una [Triple] (origen, destino, peso).
 * Se requiere que todos los pesos sean estrictamente positivos (> 0).
 *
 * @param nodos Número total de vértices en el grafo.
 * @param aristas Lista de tripletas (u, v, peso).
 * @return Lista de adyacencia donde G[u] contiene pares (v, peso) y G[v] contiene pares (u, peso).
 * @throws IllegalArgumentException Si algún peso es <= 0.
 */
fun construirGrafo(nodos: Int, aristas: List<Triple<Int, Int, Int>>): List<List<Pair<Int, Int>>> {
    val G = List(nodos) { mutableListOf<Pair<Int, Int>>() }
    for (arista in aristas) {
        val u = arista.first
        val v = arista.second
        val peso = arista.third
        require(peso > 0) { "Dijkstra no admite pesos negativos ni cero en este proyecto" }
        G[u].add(Pair(v, peso))
        G[v].add(Pair(u, peso))
    }
    return G
}

/**
 * Calcula la matriz completa de distancias mínimas entre todos los pares de nodos (All-Pairs Shortest Path).
 *
 * Ejecuta el algoritmo de Dijkstra V veces (una vez desde cada nodo como origen).
 *
 * @param G Grafo representado como lista de adyacencia.
 * @return Matriz V x V donde matriz[i][j] es la distancia mínima del nodo i al nodo j.
 */
fun matrizDistancias(G: List<List<Pair<Int, Int>>>): List<List<Int>> {
    val matriz = mutableListOf<List<Int>>()
    for (i in G.indices) {
        val d = Dijkstra(G)
        d.dijkstra(i)
        matriz.add(d.dist.toList())
    }
    return matriz
}
