package mercadito.envios

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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
 * Visualización animada de un paso del algoritmo de Búsqueda Binaria sobre la respuesta.
 *
 * Consta de 4 partes principales:
 * 1. Recta del Universo de Soluciones [A, B] con marcadores animados `izq`, `der` y `mid`.
 * 2. Simulación de la carga de paquetes en el camión por día para la capacidad `mid` actual.
 * 3. Banner de Veredicto (Factible vs No Factible).
 * 4. Tarjeta de Cierre al finalizar el cálculo con la capacidad mínima óptima.
 *
 * @param paso Estado inmutable del paso de animación actual (null si aún no se ha ejecutado).
 * @param pesos Lista de pesos de los paquetes en la cola.
 * @param dias Límite de días disponibles para el despacho.
 */
@Composable
fun VistaBusquedaBinaria(
    paso: PasoBusqueda?,
    pesos: List<Int>,
    dias: Int
) {
    val textMeasurer = rememberTextMeasurer()

    // Cálculo del rango del universo de soluciones [A, B]
    val maxPeso = if (pesos.isNotEmpty()) pesos.max() else 0
    val sumaPesos = if (pesos.isNotEmpty()) pesos.sum() else 0
    val A = maxPeso
    val B = sumaPesos

    // Valores objetivos para la animación
    val izqTarget = (paso?.izq ?: A).toFloat()
    val derTarget = (paso?.der ?: B).toFloat()
    val midCalculado = ((paso?.izq ?: A) + (paso?.der ?: B)) / 2
    val midTarget = (paso?.mid ?: midCalculado).toFloat()

    // Transición suave entre posiciones de búsqueda binaria
    val izqAnim by animateFloatAsState(izqTarget, animationSpec = tween(350))
    val derAnim by animateFloatAsState(derTarget, animationSpec = tween(350))
    val midAnim by animateFloatAsState(midTarget, animationSpec = tween(350))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---------------------------------------------------------------------
        // PARTE 1: RECTA DEL UNIVERSO DE SOLUCIONES (alto ~124 dp)
        // ---------------------------------------------------------------------
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
        ) {
            val width = size.width
            val margin = 50.dp.toPx()
            val yLine = 68.dp.toPx()

            val rango = (B - A).coerceAtLeast(1).toFloat()

            // Función de conversión: v en [A, B] -> coordenada x en la pantalla
            // x = margen + (v - A) / (B - A) * (ancho - 2 * margen)
            fun xPos(v: Float): Float {
                val frac = ((v - A) / rango).coerceIn(0f, 1f)
                return margin + frac * (width - 2 * margin)
            }

            val xA = xPos(A.toFloat())
            val xB = xPos(B.toFloat())
            val xIzq = xPos(izqAnim)
            val xDer = xPos(derAnim)
            val xMid = xPos(midAnim)

            // Título superior
            val tituloLayout = textMeasurer.measure(
                "Universo de soluciones [A = $A kg, B = $B kg]",
                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColoresAnimacion.TEXTO)
            )
            drawText(tituloLayout, topLeft = Offset(12.dp.toPx(), 2.dp.toPx()))

            // Zona descartada izquierda [A, izq)
            if (xIzq > xA) {
                drawLine(
                    color = ColoresAnimacion.INACTIVO,
                    start = Offset(xA, yLine),
                    end = Offset(xIzq, yLine),
                    strokeWidth = 4.dp.toPx()
                )
            }

            // Zona viva activa [izq, der]
            if (xDer >= xIzq) {
                drawRect(
                    color = ColoresAnimacion.ACEPTADO.copy(alpha = 0.18f),
                    topLeft = Offset(xIzq, yLine - 10.dp.toPx()),
                    size = Size((xDer - xIzq).coerceAtLeast(1f), 20.dp.toPx())
                )
                drawLine(
                    color = ColoresAnimacion.ACEPTADO,
                    start = Offset(xIzq, yLine),
                    end = Offset(xDer, yLine),
                    strokeWidth = 6.dp.toPx()
                )
            }

            // Zona descartada derecha (der, B]
            if (xB > xDer) {
                drawLine(
                    color = ColoresAnimacion.INACTIVO,
                    start = Offset(xDer, yLine),
                    end = Offset(xB, yLine),
                    strokeWidth = 4.dp.toPx()
                )
            }

            // Marcas verticales y etiquetas de los extremos A y B
            drawLine(ColoresAnimacion.BORDE, Offset(xA, yLine - 7.dp.toPx()), Offset(xA, yLine + 7.dp.toPx()), 2.dp.toPx())
            val labelA = textMeasurer.measure("$A kg", TextStyle(fontSize = 13.sp, color = ColoresAnimacion.BORDE))
            drawText(labelA, topLeft = Offset(xA - labelA.size.width / 2f, yLine + 10.dp.toPx()))

            if (B > A) {
                drawLine(ColoresAnimacion.BORDE, Offset(xB, yLine - 7.dp.toPx()), Offset(xB, yLine + 7.dp.toPx()), 2.dp.toPx())
                val labelB = textMeasurer.measure("$B kg", TextStyle(fontSize = 13.sp, color = ColoresAnimacion.BORDE))
                drawText(labelB, topLeft = Offset(xB - labelB.size.width / 2f, yLine + 10.dp.toPx()))
            }

            // Marcador Triangular: izq (ACTUAL - Azul, hacia abajo)
            val pathIzq = Path().apply {
                moveTo(xIzq, yLine)
                lineTo(xIzq - 7.dp.toPx(), yLine - 12.dp.toPx())
                lineTo(xIzq + 7.dp.toPx(), yLine - 12.dp.toPx())
                close()
            }
            drawPath(pathIzq, color = ColoresAnimacion.ACTUAL)
            val textIzq = textMeasurer.measure(
                "izq = ${izqAnim.toInt()}",
                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColoresAnimacion.ACTUAL)
            )
            val yOffsetIzq = if (kotlin.math.abs(xDer - xIzq) < 76.dp.toPx()) yLine - 44.dp.toPx() else yLine - 28.dp.toPx()
            drawText(textIzq, topLeft = Offset(xIzq - textIzq.size.width / 2f, yOffsetIzq))

            // Marcador Triangular: der (ACEPTADO - Verde, hacia abajo)
            val pathDer = Path().apply {
                moveTo(xDer, yLine)
                lineTo(xDer - 7.dp.toPx(), yLine - 12.dp.toPx())
                lineTo(xDer + 7.dp.toPx(), yLine - 12.dp.toPx())
                close()
            }
            // der va en morado (CAMINO): el verde ya significa "paquete que entra" y der termina siendo la respuesta.
            drawPath(pathDer, color = ColoresAnimacion.CAMINO)
            val textDer = textMeasurer.measure(
                "der = ${derAnim.toInt()}",
                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColoresAnimacion.CAMINO)
            )
            drawText(textDer, topLeft = Offset(xDer - textDer.size.width / 2f, yLine - 28.dp.toPx()))

            // Marcador Triangular: mid (PARCIAL - Ámbar, hacia arriba)
            if (paso?.mid != null) {
                val pathMid = Path().apply {
                    moveTo(xMid, yLine)
                    lineTo(xMid - 7.dp.toPx(), yLine + 12.dp.toPx())
                    lineTo(xMid + 7.dp.toPx(), yLine + 12.dp.toPx())
                    close()
                }
                drawPath(pathMid, color = ColoresAnimacion.PARCIAL)
                val textMid = textMeasurer.measure(
                    "mid = ${midAnim.toInt()}",
                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColoresAnimacion.PARCIAL)
                )
                drawText(textMid, topLeft = Offset(xMid - textMid.size.width / 2f, yLine + 14.dp.toPx()))
            }
        }

        // ---------------------------------------------------------------------
        // PARTE 2: SIMULACIÓN DEL CAMIÓN PARA EL mid ACTUAL
        // ---------------------------------------------------------------------
        val capMid = (paso?.mid ?: B).coerceAtLeast(1)
        val asignaciones = paso?.asignacion ?: emptyList()
        val diasUsados = paso?.diasUsados ?: 0

        // Encabezado y contador de días usados
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Simulación del camión (mid = $capMid kg)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )

            val colorContador = when {
                diasUsados == 0 -> ColoresAnimacion.TEXTO
                diasUsados <= dias -> ColoresAnimacion.ACEPTADO
                else -> ColoresAnimacion.DESCARTADO
            }
            Surface(
                color = colorContador.copy(alpha = 0.15f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, colorContador.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "Días usados: $diasUsados / $dias",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = colorContador,
                    softWrap = false,
                    maxLines = 1
                )
            }
        }

        // Días a dibujar (1..dias, más día de exceso si hay paquetes rechazados/desbordados)
        val maxDiaAsignado = asignaciones.maxOrNull() ?: 1
        val numFilas = maxDiaAsignado.coerceAtLeast(dias)
        val alturaFilaDp = 38.dp
        val espaciadoFilaDp = 8.dp
        val alturaTotalCanvas = (numFilas * (alturaFilaDp.value + espaciadoFilaDp.value) + 24).dp

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(alturaTotalCanvas)
        ) {
            val width = size.width
            val labelWidth = 55.dp.toPx()
            val cargoStartX = labelWidth + 10.dp.toPx()
            val cargoAreaWidth = (width - cargoStartX - 36.dp.toPx()).coerceAtLeast(10f)

            // Línea punteada que marca el límite de capacidad `mid`
            val xLimitMid = cargoStartX + cargoAreaWidth
            drawLine(
                color = ColoresAnimacion.BORDE.copy(alpha = 0.6f),
                start = Offset(xLimitMid, 0f),
                end = Offset(xLimitMid, size.height - 18.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
            )

            val labelLimit = textMeasurer.measure(
                "Límite $capMid kg",
                style = TextStyle(fontSize = 13.sp, color = ColoresAnimacion.BORDE)
            )
            val xLabelLimit = (xLimitMid - labelLimit.size.width / 2f)
                .coerceIn(cargoStartX, (width - labelLimit.size.width - 4.dp.toPx()).coerceAtLeast(cargoStartX))
            drawText(labelLimit, topLeft = Offset(xLabelLimit, size.height - 15.dp.toPx()))

            // Encontrar el último paquete evaluado en el paso actual
            val ultimoIndiceAsignado = asignaciones.indexOfLast { it > 0 }

            for (d in 1..numFilas) {
                val yRowTop = (d - 1) * (alturaFilaDp.toPx() + espaciadoFilaDp.toPx())

                // Etiqueta de la fila ("Día 1", "Día 2", ... o "Exceso")
                val textoDia = if (d <= dias) "Día $d" else "Exceso"
                val colorEtiquetaDia = if (d <= dias) ColoresAnimacion.TEXTO else ColoresAnimacion.DESCARTADO
                val layoutDia = textMeasurer.measure(
                    textoDia,
                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorEtiquetaDia)
                )
                drawText(layoutDia, topLeft = Offset(4.dp.toPx(), yRowTop + 10.dp.toPx()))

                // Fondo del contenedor del día
                drawRoundRect(
                    color = ColoresAnimacion.FONDO_LIENZO,
                    topLeft = Offset(cargoStartX, yRowTop),
                    size = Size(cargoAreaWidth, alturaFilaDp.toPx()),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = ColoresAnimacion.BORDE.copy(alpha = 0.3f),
                    topLeft = Offset(cargoStartX, yRowTop),
                    size = Size(cargoAreaWidth, alturaFilaDp.toPx()),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Renderizar bloques de paquetes asignados a este día
                var currX = cargoStartX
                for (i in pesos.indices) {
                    if (i < asignaciones.size && asignaciones[i] == d) {
                        val peso = pesos[i]
                        val blockWidth = (peso.toFloat() / capMid) * cargoAreaWidth

                        val esExceso = d > dias
                        val esActual = (i == ultimoIndiceAsignado && paso?.factible == null && paso?.respuesta == null)

                        val colorRelleno = when {
                            esExceso -> ColoresAnimacion.DESCARTADO.copy(alpha = 0.3f)
                            esActual -> ColoresAnimacion.ACTUAL.copy(alpha = 0.35f)
                            else -> ColoresAnimacion.ACEPTADO.copy(alpha = 0.25f)
                        }

                        val colorBorde = when {
                            esExceso -> ColoresAnimacion.DESCARTADO
                            esActual -> ColoresAnimacion.ACTUAL
                            else -> ColoresAnimacion.ACEPTADO
                        }

                        // Dibujar bloque del paquete
                        drawRoundRect(
                            color = colorRelleno,
                            topLeft = Offset(currX, yRowTop + 2.dp.toPx()),
                            size = Size((blockWidth - 2.dp.toPx()).coerceAtLeast(4f), alturaFilaDp.toPx() - 4.dp.toPx()),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                        drawRoundRect(
                            color = colorBorde,
                            topLeft = Offset(currX, yRowTop + 2.dp.toPx()),
                            size = Size((blockWidth - 2.dp.toPx()).coerceAtLeast(4f), alturaFilaDp.toPx() - 4.dp.toPx()),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        // Texto dentro del bloque del paquete (Ej: "P1 (10k)" o "P1")
                        val layoutCompleto = textMeasurer.measure(
                            "P${i + 1} (${peso}k)",
                            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColoresAnimacion.TEXTO)
                        )
                        val layoutPaquete = if (layoutCompleto.size.width <= blockWidth - 6.dp.toPx()) {
                            layoutCompleto
                        } else {
                            textMeasurer.measure(
                                "P${i + 1}",
                                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColoresAnimacion.TEXTO)
                            )
                        }
                        if (layoutPaquete.size.width <= blockWidth - 4.dp.toPx()) {
                            val xTexto = currX + (blockWidth - layoutPaquete.size.width) / 2f
                            val yTexto = yRowTop + (alturaFilaDp.toPx() - layoutPaquete.size.height) / 2f
                            drawText(layoutPaquete, topLeft = Offset(xTexto, yTexto))
                        }

                        currX += blockWidth
                    }
                }
            }
        }

        // ---------------------------------------------------------------------
        // PARTE 3: VEREDICTO (cuando paso.factible != null)
        // ---------------------------------------------------------------------
        if (paso?.factible != null) {
            val esFactible = paso.factible
            val colorVeredicto = if (esFactible) ColoresAnimacion.ACEPTADO else ColoresAnimacion.DESCARTADO
            val textoVeredicto = if (esFactible) {
                "✔ Factible → der = mid (buscamos una capacidad menor)"
            } else {
                "✘ No factible → izq = mid + 1"
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, colorVeredicto, RoundedCornerShape(10.dp)),
                color = colorVeredicto.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = textoVeredicto,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorVeredicto,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // ---------------------------------------------------------------------
        // PARTE 4: CIERRE (cuando paso.respuesta != null)
        // ---------------------------------------------------------------------
        if (paso?.respuesta != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, ColoresAnimacion.CAMINO, RoundedCornerShape(12.dp)),
                color = ColoresAnimacion.CAMINO.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Capacidad mínima = ${paso.respuesta} kg",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = ColoresAnimacion.CAMINO,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Capacidad óptima encontrada en ${paso.iteraciones.size} iteraciones de Búsqueda Binaria",
                        style = MaterialTheme.typography.bodySmall,
                        color = ColoresAnimacion.TEXTO.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
