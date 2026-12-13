package mercadito.envios

import mercadito.animacion.PasoAnimacion

/**
 * Representa el resultado de una iteración en la búsqueda binaria.
 */
data class IteracionBusqueda(
    val izq: Int,
    val der: Int,
    val mid: Int,
    val diasNecesarios: Int,
    val factible: Boolean
)

/**
 * Foto inmutable del estado del algoritmo de búsqueda binaria en un instante de su ejecución.
 *
 * @property izq Límite inferior actual del rango de búsqueda.
 * @property der Límite superior actual del rango de búsqueda.
 * @property mid Capacidad media evaluada en esta iteración (null al inicio).
 * @property asignacion Lista de días asignados a cada paquete en el paso actual (0 si no se ha asignado).
 * @property diasUsados Días utilizados en la simulación actual (null si no aplica).
 * @property factible Indica si la capacidad evaluada es factible para cumplir con el límite de días.
 * @property iteraciones Historial de iteraciones de búsqueda binaria completadas hasta el momento.
 * @property respuesta Resultado final de la capacidad mínima calculada (null si aún no termina).
 * @property descripcion Texto explicativo del paso actual.
 * @property lineaCodigo Número de línea del pseudocódigo resaltada (1-based).
 * @property esHito true si es un momento clave de la ejecución (inicio, decisión de iteración, o fin).
 */
data class PasoBusqueda(
    val izq: Int,
    val der: Int,
    val mid: Int?,
    val asignacion: List<Int>,
    val diasUsados: Int?,
    val factible: Boolean?,
    val iteraciones: List<IteracionBusqueda>,
    val respuesta: Int?,
    override val descripcion: String,
    override val lineaCodigo: Int,
    override val esHito: Boolean = false
) : PasoAnimacion

/**
 * Código Kotlin de referencia que se muestra en el panel de animación.
 * El índice de cada línea (1-based) se corresponde con [PasoBusqueda.lineaCodigo]; los pasos usan
 * las constantes L_* de abajo para que código y pasos no se desfasen si se edita una línea.
 */
val CODIGO_BUSQUEDA: List<String> = listOf(
    "fun factibilidad(capacidad: Int): Boolean {",           // 1
    "    if (pesos.any { it > capacidad }) return false",    // 2
    "    var diasUsados = 1",                               // 3
    "    var carga = 0",                                    // 4
    "    for (peso in pesos) {",                            // 5
    "        if (carga + peso > capacidad) {",              // 6
    "            diasUsados++",                             // 7
    "            carga = 0",                                // 8
    "            if (diasUsados > dias) return false",      // 9
    "        }",                                            // 10
    "        carga += peso",                                // 11
    "    }",                                                // 12
    "    return diasUsados <= dias",                        // 13
    "}",                                                    // 14
    "",                                                     // 15
    "fun obtenerRespuesta(A: Int, B: Int): Int {",           // 16
    "    var izq = A",                                      // 17
    "    var der = B",                                      // 18
    "    while (izq < der) {",                              // 19
    "        val mid = (izq + der) / 2",                    // 20
    "        if (factibilidad(mid)) der = mid",             // 21
    "        else izq = mid + 1",                           // 22
    "    }",                                                // 23
    "    return izq",                                       // 24
    "}"                                                     // 25
)

/** Líneas de [CODIGO_BUSQUEDA] que resalta cada paso. */
internal const val L_PAQUETE_NO_CABE = 2
internal const val L_NUEVO_DIA = 7
internal const val L_EXCEDE_DIAS = 9
internal const val L_CARGAR = 11
internal const val L_WHILE = 19
internal const val L_MID = 20
internal const val L_FACTIBLE = 21
internal const val L_NO_FACTIBLE = 22
internal const val L_RESPUESTA = 24

/*
 * EXPLICACIÓN DE MONOTONICIDAD:
 * La función factibilidad(capacidad) es MONÓTONA respecto a la capacidad del camión.
 * Si una capacidad C es factible (permite despachar todos los paquetes en D días o menos),
 * entonces cualquier capacidad mayor C' > C también será factible, ya que un camión de
 * mayor capacidad podrá transportar como mínimo los mismos paquetes por día o más.
 *
 * Por la propiedad de monotonicidad, el espacio de búsqueda tiene la forma:
 * [false, false, ..., false, true, true, ..., true]
 *
 * La menor capacidad válida corresponde al primer valor 'true' de este arreglo implícito,
 * lo cual nos permite aplicar Búsqueda Binaria sobre la respuesta para encontrar dicho
 * punto de transición en tiempo O(N log(suma(pesos))).
 */

/**
 * Algoritmo de capacidad mínima de envío mediante Búsqueda Binaria sobre la respuesta.
 * Replicación fiel de BusquedaBinaria.cpp adaptada al contexto de despachos de paquetes.
 *
 * @property pesos Lista de pesos de los paquetes a despachar en el orden dado.
 * @property dias Número máximo de días disponibles para realizar el despacho.
 */
class CapacidadMinima(val pesos: List<Int>, val dias: Int) {

    init {
        require(pesos.isNotEmpty()) { "La lista de pesos no puede estar vacia" }
        require(pesos.all { it > 0 }) { "Todos los pesos deben ser mayores a 0" }
        require(dias >= 1) { "El numero de dias debe ser al menos 1" }
    }

    /**
     * Evalúa si una [capacidad] dada permite despachar todos los paquetes en [dias] o menos.
     * Recorrido voraz en el orden original de la cola.
     * Si [pasos] no es null, registra la animación del recorrido paso a paso.
     */
    fun factibilidad(
        capacidad: Int,
        pasos: MutableList<PasoBusqueda>? = null,
        izq: Int = 0,
        der: Int = 0,
        iteraciones: List<IteracionBusqueda> = emptyList()
    ): Boolean {
        // Un paquete no se puede partir: si pesa más que la capacidad, ningún reparto sirve.
        // En el .cpp de las ánforas no hace falta, porque una población sí se reparte en varias
        // ánforas. Desde resolver() nunca se cumple (A = máx(pesos), así que mid >= máx), pero
        // deja a factibilidad correcta por sí sola (por ejemplo, en los tests).
        if (pesos.any { it > capacidad }) {
            pasos?.add(
                PasoBusqueda(
                    izq = izq,
                    der = der,
                    mid = capacidad,
                    asignacion = List(pesos.size) { 0 },
                    diasUsados = null,
                    factible = false,
                    iteraciones = iteraciones,
                    respuesta = null,
                    descripcion = "Hay un paquete de mas de $capacidad kg: no entra en ningun dia",
                    lineaCodigo = L_PAQUETE_NO_CABE,
                    esHito = false
                )
            )
            return false
        }

        var diasUsados = 1
        var carga = 0
        val asignacionParcial = MutableList(pesos.size) { 0 }

        for (i in pesos.indices) {
            val peso = pesos[i]
            val cargaPrevia = carga
            var cambioDia = false

            if (carga + peso > capacidad) {
                diasUsados++
                carga = 0
                cambioDia = true

                if (diasUsados > dias) {
                    if (pasos != null) {
                        asignacionParcial[i] = diasUsados
                        pasos.add(
                            PasoBusqueda(
                                izq = izq,
                                der = der,
                                mid = capacidad,
                                asignacion = asignacionParcial.toList(),
                                diasUsados = diasUsados,
                                factible = false,
                                iteraciones = iteraciones,
                                respuesta = null,
                                descripcion = "Paquete ${i + 1} ($peso kg) requiere dia $diasUsados > $dias permitidos -> capacidad $capacidad kg insuficiente",
                                lineaCodigo = L_EXCEDE_DIAS,
                                esHito = false
                            )
                        )
                    }
                    return false
                }
            }

            carga += peso
            asignacionParcial[i] = diasUsados

            if (pasos != null) {
                val desc = if (cambioDia) {
                    "Paquete ${i + 1} ($peso kg) no entra: $cargaPrevia + $peso > $capacidad kg -> empieza el dia $diasUsados"
                } else {
                    "Paquete ${i + 1} ($peso kg) entra en el dia $diasUsados (carga: $carga kg)"
                }
                pasos.add(
                    PasoBusqueda(
                        izq = izq,
                        der = der,
                        mid = capacidad,
                        asignacion = asignacionParcial.toList(),
                        diasUsados = diasUsados,
                        factible = null,
                        iteraciones = iteraciones,
                        respuesta = null,
                        descripcion = desc,
                        lineaCodigo = if (cambioDia) L_NUEVO_DIA else L_CARGAR,
                        esHito = false
                    )
                )
            }
        }

        return diasUsados <= dias
    }

    /**
     * Calcula la cantidad total de días necesarios para despachar todos los paquetes
     * con la [capacidad] dada, sin aplicar poda anticipada (para mostrar en la UI).
     */
    fun diasNecesarios(capacidad: Int): Int {
        if (pesos.any { it > capacidad }) return Int.MAX_VALUE
        var diasUsados = 1
        var carga = 0
        for (peso in pesos) {
            if (carga + peso > capacidad) {
                diasUsados++
                carga = 0
            }
            carga += peso
        }
        return diasUsados
    }

    /**
     * Determina el día asignado a cada paquete (1..N) para la [capacidad] dada,
     * sin aplicar poda anticipada (para mostrar en la UI).
     */
    fun asignacionDias(capacidad: Int): List<Int> {
        if (pesos.any { it > capacidad }) return List(pesos.size) { 0 }
        val res = MutableList(pesos.size) { 0 }
        var diasUsados = 1
        var carga = 0
        for (i in pesos.indices) {
            val peso = pesos[i]
            if (carga + peso > capacidad) {
                diasUsados++
                carga = 0
            }
            carga += peso
            res[i] = diasUsados
        }
        return res
    }

    /**
     * Encuentra la capacidad mínima óptima mediante Búsqueda Binaria entre los límites [A] y [B].
     * Mantiene la misma estructura que `obtener_respuesta` en BusquedaBinaria.cpp.
     */
    fun obtenerRespuesta(A: Int, B: Int, pasos: MutableList<PasoBusqueda>? = null): Int {
        var izq = A
        var der = B
        val historialIteraciones = mutableListOf<IteracionBusqueda>()

        pasos?.add(
            PasoBusqueda(
                izq = izq,
                der = der,
                mid = null,
                asignacion = List(pesos.size) { 0 },
                diasUsados = null,
                factible = null,
                iteraciones = emptyList(),
                respuesta = null,
                descripcion = "Universo de soluciones [$izq, $der]",
                lineaCodigo = L_WHILE,
                esHito = true
            )
        )

        while (izq < der) {
            val mid = (izq + der) / 2

            pasos?.add(
                PasoBusqueda(
                    izq = izq,
                    der = der,
                    mid = mid,
                    asignacion = List(pesos.size) { 0 },
                    diasUsados = null,
                    factible = null,
                    iteraciones = historialIteraciones.toList(),
                    respuesta = null,
                    descripcion = "mid = ($izq + $der) / 2 = $mid",
                    lineaCodigo = L_MID,
                    esHito = false
                )
            )

            val esFactible = factibilidad(mid, pasos, izq, der, historialIteraciones.toList())

            // La decisión sale SOLO de factibilidad(mid), igual que en el .cpp. Para la tabla y el
            // gráfico se guarda además cuántos días necesitaría mid sin la poda (factibilidad se
            // detiene apenas pasa de D). Es información complementaria: se calcula solo si hay
            // animación, así que sin pasos el algoritmo es exactamente el de la clase.
            if (pasos != null) {
                historialIteraciones.add(IteracionBusqueda(izq, der, mid, diasNecesarios(mid), esFactible))
            }

            if (esFactible) {
                der = mid
                pasos?.add(
                    PasoBusqueda(
                        izq = izq,
                        der = der,
                        mid = mid,
                        asignacion = asignacionDias(mid),
                        diasUsados = historialIteraciones.last().diasNecesarios,
                        factible = true,
                        iteraciones = historialIteraciones.toList(),
                        respuesta = null,
                        descripcion = "✔ $mid es factible (${historialIteraciones.last().diasNecesarios} dias <= $dias) -> der = mid",
                        lineaCodigo = L_FACTIBLE,
                        esHito = true
                    )
                )
            } else {
                izq = mid + 1
                pasos?.add(
                    PasoBusqueda(
                        izq = izq,
                        der = der,
                        mid = mid,
                        asignacion = asignacionDias(mid),
                        diasUsados = historialIteraciones.last().diasNecesarios,
                        factible = false,
                        iteraciones = historialIteraciones.toList(),
                        respuesta = null,
                        descripcion = "✘ $mid no es factible (${historialIteraciones.last().diasNecesarios} dias > $dias) -> izq = mid + 1",
                        lineaCodigo = L_NO_FACTIBLE,
                        esHito = true
                    )
                )
            }
        }

        pasos?.add(
            PasoBusqueda(
                izq = izq,
                der = der,
                mid = izq,
                asignacion = asignacionDias(izq),
                diasUsados = diasNecesarios(izq),
                factible = true,
                iteraciones = historialIteraciones.toList(),
                respuesta = izq,
                descripcion = "izq == der == $izq -> capacidad minima = $izq kg",
                lineaCodigo = L_RESPUESTA,
                esHito = true
            )
        )

        return izq
    }

    /**
     * Resuelve el problema calculando la capacidad mínima requerida.
     * A = peso máximo, porque con menos el paquete más pesado nunca entra;
     * B = suma de todos los pesos, porque con esa capacidad todo cabe en 1 solo día.
     */
    fun resolver(pasos: MutableList<PasoBusqueda>? = null): Int {
        val maxPeso = pesos.maxOrNull() ?: 0
        val sumaPesos = pesos.sum()
        return obtenerRespuesta(maxPeso, sumaPesos, pasos)
    }
}
