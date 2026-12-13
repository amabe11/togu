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
