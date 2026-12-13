package mercadito.sedes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mercadito.animacion.ColoresAnimacion
import mercadito.animacion.ItemLeyenda
import mercadito.animacion.PasoAnimacion
import mercadito.animacion.PlantillaVisualizacion
import mercadito.animacion.rememberControladorAnimacion

/**
 * Paso de animación para la construcción iterativa de la matriz completa de distancias (All-Pairs Shortest Path).
 *
 * @property filas Matriz de distancias V × V acumulada hasta este paso.
 * @property filaActual Índice de la sede origen cuyo algoritmo de Dijkstra acaba de computarse.
 * @property descripcion Explicación textual del paso actual.
 * @property lineaCodigo Línea del pseudocódigo resaltada en el panel lateral.
 * @property esHito Indica que este paso representa la conclusión del cálculo para una fila.
 */
data class PasoMatriz(
    val filas: List<List<Int>>,
    val filaActual: Int?,
    override val descripcion: String,
    override val lineaCodigo: Int,
    override val esHito: Boolean = true
) : PasoAnimacion

/**
 * Código pseudocódigo formal de la construcción de la matriz de distancias.
 */
val CODIGO_MATRIZ: List<String> = listOf(
    "fun matrizDistancias(G: List<List<Pair<Int, Int>>>): List<List<Int>> {", // 1
    "    val matriz = mutableListOf<List<Int>>()",                             // 2
    "    for (i in G.indices) {",                                              // 3
    "        val d = Dijkstra(G); d.dijkstra(i)",                              // 4
    "        matriz.add(d.dist.toList())",                                     // 5
    "    }",                                                                   // 6
    "    return matriz",                                                       // 7
    "}"                                                                        // 8
)

/**
 * Genera la secuencia de pasos de animación para la matriz de distancias ejecutando
 * el algoritmo de Dijkstra desde cada una de las sedes.
 */
fun pasosMatriz(G: List<List<Pair<Int, Int>>>, nombres: List<String>): List<PasoMatriz> {
    val V = G.size
    val pasos = mutableListOf<PasoMatriz>()
    val matrizAcumulada = MutableList(V) { List(V) { Int.MAX_VALUE } }

    pasos.add(
        PasoMatriz(
            filas = matrizAcumulada.map { it.toList() },
            filaActual = null,
            descripcion = "Inicio del cálculo de la matriz All-Pairs Shortest Path para $V sedes.",
            lineaCodigo = 1,
            esHito = true
        )
    )

    for (i in 0 until V) {
        val solver = Dijkstra(G, nombres)
        solver.dijkstra(i)
        matrizAcumulada[i] = solver.dist.toList()

        pasos.add(
            PasoMatriz(
                filas = matrizAcumulada.map { it.toList() },
                filaActual = i,
                descripcion = "Ejecutando Dijkstra desde ${nombres[i]} (${i + 1} de $V)",
                lineaCodigo = 4,
                esHito = true
            )
        )
    }

    return pasos
}

/**
 * Vista de visualización de la matriz de distancias mínimas (All-Pairs Shortest Path)
 * calculada mediante V ejecuciones del algoritmo de Dijkstra.
 *
 * Permite seleccionar cualquier celda (i, j) para examinar la ruta detallada
 * y navegar directamente a la animación de Dijkstra de esa ruta.
 *
 * @param onVerAnimacion Recibe los ids (de la BD) de la sede origen y la sede destino de la celda.
 */
@Composable
fun VistaMatriz(
    grafo: GrafoSedes,
    onVerAnimacion: (origenSedeId: Int, destinoSedeId: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val controlador = rememberControladorAnimacion<PasoMatriz>()
    val V = grafo.sedes.size
    // La celda guarda posiciones 0..V-1: si cambian las sedes, esas posiciones ya no valen.
    var celdaSeleccionada by remember(grafo.sedes.map { it.id }) { mutableStateOf<Pair<Int, Int>?>(null) }

    val pasos = remember(grafo) { pasosMatriz(grafo.G, grafo.nombres) }

    LaunchedEffect(pasos) {
        controlador.cargar(pasos, reproducir = false)
    }

    val leyenda = listOf(
        ItemLeyenda(ColoresAnimacion.ACTUAL, "Fila actual calculándose"),
        ItemLeyenda(ColoresAnimacion.ACEPTADO, "Distancia mínima calculada"),
        ItemLeyenda(ColoresAnimacion.INACTIVO, "Sin camino / Pendiente")
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Barra superior con botón "Calcular matriz"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Matriz de distancias completas (All-Pairs Shortest Path)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = {
                    if (pasos.isNotEmpty()) {
                        controlador.cargar(pasos, reproducir = true)
                    }
                }
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Calcular matriz")
            }
        }

        PlantillaVisualizacion(
            controlador = controlador,
            titulo = "Matriz de distancias (${grafo.sedes.size}×${grafo.sedes.size})",
            lineasCodigo = CODIGO_MATRIZ,
            leyenda = leyenda,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            anchoPanelLateral = 300.dp,
            panelExtra = { _ ->
                PanelDetalleCelda(
                    celdaSeleccionada = celdaSeleccionada,
                    grafo = grafo,
                    onVerAnimacion = onVerAnimacion
                )
            }
        ) { paso ->
            // Lienzo interactivo: tabla V × V. Un paso calculado con otra cantidad de sedes (justo
            // después de agregar o eliminar una) se ignora hasta que se carguen los pasos nuevos.
            val pasoValido = paso?.takeIf { it.filas.size == V }
            val filas = pasoValido?.filas ?: List(V) { List(V) { Int.MAX_VALUE } }
            val filaAct = pasoValido?.filaActual

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Haz clic en cualquier celda para consultar la ruta y reconstrucción paso a paso:",
                    style = MaterialTheme.typography.bodySmall,
                    color = ColoresAnimacion.TEXTO,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(4.dp))

                // Fila de encabezados de columnas (Sedes Destino)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Celda vacía superior izquierda
                    Box(
                        modifier = Modifier
                            .width(110.dp)
                            .height(36.dp)
                            .background(ColoresAnimacion.FONDO_LIENZO),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Origen \\ Destino", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }

                    for (j in grafo.sedes.indices) {
                        val nomCorto = abreviarNombre(grafo.sedes[j].nombre)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                                .border(1.dp, ColoresAnimacion.BORDE, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                nomCorto,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Filas de la matriz
                for (i in grafo.sedes.indices) {
                    val esFilaActual = i == filaAct
                    val nomOrigen = grafo.sedes[i].nombre

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        // Encabezado de fila (Sede Origen)
                        Box(
                            modifier = Modifier
                                .width(110.dp)
                                .height(36.dp)
                                .background(
                                    if (esFilaActual) ColoresAnimacion.ACTUAL.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(4.dp)
                                )
                                .border(
                                    if (esFilaActual) 2.dp else 1.dp,
                                    if (esFilaActual) ColoresAnimacion.ACTUAL else ColoresAnimacion.BORDE,
                                    RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                nomOrigen,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (esFilaActual) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 6.dp),
                                maxLines = 1
                            )
                        }

                        // Celdas de distancia dist[i][j]
                        for (j in grafo.sedes.indices) {
                            val distVal = filas[i][j]
                            val esSeleccionada = celdaSeleccionada == Pair(i, j)
                            val textoVal = if (distVal == Int.MAX_VALUE) "∞" else "$distVal km"

                            val colorFondo = when {
                                esSeleccionada -> ColoresAnimacion.ACTUAL.copy(alpha = 0.25f)
                                esFilaActual -> ColoresAnimacion.PARCIAL.copy(alpha = 0.15f)
                                distVal != Int.MAX_VALUE -> Color.White
                                else -> ColoresAnimacion.FONDO_LIENZO
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .background(colorFondo, RoundedCornerShape(4.dp))
                                    .border(
                                        if (esSeleccionada) 2.5f.dp else 1.dp,
                                        if (esSeleccionada) ColoresAnimacion.ACTUAL else ColoresAnimacion.BORDE,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .clickable {
                                        celdaSeleccionada = Pair(i, j)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    textoVal,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (esFilaActual || esSeleccionada) FontWeight.Bold else FontWeight.Normal,
                                    color = if (distVal == Int.MAX_VALUE) ColoresAnimacion.INACTIVO else ColoresAnimacion.TEXTO
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Panel inferior con el detalle de la ruta correspondiente a la celda seleccionada (i, j)
 * y la indicación explicativa de complejidad algorítmica.
 */
@Composable
private fun PanelDetalleCelda(
    celdaSeleccionada: Pair<Int, Int>?,
    grafo: GrafoSedes,
    onVerAnimacion: (origenSedeId: Int, destinoSedeId: Int) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (celdaSeleccionada == null) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        "Selecciona una celda (i, j) de la matriz para ver su ruta y camino más corto.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColoresAnimacion.INACTIVO
                    )
                }
            } else {
                val i = celdaSeleccionada.first
                val j = celdaSeleccionada.second
                val sOrigen = grafo.sedes[i]
                val sDestino = grafo.sedes[j]

                // Ejecuta Dijkstra desde i para obtener el camino exacto hacia j. Se recuerda para
                // no repetir el cálculo en cada recomposición.
                val (distVal, camino) = remember(grafo, i, j) {
                    val solver = Dijkstra(grafo.G, grafo.nombres)
                    solver.dijkstra(i)
                    solver.dist[j] to solver.reconstruirCamino(j)
                }

                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Detalle de Ruta (${sOrigen.nombre} → ${sDestino.nombre}):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ColoresAnimacion.ACTUAL
                    )

                    if (distVal == Int.MAX_VALUE || camino.isEmpty()) {
                        Text(
                            "No existe ruta conectada entre ${sOrigen.nombre} y ${sDestino.nombre}",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        val cadenaCamino = camino.joinToString(" → ") { grafo.sedes[it].nombre }
                        Text(
                            "${sOrigen.nombre} → ${sDestino.nombre}: $distVal km por $cadenaCamino",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ColoresAnimacion.ACEPTADO
                        )
                    }

                    Button(
                        onClick = { onVerAnimacion(sOrigen.id, sDestino.id) },
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text("Ver animación desde ${sOrigen.nombre}")
                    }
                }
            }

            HorizontalDivider()

            // Texto fijo de análisis de complejidad
            Text(
                "Complejidad: V ejecuciones × O((V + E) · log V) = O(V · (V + E) · log V). Floyd–Warshall sería O(V³).",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = ColoresAnimacion.TEXTO
            )
        }
    }
}

/**
 * Función auxiliar para abreviar nombres largos en los encabezados de columnas de la matriz.
 */
private fun abreviarNombre(nombre: String): String {
    return when {
        nombre.startsWith("Almacén", ignoreCase = true) -> "Almacén"
        nombre.startsWith("Sede", ignoreCase = true) -> nombre.removePrefix("Sede").trim()
        else -> nombre.take(8)
    }
}
