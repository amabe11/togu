package mercadito.sedes

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DijkstraTest {

    private fun crearGrafoEjemplo(): List<List<Pair<Int, Int>>> {
        val aristas = listOf(
            Triple(0, 1, 4),
            Triple(0, 2, 2),
            Triple(1, 2, 1),
            Triple(1, 3, 5),
            Triple(2, 3, 8),
            Triple(2, 5, 10),
            Triple(3, 4, 3),
            Triple(3, 5, 2),
            Triple(4, 5, 6)
        )
        return construirGrafo(6, aristas)
    }

    @Test
    fun `dijkstra calcula distancias y predecesores correctos desde origen 0`() {
        val G = crearGrafoEjemplo()
        val nombres = listOf("Almacén Central", "Sede Norte", "Sede Sur", "Sede Centro", "Sede Este", "Sede Feria")
        val d = Dijkstra(G, nombres)

        d.dijkstra(0)

        assertEquals(listOf(0, 3, 2, 8, 11, 10), d.dist)
        assertEquals(listOf(0, 2, 0, 1, 3, 3), d.p)
        assertEquals(listOf(0, 2, 1, 3, 4), d.reconstruirCamino(4))
    }

    @Test
    fun `animacion registra los pasos correctos y desempata orden de extraccion`() {
        val G = crearGrafoEjemplo()
        val nombres = listOf("Almacén Central", "Sede Norte", "Sede Sur", "Sede Centro", "Sede Este", "Sede Feria")
        val d = Dijkstra(G, nombres)
        val pasos = mutableListOf<PasoDijkstra>()

        d.dijkstra(0, pasos)

        val extraidos = pasos.filter { it.tipo == TipoPasoDijkstra.EXTRAER }.map { it.nodoActual }
        assertEquals(listOf(0, 2, 1, 3, 5, 4), extraidos)

        val mejorasConBorrado = pasos.filter { it.tipo == TipoPasoDijkstra.MEJORA && it.parBorrado != null }
        assertEquals(3, mejorasConBorrado.size)
    }

    @Test
    fun `matrizDistancias genera distancias completas y simetricas`() {
        val G = crearGrafoEjemplo()
        val matriz = matrizDistancias(G)

        val esperada = listOf(
            listOf(0, 3, 2, 8, 11, 10),
            listOf(3, 0, 1, 5, 8, 7),
            listOf(2, 1, 0, 6, 9, 8),
            listOf(8, 5, 6, 0, 3, 2),
            listOf(11, 8, 9, 3, 0, 5),
            listOf(10, 7, 8, 2, 5, 0)
        )

        assertEquals(esperada, matriz)

        // Verificar simetría de la matriz
        for (i in matriz.indices) {
            for (j in matriz.indices) {
                assertEquals(matriz[i][j], matriz[j][i], "Matriz no es simétrica en ($i, $j)")
            }
        }
    }

    @Test
    fun `nodo aislado mantiene distancia infinita y predecesor invalido`() {
        val aristas = listOf(
            Triple(0, 1, 4),
            Triple(0, 2, 2),
            Triple(1, 2, 1),
            Triple(1, 3, 5),
            Triple(2, 3, 8),
            Triple(2, 5, 10),
            Triple(3, 4, 3),
            Triple(3, 5, 2),
            Triple(4, 5, 6)
        )
        val G = construirGrafo(7, aristas) // El nodo 6 queda aislado
        val d = Dijkstra(G)

        d.dijkstra(0)

        assertEquals(Int.MAX_VALUE, d.dist[6])
        assertEquals(-1, d.p[6])
        assertTrue(d.reconstruirCamino(6).isEmpty())
    }

    @Test
    fun `ejecucion con y sin pasos produce el mismo resultado`() {
        val G = crearGrafoEjemplo()
        val d1 = Dijkstra(G)
        val d2 = Dijkstra(G)
        val pasos = mutableListOf<PasoDijkstra>()

        d1.dijkstra(0, null)
        d2.dijkstra(0, pasos)

        assertEquals(d1.dist, d2.dist)
        assertEquals(d1.p, d2.p)
    }

    @Test
    fun `construirGrafo con pesos no positivos lanza IllegalArgumentException`() {
        assertFailsWith<IllegalArgumentException> {
            construirGrafo(3, listOf(Triple(0, 1, 0)))
        }

        assertFailsWith<IllegalArgumentException> {
            construirGrafo(3, listOf(Triple(0, 1, -5)))
        }
    }

    @Test
    fun `prueba aleatoria contra Floyd-Warshall en 200 grafos`() {
        val random = Random(42)

        repeat(200) {
            val numNodos = random.nextInt(2, 10)
            val aristas = mutableListOf<Triple<Int, Int, Int>>()

            for (i in 0 until numNodos) {
                for (j in i + 1 until numNodos) {
                    if (random.nextDouble() < 0.4) {
                        val peso = random.nextInt(1, 50)
                        aristas.add(Triple(i, j, peso))
                    }
                }
            }

            val G = construirGrafo(numNodos, aristas)
            val matrizDijkstra = matrizDistancias(G)
            val matrizFloyd = floydWarshall(numNodos, aristas)

            assertEquals(matrizFloyd, matrizDijkstra, "Divergencia con Floyd-Warshall en la prueba $it")
        }
    }

    private fun floydWarshall(nodos: Int, aristas: List<Triple<Int, Int, Int>>): List<List<Int>> {
        val dist = Array(nodos) { IntArray(nodos) { Int.MAX_VALUE } }

        for (i in 0 until nodos) {
            dist[i][i] = 0
        }

        for (arista in aristas) {
            val u = arista.first
            val v = arista.second
            val w = arista.third
            dist[u][v] = w
            dist[v][u] = w
        }

        for (k in 0 until nodos) {
            for (i in 0 until nodos) {
                for (j in 0 until nodos) {
                    if (dist[i][k] != Int.MAX_VALUE && dist[k][j] != Int.MAX_VALUE) {
                        val pos = dist[i][k] + dist[k][j]
                        if (pos < dist[i][j]) {
                            dist[i][j] = pos
                        }
                    }
                }
            }
        }

        return dist.map { fila -> fila.toList() }
    }

    @Test
    fun `grafo de un solo nodo`() {
        val d = Dijkstra(construirGrafo(1, emptyList()))
        val pasos = mutableListOf<PasoDijkstra>()

        d.dijkstra(0, pasos)

        assertEquals(listOf(0), d.dist)
        assertEquals(listOf(0), d.p)
        assertEquals(listOf(0), d.reconstruirCamino(0))
        assertEquals(
            listOf(TipoPasoDijkstra.INICIO, TipoPasoDijkstra.EXTRAER, TipoPasoDijkstra.FIN),
            pasos.map { it.tipo }
        )
    }

    @Test
    fun `el camino al propio origen es solo el origen`() {
        val d = Dijkstra(crearGrafoEjemplo())
        d.dijkstra(3)
        assertEquals(listOf(3), d.reconstruirCamino(3))
    }

    @Test
    fun `cada nodo alcanzable se extrae exactamente una vez`() {
        val random = Random(7)
        repeat(100) {
            val n = random.nextInt(1, 10)
            val aristas = (0 until random.nextInt(0, n * 2 + 1)).mapNotNull {
                val u = random.nextInt(n)
                val v = random.nextInt(n)
                if (u == v) null else Triple(u, v, random.nextInt(1, 20))
            }
            val d = Dijkstra(construirGrafo(n, aristas))
            val pasos = mutableListOf<PasoDijkstra>()
            d.dijkstra(0, pasos)

            val extraidos = pasos.filter { it.tipo == TipoPasoDijkstra.EXTRAER }.map { it.nodoActual }
            val alcanzables = d.dist.indices.filter { d.dist[it] != Int.MAX_VALUE }
            assertEquals(alcanzables.size, extraidos.size, "Algún nodo se extrajo más de una vez")
            assertEquals(alcanzables.toSet(), extraidos.toSet())
        }
    }

    @Test
    fun `cada paso resalta la linea de codigo que se acaba de ejecutar`() {
        val pasos = mutableListOf<PasoDijkstra>()
        Dijkstra(crearGrafoEjemplo()).dijkstra(0, pasos)

        // Texto que debe tener la línea resaltada por cada tipo de paso (lineaCodigo cuenta desde 1).
        val esperado = mapOf(
            TipoPasoDijkstra.INICIO to "pq.add(Pair(0, nodo))",
            TipoPasoDijkstra.EXTRAER to "pq.remove(par)",
            TipoPasoDijkstra.REVISAR_ARISTA to "if (distancia + peso < dist[nodoVecino])",
            TipoPasoDijkstra.MEJORA to "pq.add(Pair(dist[nodoVecino], nodoVecino))"
        )
        for (paso in pasos) {
            val linea = CODIGO_DIJKSTRA[paso.lineaCodigo - 1]
            val texto = esperado[paso.tipo] ?: continue
            assertTrue(texto in linea, "El paso ${paso.tipo} resalta \"$linea\"")
        }
        assertEquals(CODIGO_DIJKSTRA.size, pasos.last().lineaCodigo)
    }
}
