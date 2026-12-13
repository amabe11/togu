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
 */
@Composable
fun VistaDijkstra(
    grafo: GrafoSedes,
    origenSedeId: Int?,
    pasos: List<PasoDijkstra>,
    modifier: Modifier = Modifier
) {
    val controlador = rememberControladorAnimacion<PasoDijkstra>()

    LaunchedEffect(pasos) {
        if (pasos.isNotEmpty()) {
            controlador.cargar(pasos, reproducir = false)
        }
    }

    val origenNombre = grafo.sedes.find { it.id == origenSedeId }?.nombre ?: "Origen"
    val titulo = "Dijkstra desde $origenNombre"

    val leyenda = listOf(
        ItemLeyenda(ColoresAnimacion.ACTUAL, "Actual / Revisando"),
        ItemLeyenda(ColoresAnimacion.ACEPTADO, "Finalizado / Mejora"),
        ItemLeyenda(ColoresAnimacion.PARCIAL, "En cola (set)"),
        ItemLeyenda(ColoresAnimacion.DESCARTADO, "No mejora / Borrado"),
        ItemLeyenda(ColoresAnimacion.INACTIVO, "No alcanzado"),
        ItemLeyenda(ColoresAnimacion.CAMINO, "Ruta final")
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Barra superior con botón Animar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Animación paso a paso de Dijkstra",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = {
                    if (pasos.isNotEmpty()) {
                        controlador.cargar(pasos, reproducir = true)
                    }
                },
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
            panelExtra = { paso ->
                PanelExtraDijkstra(paso = paso, grafo = grafo)
            }
        ) { paso ->
            // Lienzo del grafo reutilizado con lógica de colores por paso
            VistaGrafo(
                grafo = grafo,
                modifier = Modifier.fillMaxSize(),
                colorNodo = { idx ->
                    if (paso == null) {
                        ColoresAnimacion.INACTIVO
                    } else if (paso.tipo == TipoPasoDijkstra.FIN && paso.camino.contains(idx)) {
                        ColoresAnimacion.CAMINO
                    } else if (paso.nodoActual == idx) {
                        ColoresAnimacion.ACTUAL
                    } else if (paso.extraidos.contains(idx)) {
                        ColoresAnimacion.ACEPTADO
                    } else if (paso.cola.any { it.second == idx }) {
                        ColoresAnimacion.PARCIAL
                    } else {
                        ColoresAnimacion.INACTIVO
                    }
                },
                colorArista = { a, b ->
                    if (paso == null) {
                        ColoresAnimacion.INACTIVO
                    } else {
                        val aristaRevision = paso.aristaActual
                        val esRevision = aristaRevision != null &&
                                ((aristaRevision.first == a && aristaRevision.second == b) ||
                                        (aristaRevision.first == b && aristaRevision.second == a))

                        if (esRevision) {
                            if (paso.mejora == true) {
                                ColoresAnimacion.ACEPTADO
                            } else if (paso.mejora == false) {
                                ColoresAnimacion.DESCARTADO
                            } else {
                                ColoresAnimacion.ACTUAL
                            }
                        } else if (paso.tipo == TipoPasoDijkstra.FIN && paso.camino.isNotEmpty()) {
                            // Si estamos al final, resaltar el camino definitivo
                            var esAristaCamino = false
                            for (k in 0 until paso.camino.size - 1) {
                                val u = paso.camino[k]
                                val v = paso.camino[k + 1]
                                if ((u == a && v == b) || (u == b && v == a)) {
                                    esAristaCamino = true
                                    break
                                }
                            }
                            if (esAristaCamino) ColoresAnimacion.CAMINO else ColoresAnimacion.INACTIVO
                        } else {
                            // Aristas del árbol de predecesores p[v] = u
                            val esAristaArbol = (paso.p[b] == a && paso.p[b] != -1) || (paso.p[a] == b && paso.p[a] != -1)
                            if (esAristaArbol) ColoresAnimacion.ACEPTADO.copy(alpha = 0.7f) else ColoresAnimacion.INACTIVO
                        }
                    }
                },
                grosorArista = { a, b ->
                    if (paso == null) {
                        3f
                    } else {
                        val aristaRevision = paso.aristaActual
                        val esRevision = aristaRevision != null &&
                                ((aristaRevision.first == a && aristaRevision.second == b) ||
                                        (aristaRevision.first == b && aristaRevision.second == a))

                        if (esRevision) {
                            6f
                        } else if (paso.tipo == TipoPasoDijkstra.FIN && paso.camino.isNotEmpty()) {
                            var esAristaCamino = false
                            for (k in 0 until paso.camino.size - 1) {
                                val u = paso.camino[k]
                                val v = paso.camino[k + 1]
                                if ((u == a && v == b) || (u == b && v == a)) {
                                    esAristaCamino = true
                                    break
                                }
                            }
                            if (esAristaCamino) 6f else 3f
                        } else {
                            val esAristaArbol = (paso.p[b] == a && paso.p[b] != -1) || (paso.p[a] == b && paso.p[a] != -1)
                            if (esAristaArbol) 4.5f else 3f
                        }
                    }
                },
                etiquetaNodo = { idx ->
                    if (paso == null) {
                        "d = ∞"
                    } else {
                        val dVal = paso.dist[idx]
                        if (dVal == Int.MAX_VALUE) "d = ∞" else "d = $dVal km"
                    }
                },
                nodoResaltado = paso?.nodoActual
            )
        }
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

                        // Lista de pares en la cola
                        paso.cola.forEachIndexed { i, par ->
                            val distVal = par.first
                            val nIdx = par.second
                            val nomSede = grafo.sedes.getOrNull(nIdx)?.nombre ?: "Nodo $nIdx"
                            val esPrimero = i == 0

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
                                    "($distVal km, $nomSede)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (esPrimero) FontWeight.Bold else FontWeight.Normal,
                                    color = if (esPrimero) ColoresAnimacion.ACTUAL else MaterialTheme.colorScheme.onSurface
                                )
                                if (esPrimero) {
                                    Text(
                                        "siguiente",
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

                if (paso == null) {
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

                            val esModificado = (i == paso.candidata && paso.mejora == true) || (i == paso.nodoActual)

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
