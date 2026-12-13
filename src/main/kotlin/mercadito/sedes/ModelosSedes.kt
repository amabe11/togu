package mercadito.sedes

/**
 * Representa una sede del sistema de distribución.
 *
 * @property id Identificador único de la sede en la base de datos.
 * @property nombre Nombre de la sede.
 * @property x Posición X relativa en el lienzo (entre 0.0 y 1.0).
 * @property y Posición Y relativa en el lienzo (entre 0.0 y 1.0).
 */
data class Sede(
    val id: Int,
    val nombre: String,
    val x: Double,
    val y: Double
)

/**
 * Representa una ruta no dirigida de conexión entre dos sedes.
 *
 * Se almacena con [origenId] < [destinoId].
 *
 * @property id Identificador único de la ruta en la base de datos.
 * @property origenId ID de la sede origen (menor ID).
 * @property destinoId ID de la sede destino (mayor ID).
 * @property distancia Distancia o costo en kilómetros (> 0).
 */
data class Ruta(
    val id: Int,
    val origenId: Int,
    val destinoId: Int,
    val distancia: Int
)

/**
 * Contenedor del grafo completo de sedes y rutas listo para el cálculo y animación de Dijkstra.
 *
 * Las sedes se encuentran ordenadas por su ID en la lista [sedes]. El índice de cada sede
 * en la lista (0 a V-1) corresponde a su vértice en la lista de adyacencia [G].
 *
 * @property sedes Lista de sedes ordenadas por ID.
 * @property rutas Lista de rutas existentes en el sistema.
 * @property G Lista de adyacencia de Dijkstra (nodos numerados de 0 a sedes.size - 1).
 */
data class GrafoSedes(
    val sedes: List<Sede>,
    val rutas: List<Ruta>,
    val G: List<List<Pair<Int, Int>>>
) {
    /**
     * Retorna el índice 0..V-1 asignado a una sede en la matriz/grafo según su [sedeId].
     *
     * @param sedeId Identificador primario de la sede.
     * @return Índice entero de 0 a sedes.size - 1.
     * @throws IllegalArgumentException Si la sede no existe en este grafo.
     */
    fun indiceDe(sedeId: Int): Int {
        val idx = sedes.indexOfFirst { it.id == sedeId }
        require(idx != -1) { "No existe la sede con ID $sedeId en el grafo actual" }
        return idx
    }

    /**
     * Retorna la [Sede] asociada a una posición o vértice [indice] (0 a V-1).
     */
    fun sedeEn(indice: Int): Sede = sedes[indice]

    /**
     * Lista ordenada con los nombres de las sedes según su índice 0..V-1 en el grafo.
     */
    val nombres: List<String> get() = sedes.map { it.nombre }
}

/**
 * Resultado completo de la ruta más corta entre dos sedes, listo para mostrar y animar.
 *
 * Los índices de [distancias], [predecesores], [caminoNodos] y [caminoAristas] son posiciones
 * 0..V-1 en el [GrafoSedes] con el que se calculó; [origenId] y [destinoId] son ids de la BD.
 */
data class ResultadoCalculo(
    val origenId: Int,
    val destinoId: Int,
    val distancias: List<Int>,
    val predecesores: List<Int>,
    val caminoNodos: List<Int>,
    val caminoAristas: Set<Pair<Int, Int>>,
    val distanciaTotal: Int,
    val pasos: List<PasoDijkstra>
)

/**
 * Ejecuta Dijkstra desde la sede [origenId] (registrando los pasos de la animación) y arma el
 * camino hasta [destinoId].
 *
 * Las sedes se eligen por id (lo que guarda la UI), pero Dijkstra trabaja con posiciones 0..V-1.
 * Toda la conversión se hace aquí con [GrafoSedes.indiceDe]: usar un id como posición daba la
 * sede equivocada o un IndexOutOfBounds.
 *
 * @return null si el origen o el destino ya no existen en [grafo] (por ejemplo, se eliminaron).
 */
fun calcularRuta(grafo: GrafoSedes, origenId: Int, destinoId: Int): ResultadoCalculo? {
    val idxOrigen = grafo.sedes.indexOfFirst { it.id == origenId }
    val idxDestino = grafo.sedes.indexOfFirst { it.id == destinoId }
    if (idxOrigen == -1 || idxDestino == -1) return null

    val solver = Dijkstra(grafo.G, grafo.nombres)
    val pasos = mutableListOf<PasoDijkstra>()
    solver.dijkstra(idxOrigen, pasos)
    val camino = solver.reconstruirCamino(idxDestino)

    // Cada arista del camino en los dos sentidos, porque el grafo es no dirigido.
    val aristas = mutableSetOf<Pair<Int, Int>>()
    for (k in 0 until camino.size - 1) {
        aristas.add(Pair(camino[k], camino[k + 1]))
        aristas.add(Pair(camino[k + 1], camino[k]))
    }

    return ResultadoCalculo(
        origenId = origenId,
        destinoId = destinoId,
        distancias = solver.dist.toList(),
        predecesores = solver.p.toList(),
        caminoNodos = camino,
        caminoAristas = aristas,
        distanciaTotal = solver.dist[idxDestino],
        pasos = pasos
    )
}

/**
 * Nombre corto para tablas angostas: "Almacén Central" → "Almacén", "Sede Norte" → "Norte".
 * Sin esto, en columnas chicas todas las filas se veían como "Sede".
 */
fun nombreCorto(nombre: String): String = when {
    nombre.startsWith("Almacén", ignoreCase = true) -> "Almacén"
    nombre.startsWith("Sede ", ignoreCase = true) -> nombre.substring(5).trim()
    else -> nombre.take(10)
}
