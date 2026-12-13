package mercadito.envios

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mercadito.animacion.ColoresAnimacion

/**
 * Panel extra de la animación de Búsqueda Binaria sobre la respuesta.
 * Muestra en tiempo real:
 * 1. Tabla de iteraciones (`paso.iteraciones`) resaltando la iteración actual.
 * 2. Gráfico escalonado "Días necesarios vs. Capacidad" que evidencia la monotonía.
 * 3. Comparación de llamadas a factibilidad frente a la búsqueda lineal al finalizar.
 */
@Composable
fun PanelIteraciones(
    paso: PasoBusqueda?,
    pesos: List<Int>,
    dias: Int,
) {
    if (pesos.isEmpty() || pesos.any { it <= 0 } || dias < 1) {
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Agrega paquetes con peso válido y al menos 1 día para ver las iteraciones y el gráfico.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(12.dp),
            )
        }
        return
    }

    val a = remember(pesos) { pesos.max() }
    val b = remember(pesos) { pesos.sum() }
    val algoritmo = remember(pesos, dias) { CapacidadMinima(pesos, dias) }

    // Calculamos la curva diasNecesarios(c) una sola vez para el conjunto actual de pesos y días.
    val curvaDias = remember(pesos, dias) {
        if (b - a <= 4000) {
            (a..b).map { c -> c to algoritmo.diasNecesarios(c) }
        } else {
            val pasoMuestreo = ((b - a) / 1000).coerceAtLeast(1)
            val puntos = mutableListOf<Pair<Int, Int>>()
            var c = a
            while (c < b) {
                puntos.add(c to algoritmo.diasNecesarios(c))
                c += pasoMuestreo
            }
            puntos.add(b to algoritmo.diasNecesarios(b))
            puntos
        }
    }

    val iteraciones = paso?.iteraciones ?: emptyList()

    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            val enDosColumnas = maxWidth >= 560.dp

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (enDosColumnas) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        SeccionTablaIteraciones(
                            paso = paso,
                            iteraciones = iteraciones,
                            modifier = Modifier.weight(0.46f),
                        )
                        SeccionGraficoMonotonia(
                            paso = paso,
                            a = a,
                            b = b,
                            dias = dias,
                            algoritmo = algoritmo,
                            curvaDias = curvaDias,
                            modifier = Modifier.weight(0.54f),
                        )
                    }
                } else {
                    SeccionTablaIteraciones(
                        paso = paso,
                        iteraciones = iteraciones,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SeccionGraficoMonotonia(
                        paso = paso,
                        a = a,
                        b = b,
                        dias = dias,
                        algoritmo = algoritmo,
                        curvaDias = curvaDias,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // 3. Comparación al finalizar: búsqueda binaria vs búsqueda lineal.
                if (paso?.respuesta != null) {
                    val llamadasBinaria = iteraciones.size
                    val llamadasLineal = (paso.respuesta - a + 1).coerceAtLeast(1)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ColoresAnimacion.CAMINO.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ColoresAnimacion.CAMINO.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "Búsqueda binaria: $llamadasBinaria llamadas a factibilidad · Búsqueda lineal: $llamadasLineal llamadas",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = ColoresAnimacion.CAMINO,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeccionTablaIteraciones(
    paso: PasoBusqueda?,
    iteraciones: List<IteracionBusqueda>,
    modifier: Modifier = Modifier,
) {
    val estadoLista = rememberLazyListState()
    val midActual = paso?.mid
    val enEvaluacion = midActual != null && paso.factible == null
    val totalFilas = iteraciones.size + if (enEvaluacion) 1 else 0

    // Desplaza automáticamente la tabla para mantener visible la iteración actual.
    LaunchedEffect(totalFilas) {
        if (totalFilas > 0) {
            estadoLista.animateScrollToItem(totalFilas - 1)
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Tabla de iteraciones",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CeldaTabla("It.", 0.12f, negrita = true, alineacion = TextAlign.Center)
                CeldaTabla("izq", 0.18f, negrita = true, alineacion = TextAlign.End)
                CeldaTabla("der", 0.18f, negrita = true, alineacion = TextAlign.End)
                CeldaTabla("mid", 0.18f, negrita = true, alineacion = TextAlign.End)
                CeldaTabla("Días nec.", 0.18f, negrita = true, alineacion = TextAlign.End)
                CeldaTabla("¿Fact.?", 0.16f, negrita = true, alineacion = TextAlign.Center)
            }
            HorizontalDivider()

            if (totalFilas == 0) {
                Text(
                    text = "Sin iteraciones todavía.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                )
            } else {
                LazyColumn(
                    state = estadoLista,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp),
                ) {
                    itemsIndexed(iteraciones) { idx, it ->
                        val esIteracionActual = !enEvaluacion &&
                            paso?.respuesta == null &&
                            idx == iteraciones.lastIndex
                        val fondo = when {
                            esIteracionActual -> ColoresAnimacion.ACTUAL.copy(alpha = 0.16f)
                            idx % 2 == 1 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                            else -> Color.Transparent
                        }
                        val colorFactible = if (it.factible) ColoresAnimacion.ACEPTADO else ColoresAnimacion.DESCARTADO
                        val textoDias = if (it.diasNecesarios == Int.MAX_VALUE) "∞" else "${it.diasNecesarios}"

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(fondo)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CeldaTabla("${idx + 1}", 0.12f, negrita = esIteracionActual, alineacion = TextAlign.Center)
                            CeldaTabla("${it.izq}", 0.18f, negrita = esIteracionActual, alineacion = TextAlign.End)
                            CeldaTabla("${it.der}", 0.18f, negrita = esIteracionActual, alineacion = TextAlign.End)
                            CeldaTabla("${it.mid}", 0.18f, negrita = true, alineacion = TextAlign.End)
                            CeldaTabla(textoDias, 0.18f, negrita = esIteracionActual, alineacion = TextAlign.End)
                            Text(
                                text = if (it.factible) "✔" else "✘",
                                modifier = Modifier.weight(0.16f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = colorFactible,
                            )
                        }
                    }

                    // Fila de la iteración en curso mientras factibilidad(mid) se está animando.
                    if (enEvaluacion) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ColoresAnimacion.PARCIAL.copy(alpha = 0.18f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CeldaTabla("${iteraciones.size + 1}", 0.12f, negrita = true, alineacion = TextAlign.Center)
                                CeldaTabla("${paso.izq}", 0.18f, negrita = true, alineacion = TextAlign.End)
                                CeldaTabla("${paso.der}", 0.18f, negrita = true, alineacion = TextAlign.End)
                                CeldaTabla("$midActual", 0.18f, negrita = true, alineacion = TextAlign.End)
                                CeldaTabla("…", 0.18f, alineacion = TextAlign.End)
                                CeldaTabla("…", 0.16f, alineacion = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.CeldaTabla(
    texto: String,
    peso: Float,
    negrita: Boolean = false,
    alineacion: TextAlign = TextAlign.Start,
) {
    Text(
        text = texto,
        modifier = Modifier.weight(peso),
        textAlign = alineacion,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (negrita) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1,
    )
}

@Composable
private fun SeccionGraficoMonotonia(
    paso: PasoBusqueda?,
    a: Int,
    b: Int,
    dias: Int,
    algoritmo: CapacidadMinima,
    curvaDias: List<Pair<Int, Int>>,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "La función nunca crece: por eso sirve la búsqueda binaria",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ColoresAnimacion.FONDO_LIENZO)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
        ) {
            Canvas(modifier = Modifier.matchParentSize().padding(4.dp)) {
                val padLeft = 34.dp.toPx()
                val padRight = 14.dp.toPx()
                // Márgenes pensados para etiquetas de 13 sp (legibles en el proyector).
                val padTop = 20.dp.toPx()
                val padBottom = 26.dp.toPx()

                val plotW = (size.width - padLeft - padRight).coerceAtLeast(10f)
                val plotH = (size.height - padTop - padBottom).coerceAtLeast(10f)

                val maxDiasCurva = curvaDias.maxOfOrNull { it.second } ?: dias
                val maxY = maxOf(maxDiasCurva, dias, 1)

                fun xCap(c: Int): Float {
                    if (b <= a) return padLeft + plotW / 2f
                    val frac = ((c - a).toFloat() / (b - a).toFloat()).coerceIn(0f, 1f)
                    return padLeft + frac * plotW
                }

                fun yDias(d: Int): Float {
                    val frac = (d.toFloat() / maxY.toFloat()).coerceIn(0f, 1f)
                    return padTop + plotH - frac * plotH
                }

                // Ejes coordenados
                val yAxisBottom = padTop + plotH
                drawLine(
                    color = ColoresAnimacion.BORDE,
                    start = Offset(padLeft, padTop),
                    end = Offset(padLeft, yAxisBottom),
                    strokeWidth = 1.5.dp.toPx(),
                )
                drawLine(
                    color = ColoresAnimacion.BORDE,
                    start = Offset(padLeft, yAxisBottom),
                    end = Offset(padLeft + plotW, yAxisBottom),
                    strokeWidth = 1.5.dp.toPx(),
                )

                // Etiquetas del eje Y (máximo y 1)
                val labelMaxY = textMeasurer.measure(
                    "$maxY",
                    style = TextStyle(fontSize = 13.sp, color = ColoresAnimacion.BORDE),
                )
                drawText(
                    labelMaxY,
                    topLeft = Offset(padLeft - labelMaxY.size.width - 4.dp.toPx(), padTop - labelMaxY.size.height / 2f),
                )

                val labelUno = textMeasurer.measure(
                    "1",
                    style = TextStyle(fontSize = 13.sp, color = ColoresAnimacion.BORDE),
                )
                drawText(
                    labelUno,
                    topLeft = Offset(padLeft - labelUno.size.width - 4.dp.toPx(), yDias(1) - labelUno.size.height / 2f),
                )

                // Etiquetas del eje X (A y B)
                val labelA = textMeasurer.measure(
                    "$a kg",
                    style = TextStyle(fontSize = 13.sp, color = ColoresAnimacion.BORDE),
                )
                drawText(
                    labelA,
                    topLeft = Offset(padLeft, yAxisBottom + 4.dp.toPx()),
                )

                if (b > a) {
                    val labelB = textMeasurer.measure(
                        "$b kg",
                        style = TextStyle(fontSize = 13.sp, color = ColoresAnimacion.BORDE),
                    )
                    drawText(
                        labelB,
                        topLeft = Offset((padLeft + plotW - labelB.size.width).coerceAtLeast(padLeft), yAxisBottom + 4.dp.toPx()),
                    )
                }

                // Línea horizontal en y = D (límite de días disponibles)
                val yD = yDias(dias)
                drawLine(
                    color = ColoresAnimacion.ACTUAL.copy(alpha = 0.75f),
                    start = Offset(padLeft, yD),
                    end = Offset(padLeft + plotW, yD),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                )
                val labelD = textMeasurer.measure(
                    "D = $dias",
                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColoresAnimacion.ACTUAL),
                )
                drawText(
                    labelD,
                    topLeft = Offset(
                        padLeft + plotW - labelD.size.width - 4.dp.toPx(),
                        (yD - labelD.size.height - 2.dp.toPx()).coerceAtLeast(0f),
                    ),
                )

                // Curva escalonada diasNecesarios(c)
                if (curvaDias.size >= 2) {
                    val path = Path().apply {
                        val x0 = xCap(curvaDias[0].first)
                        val y0 = yDias(curvaDias[0].second)
                        moveTo(x0, y0)
                        for (idx in 1 until curvaDias.size) {
                            val prevY = yDias(curvaDias[idx - 1].second)
                            val nextX = xCap(curvaDias[idx].first)
                            val nextY = yDias(curvaDias[idx].second)
                            lineTo(nextX, prevY)
                            if (nextY != prevY) {
                                lineTo(nextX, nextY)
                            }
                        }
                    }
                    drawPath(
                        path = path,
                        color = ColoresAnimacion.TEXTO.copy(alpha = 0.8f),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                } else if (curvaDias.size == 1) {
                    val y0 = yDias(curvaDias[0].second)
                    drawLine(
                        color = ColoresAnimacion.TEXTO.copy(alpha = 0.8f),
                        start = Offset(padLeft, y0),
                        end = Offset(padLeft + plotW, y0),
                        strokeWidth = 2.dp.toPx(),
                    )
                }

                // Respuesta final como línea vertical morada
                if (paso?.respuesta != null) {
                    val xResp = xCap(paso.respuesta)
                    drawLine(
                        color = ColoresAnimacion.CAMINO,
                        start = Offset(xResp, padTop),
                        end = Offset(xResp, yAxisBottom),
                        strokeWidth = 2.5.dp.toPx(),
                    )
                    val labelResp = textMeasurer.measure(
                        "${paso.respuesta} kg",
                        style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColoresAnimacion.CAMINO),
                    )
                    val xLabelResp = (xResp - labelResp.size.width / 2f)
                        .coerceIn(padLeft, (size.width - labelResp.size.width - 2.dp.toPx()).coerceAtLeast(padLeft))
                    drawText(labelResp, topLeft = Offset(xLabelResp, 0f))
                }

                // Puntos de los mids probados: verdes si son factibles, rojos si no
                for (it in paso?.iteraciones ?: emptyList()) {
                    val cx = xCap(it.mid)
                    val cy = yDias(it.diasNecesarios)
                    val colorPunto = if (it.factible) ColoresAnimacion.ACEPTADO else ColoresAnimacion.DESCARTADO
                    drawCircle(
                        color = Color.White,
                        radius = 5.5.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        color = colorPunto,
                        radius = 4.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                }

                // Indicador ámbar para el mid que se está evaluando en el paso actual
                if (paso != null && paso.mid != null && paso.factible == null) {
                    val dActual = algoritmo.diasNecesarios(paso.mid)
                    val cx = xCap(paso.mid)
                    val cy = yDias(dActual)
                    drawCircle(
                        color = ColoresAnimacion.PARCIAL,
                        radius = 6.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            }
        }
    }
}
