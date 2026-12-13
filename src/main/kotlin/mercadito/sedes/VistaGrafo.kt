package mercadito.sedes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mercadito.animacion.ColoresAnimacion

/**
 * Lienzo reutilizable para renderizar interactivamente el grafo de sedes y rutas del sistema.
 *
 * Soporta animación de colores en nodos y aristas, etiquetas personalizadas, resaltado
 * y detección de clics/arrastre mediante gestos en coordenadas relativas (0.0 a 1.0).
 *
 * @param grafo Estructura [GrafoSedes] con la lista de sedes y rutas a dibujar.
 * @param modifier Modificador de diseño para el lienzo.
 * @param colorNodo Función que provee el color de relleno para el nodo en la posición [indice].
 * @param colorArista Función que provee el color para la arista entre las sedes [a] y [b].
 * @param grosorArista Función que define el grosor en dp para la arista entre [a] y [b].
 * @param etiquetaNodo Función opcional que provee un texto secundario a mostrar debajo del nombre del nodo [indice].
 * @param nodoResaltado Índice del nodo que debe mostrar un halo exterior de resalte.
 * @param onClickVacio Callback invocado al hacer clic en un área libre del lienzo con las coordenadas relativas (0..1).
 * @param onClickNodo Callback invocado al pulsar sobre un nodo especificando su [indice].
 * @param onArrastrarNodo Callback invocado al arrastrar un nodo, retornando su [indice] y sus nuevas coordenadas (0..1).
 */
@Composable
fun VistaGrafo(
    grafo: GrafoSedes,
    modifier: Modifier = Modifier,
    colorNodo: (indice: Int) -> Color = { ColoresAnimacion.INACTIVO },
    colorArista: (a: Int, b: Int) -> Color = { _, _ -> ColoresAnimacion.INACTIVO },
    grosorArista: (a: Int, b: Int) -> Float = { _, _ -> 3f },
    etiquetaNodo: (indice: Int) -> String? = { null },
    nodoResaltado: Int? = null,
    onClickVacio: ((x: Double, y: Double) -> Unit)? = null,
    onClickNodo: ((indice: Int) -> Unit)? = null,
    onArrastrarNodo: ((indice: Int, x: Double, y: Double) -> Unit)? = null
) {
    val textMeasurer = rememberTextMeasurer()
    var nodoArrastrado by remember { mutableStateOf<Int?>(null) }
    var sizePixels by remember { mutableStateOf(Size.Zero) }

    val radioDp = 26.dp
    val marginDp = 44.dp

    val modifierGestos = modifier
        .clip(RoundedCornerShape(12.dp))
        .background(ColoresAnimacion.FONDO_LIENZO)
        .border(1.dp, ColoresAnimacion.BORDE, RoundedCornerShape(12.dp))
        .pointerInput(grafo, onClickNodo, onClickVacio) {
            if (onClickNodo != null || onClickVacio != null) {
                detectTapGestures { tapOffset ->
                    val width = size.width.toFloat()
                    val height = size.height.toFloat()
                    val marginPx = marginDp.toPx()
                    val effWidth = width - 2 * marginPx
                    val effHeight = height - 2 * marginPx
                    val radioPx = radioDp.toPx()

                    var nodoClickeado: Int? = null
                    for (i in grafo.sedes.indices) {
                        val sede = grafo.sedes[i]
                        val px = marginPx + sede.x * effWidth
                        val py = marginPx + sede.y * effHeight
                        val dist2 = (tapOffset.x - px) * (tapOffset.x - px) + (tapOffset.y - py) * (tapOffset.y - py)
                        if (dist2 <= (radioPx * 1.3f) * (radioPx * 1.3f)) {
                            nodoClickeado = i
                            break
                        }
                    }

                    if (nodoClickeado != null) {
                        onClickNodo?.invoke(nodoClickeado)
                    } else if (effWidth > 0 && effHeight > 0) {
                        val normX = ((tapOffset.x - marginPx) / effWidth).toDouble().coerceIn(0.0, 1.0)
                        val normY = ((tapOffset.y - marginPx) / effHeight).toDouble().coerceIn(0.0, 1.0)
                        onClickVacio?.invoke(normX, normY)
                    }
                }
            }
        }
        .pointerInput(grafo, onArrastrarNodo) {
            if (onArrastrarNodo != null) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        val width = size.width.toFloat()
                        val height = size.height.toFloat()
                        val marginPx = marginDp.toPx()
                        val effWidth = width - 2 * marginPx
                        val effHeight = height - 2 * marginPx
                        val radioPx = radioDp.toPx()

                        nodoArrastrado = null
                        for (i in grafo.sedes.indices) {
                            val sede = grafo.sedes[i]
                            val px = marginPx + sede.x * effWidth
                            val py = marginPx + sede.y * effHeight
                            val dist2 = (startOffset.x - px) * (startOffset.x - px) + (startOffset.y - py) * (startOffset.y - py)
                            if (dist2 <= (radioPx * 1.6f) * (radioPx * 1.6f)) {
                                nodoArrastrado = i
                                break
                            }
                        }
                    },
                    onDrag = { change, _ ->
                        val i = nodoArrastrado
                        if (i != null) {
                            change.consume()
                            val width = size.width.toFloat()
                            val height = size.height.toFloat()
                            val marginPx = marginDp.toPx()
                            val effWidth = width - 2 * marginPx
                            val effHeight = height - 2 * marginPx

                            if (effWidth > 0 && effHeight > 0) {
                                val normX = ((change.position.x - marginPx) / effWidth).toDouble().coerceIn(0.0, 1.0)
                                val normY = ((change.position.y - marginPx) / effHeight).toDouble().coerceIn(0.0, 1.0)
                                onArrastrarNodo.invoke(i, normX, normY)
                            }
                        }
                    },
                    onDragEnd = { nodoArrastrado = null },
                    onDragCancel = { nodoArrastrado = null }
                )
            }
        }

    Canvas(modifier = modifierGestos) {
        sizePixels = size
        val width = size.width
        val height = size.height
        val marginPx = marginDp.toPx()
        val radioPx = radioDp.toPx()

        val effWidth = width - 2 * marginPx
        val effHeight = height - 2 * marginPx

        // Precalcular posiciones absolutas en pixeles
        val posPixels = Array(grafo.sedes.size) { i ->
            val s = grafo.sedes[i]
            Offset(
                x = (marginPx + s.x * effWidth).toFloat(),
                y = (marginPx + s.y * effHeight).toFloat()
            )
        }

        // 1. Dibujar Aristas (Rutas)
        val idAIndice = grafo.sedes.mapIndexed { index, s -> s.id to index }.toMap()
        for (ruta in grafo.rutas) {
            val uIdx = idAIndice[ruta.origenId] ?: continue
            val vIdx = idAIndice[ruta.destinoId] ?: continue

            val p1 = posPixels[uIdx]
            val p2 = posPixels[vIdx]
            val color = colorArista(uIdx, vIdx)
            val strokeWidth = grosorArista(uIdx, vIdx).dp.toPx()

            drawLine(
                color = color,
                start = p1,
                end = p2,
                strokeWidth = strokeWidth
            )

            // Recuadro blanco en el punto medio de la arista con la distancia
            val midX = (p1.x + p2.x) / 2f
            val midY = (p1.y + p2.y) / 2f
            val textoDistancia = "${ruta.distancia} km"
            val textDistResult = textMeasurer.measure(
                text = textoDistancia,
                style = TextStyle(fontSize = 11.sp, color = ColoresAnimacion.TEXTO, fontWeight = FontWeight.Bold)
            )

            val boxWidth = textDistResult.size.width + 12f
            val boxHeight = textDistResult.size.height + 6f
            val boxTopLeft = Offset(midX - boxWidth / 2f, midY - boxHeight / 2f)

            // Fondo blanco del texto de distancia
            drawRoundRect(
                color = Color.White,
                topLeft = boxTopLeft,
                size = Size(boxWidth, boxHeight),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawRoundRect(
                color = color,
                topLeft = boxTopLeft,
                size = Size(boxWidth, boxHeight),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )

            drawText(
                textLayoutResult = textDistResult,
                topLeft = Offset(midX - textDistResult.size.width / 2f, midY - textDistResult.size.height / 2f)
            )
        }

        // 2. Dibujar Nodos (Sedes)
        for (i in grafo.sedes.indices) {
            val sede = grafo.sedes[i]
            val pos = posPixels[i]
            val colorN = colorNodo(i)

            // Anillo exterior de resalte (nodoResaltado o arrastrado)
            if (i == nodoResaltado || i == nodoArrastrado) {
                drawCircle(
                    color = ColoresAnimacion.ACTUAL.copy(alpha = 0.3f),
                    radius = radioPx + 8.dp.toPx(),
                    center = pos
                )
                drawCircle(
                    color = ColoresAnimacion.ACTUAL,
                    radius = radioPx + 4.dp.toPx(),
                    center = pos,
                    style = Stroke(width = 2.5f.dp.toPx())
                )
            }

            // Círculo principal del nodo
            drawCircle(
                color = colorN,
                radius = radioPx,
                center = pos
            )
            drawCircle(
                color = ColoresAnimacion.BORDE,
                radius = radioPx,
                center = pos,
                style = Stroke(width = 2.5f.dp.toPx())
            )

            // Número o identificador visual dentro del nodo
            val textoInterno = (i + 1).toString()
            val textInternalResult = textMeasurer.measure(
                text = textoInterno,
                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            )
            drawText(
                textLayoutResult = textInternalResult,
                topLeft = Offset(pos.x - textInternalResult.size.width / 2f, pos.y - textInternalResult.size.height / 2f)
            )

            // Nombre de la sede centrado debajo del círculo
            val nombreLayout = textMeasurer.measure(
                text = sede.nombre,
                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ColoresAnimacion.TEXTO)
            )
            val nombreTopLeft = Offset(pos.x - nombreLayout.size.width / 2f, pos.y + radioPx + 4.dp.toPx())

            drawRoundRect(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(nombreTopLeft.x - 4f, nombreTopLeft.y - 2f),
                size = Size(nombreLayout.size.width + 8f, nombreLayout.size.height + 4f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawText(
                textLayoutResult = nombreLayout,
                topLeft = nombreTopLeft
            )

            // Etiqueta opcional debajo del nombre
            val etq = etiquetaNodo(i)
            if (etq != null) {
                val etqLayout = textMeasurer.measure(
                    text = etq,
                    style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ColoresAnimacion.ACTUAL)
                )
                val etqTopLeft = Offset(pos.x - etqLayout.size.width / 2f, nombreTopLeft.y + nombreLayout.size.height + 2.dp.toPx())

                drawRoundRect(
                    color = Color.White.copy(alpha = 0.9f),
                    topLeft = Offset(etqTopLeft.x - 4f, etqTopLeft.y - 1f),
                    size = Size(etqLayout.size.width + 8f, etqLayout.size.height + 2f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawText(
                    textLayoutResult = etqLayout,
                    topLeft = etqTopLeft
                )
            }
        }
    }
}
