package mercadito.sedes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import mercadito.animacion.ColoresAnimacion
import mercadito.animacion.ItemLeyenda
import mercadito.animacion.PlantillaVisualizacion
import mercadito.animacion.rememberControladorAnimacion

/**
 * Vista de animación interactiva del algoritmo de Dijkstra sobre el grafo de sedes.
 *
 * Utiliza [PlantillaVisualizacion] y el [ControladorAnimacion] para reproducir paso a paso
 * la relajación de aristas, el estado del TreeSet (cola de prioridad) y el árbol de predecesores.
 *
 * @param pasos Pasos de la ejecución real de [Dijkstra.dijkstra] (vacío si aún no se calculó).
 * @param caminoFinal Camino origen → destino (posiciones 0..V-1) que se pinta en el último paso.
 *   dijkstra() no conoce el destino, así que el camino llega desde la pantalla.
 */
@Composable
fun VistaDijkstra(
    grafo: GrafoSedes,
    origenSedeId: Int?,
    pasos: List<PasoDijkstra>,
    caminoFinal: List<Int>,
    modifier: Modifier = Modifier
) {
    val controlador = rememberControladorAnimacion<PasoDijkstra>()

    // Se carga siempre, también una lista vacía: si no, al limpiar el resultado el
    // controlador seguía mostrando los pasos de un cálculo anterior.
    LaunchedEffect(pasos) {
        controlador.cargar(pasos, reproducir = false)
    }

    // Aristas del camino final en los dos sentidos (el grafo es no dirigido).
    val aristasCamino = remember(caminoFinal) {
        caminoFinal.zipWithNext().flatMap { (u, v) -> listOf(u to v, v to u) }.toSet()
    }

    val origenNombre = grafo.sedes.find { it.id == origenSedeId }?.nombre
    val titulo = if (origenNombre != null) "Dijkstra desde $origenNombre" else "Dijkstra (calcula una ruta primero)"

    val leyenda = listOf(
        ItemLeyenda(ColoresAnimacion.ACTUAL, "Nodo actual / arista que se relaja"),
        ItemLeyenda(ColoresAnimacion.ACEPTADO, "Finalizado / mejora"),
        ItemLeyenda(ColoresAnimacion.PARCIAL, "En la cola (set)"),
        ItemLeyenda(ColoresAnimacion.DESCARTADO, "No mejora / par borrado"),
        ItemLeyenda(ColoresAnimacion.INACTIVO, "No alcanzado"),
        ItemLeyenda(ColoresAnimacion.CAMINO, "Camino final")
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Solo el botón: el título ya lo muestra la plantilla.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (pasos.isEmpty()) {
                Text(
                    "Elige origen y destino y pulsa \"Calcular\" para generar la animación.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = { controlador.cargar(pasos, reproducir = true) },
                enabled = pasos.isNotEmpty()
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Animar")
            }
        }

        PlantillaVisualizacion(
            controlador = controlador,
            titulo = titulo,
            lineasCodigo = CODIGO_DIJKSTRA,
            leyenda = leyenda,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            anchoPanelLateral = 300.dp,
            panelExtra = { paso ->
                PanelExtraDijkstra(paso = paso, grafo = grafo)
            }
        ) { paso ->
            // Un paso calculado con otro grafo (otra cantidad de sedes) no se dibuja:
            // sus listas no corresponden a las posiciones actuales.
            val pasoValido = paso?.takeIf { it.dist.size == grafo.sedes.size }
            // El camino final se pinta en el paso FIN, cuando todas las distancias ya son definitivas.
            val enFin = pasoValido?.tipo == TipoPasoDijkstra.FIN

            VistaGrafo(
                grafo = grafo,
                modifier = Modifier.fillMaxSize(),
                colorNodo = { idx ->
                    when {
                        pasoValido == null -> ColoresAnimacion.INACTIVO
                        enFin && idx in caminoFinal -> ColoresAnimacion.CAMINO
                        pasoValido.nodoActual == idx -> ColoresAnimacion.ACTUAL
                        idx in pasoValido.extraidos -> ColoresAnimacion.ACEPTADO
                        pasoValido.cola.any { it.second == idx } -> ColoresAnimacion.PARCIAL
                        else -> ColoresAnimacion.INACTIVO
                    }
                },
                colorArista = { a, b ->
                    when (estadoArista(pasoValido, a, b, enFin, aristasCamino)) {
                        EstadoArista.RELAJANDO -> ColoresAnimacion.ACTUAL
                        EstadoArista.MEJORA -> ColoresAnimacion.ACEPTADO
                        EstadoArista.NO_MEJORA -> ColoresAnimacion.DESCARTADO
                        EstadoArista.CAMINO -> ColoresAnimacion.CAMINO
                        EstadoArista.ARBOL -> ColoresAnimacion.ACEPTADO.copy(alpha = 0.5f)
                        EstadoArista.NORMAL -> ColoresAnimacion.INACTIVO
                    }
                },
                grosorArista = { a, b ->
                    when (estadoArista(pasoValido, a, b, enFin, aristasCamino)) {
                        EstadoArista.RELAJANDO, EstadoArista.MEJORA, EstadoArista.NO_MEJORA, EstadoArista.CAMINO -> 6f
                        EstadoArista.ARBOL -> 4.5f
                        EstadoArista.NORMAL -> 3f
                    }
                },
                etiquetaNodo = { idx ->
                    val dVal = pasoValido?.dist?.get(idx) ?: Int.MAX_VALUE
                    if (dVal == Int.MAX_VALUE) "d = ∞" else "d = $dVal km"
                },
                nodoResaltado = pasoValido?.nodoActual
            )
        }
    }
}

/** Cómo se dibuja una arista en un paso de la animación. */
private enum class EstadoArista { RELAJANDO, MEJORA, NO_MEJORA, CAMINO, ARBOL, NORMAL }

/**
 * Decide el estado de la arista (a, b) en el [paso]:
 * - la arista que se revisa: azul mientras se compara (REVISAR_ARISTA que sí mejora), verde en el
 *   paso MEJORA y roja si no mejora. Así se ve primero "se relaja" y después el resultado;
 * - en el paso FIN, las aristas del camino final;
 * - antes del FIN, las aristas del árbol de predecesores (p[v] = u), en verde tenue.
 */
private fun estadoArista(
    paso: PasoDijkstra?,
    a: Int,
    b: Int,
    enFin: Boolean,
    aristasCamino: Set<Pair<Int, Int>>
): EstadoArista {
    if (paso == null) return EstadoArista.NORMAL
    val revisada = paso.aristaActual
    val esRevisada = revisada != null &&
        ((revisada.first == a && revisada.second == b) || (revisada.first == b && revisada.second == a))
    return when {
        esRevisada && paso.mejora == false -> EstadoArista.NO_MEJORA
        esRevisada && paso.tipo == TipoPasoDijkstra.MEJORA -> EstadoArista.MEJORA
        esRevisada -> EstadoArista.RELAJANDO
        enFin -> if ((a to b) in aristasCamino) EstadoArista.CAMINO else EstadoArista.NORMAL
        // p[origen] = origen, así que el origen nunca forma una arista consigo mismo.
        (paso.p[b] == a && a != b) || (paso.p[a] == b && a != b) -> EstadoArista.ARBOL
        else -> EstadoArista.NORMAL
    }
}

/**
 * Panel inferior extra con la representación detallada de la cola de prioridad (TreeSet)
 * y la tabla de distancias y predecesores en el paso actual.
 */
@Composable
private fun PanelExtraDijkstra(
    paso: PasoDijkstra?,
    grafo: GrafoSedes,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Columna 1: Cola de prioridad (Set)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.weight(1f).fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                Text(
                    "Cola de prioridad (TreeSet)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ColoresAnimacion.ACTUAL
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp))

                if (paso == null || paso.cola.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("(Cola vacía)", style = MaterialTheme.typography.bodySmall, color = ColoresAnimacion.INACTIVO)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Muestra disminución de clave si hubo parBorrado
                        val borrado = paso.parBorrado
                        if (borrado != null) {
                            val nomB = grafo.sedes.getOrNull(borrado.second)?.nombre ?: "Nodo ${borrado.second}"
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "- Borrado: (${borrado.first} km, $nomB)",
                                    style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                    color = ColoresAnimacion.DESCARTADO,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // En un paso MEJORA, el par recién insertado (dist[candidata], candidata) va en verde:
                        // junto con el par borrado tachado, así se ve el "decrease-key" del set.
                        val parNuevo = paso.candidata
                            ?.takeIf { paso.tipo == TipoPasoDijkstra.MEJORA }
                            ?.let { Pair(paso.dist[it], it) }

                        // Lista de pares en la cola
                        paso.cola.forEachIndexed { i, par ->
                            val distVal = par.first
                            val nIdx = par.second
                            val nomSede = grafo.sedes.getOrNull(nIdx)?.nombre ?: "Nodo $nIdx"
                            val esPrimero = i == 0
                            val esNuevo = par == parNuevo

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (esPrimero) ColoresAnimacion.ACTUAL.copy(alpha = 0.15f) else Color.Transparent,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (esNuevo) "+ ($distVal km, $nomSede)" else "($distVal km, $nomSede)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (esPrimero || esNuevo) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        esNuevo -> ColoresAnimacion.ACEPTADO
                                        esPrimero -> ColoresAnimacion.ACTUAL
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (esPrimero) {
                                    Text(
                                        "siguiente en salir",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ColoresAnimacion.ACTUAL,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Columna 2: Tabla dist / p
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.weight(1f).fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                Text(
                    "Tabla de distancias y predecesores",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ColoresAnimacion.ACTUAL
                )
                HorizontalDivider(Modifier.padding(vertical = 4.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Sede", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.2f))
                    Text("dist", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                    Text("p", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.2f))
                }
                HorizontalDivider(Modifier.padding(vertical = 2.dp))

                if (paso == null || paso.dist.size != grafo.sedes.size) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("(Sin datos)", style = MaterialTheme.typography.bodySmall, color = ColoresAnimacion.INACTIVO)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (i in grafo.sedes.indices) {
                            val sedeNom = grafo.sedes[i].nombre
                            val dVal = paso.dist[i]
                            val dTexto = if (dVal == Int.MAX_VALUE) "∞" else "$dVal km"
                            val pIdx = paso.p[i]
                            val pTexto = if (pIdx == -1) "-" else grafo.sedes.getOrNull(pIdx)?.nombre ?: "-"

                            // Fila que cambió en este paso: dist/p del vecino mejorado, o el nodo recién extraído.
                            val esModificado = (paso.tipo == TipoPasoDijkstra.MEJORA && i == paso.candidata) ||
                                (paso.tipo == TipoPasoDijkstra.EXTRAER && i == paso.nodoActual)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (esModificado) ColoresAnimacion.PARCIAL.copy(alpha = 0.25f) else Color.Transparent,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(sedeNom, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f), maxLines = 1)
                                Text(
                                    dTexto,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                    fontWeight = if (esModificado) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    pTexto,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1.2f),
                                    maxLines = 1,
                                    fontWeight = if (esModificado) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
