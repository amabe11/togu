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
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.unit.Density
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
 * @param onArrastrarNodo Callback invocado al SOLTAR un nodo arrastrado, con su [indice] y sus nuevas coordenadas (0..1).
 *   Mientras se arrastra, el nodo se mueve solo en este lienzo: así no se escribe en la BD en cada
 *   movimiento del mouse ni se recarga el grafo (lo que cortaba el gesto a mitad de camino).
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
    // Posición relativa (0..1) del nodo mientras se arrastra; null si no se arrastra nada.
    var posArrastre by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    // Los gestos leen siempre la versión más reciente del grafo y de los callbacks. Así
    // pointerInput no se reinicia cada vez que cambian (reiniciarlo cancela el gesto en curso).
    val grafoActual by rememberUpdatedState(grafo)
    val onClickNodoActual by rememberUpdatedState(onClickNodo)
    val onClickVacioActual by rememberUpdatedState(onClickVacio)
    val onArrastrarNodoActual by rememberUpdatedState(onArrastrarNodo)

    val modifierGestos = modifier
        .clip(RoundedCornerShape(12.dp))
        .background(ColoresAnimacion.FONDO_LIENZO)
        .border(1.dp, ColoresAnimacion.BORDE, RoundedCornerShape(12.dp))
        .pointerInput(onClickNodo != null || onClickVacio != null) {
            if (onClickNodo != null || onClickVacio != null) {
                detectTapGestures { tapOffset ->
                    val geo = geometria(size.width.toFloat(), size.height.toFloat())
                    val nodoClickeado = nodoEn(grafoActual, tapOffset, geo, RADIO_NODO.toPx() * 1.3f)

                    if (nodoClickeado != null) {
                        onClickNodoActual?.invoke(nodoClickeado)
                    } else {
                        geo.aRelativo(tapOffset)?.let { (x, y) -> onClickVacioActual?.invoke(x, y) }
                    }
                }
            }
        }
        .pointerInput(onArrastrarNodo != null) {
            if (onArrastrarNodo != null) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        val geo = geometria(size.width.toFloat(), size.height.toFloat())
                        val i = nodoEn(grafoActual, startOffset, geo, RADIO_NODO.toPx() * 1.6f)
                        nodoArrastrado = i
                        posArrastre = i?.let { grafoActual.sedes[it].x to grafoActual.sedes[it].y }
                    },
                    onDrag = { change, _ ->
                        if (nodoArrastrado != null) {
                            change.consume()
                            val geo = geometria(size.width.toFloat(), size.height.toFloat())
                            geo.aRelativo(change.position)?.let { posArrastre = it }
                        }
                    },
                    onDragEnd = {
                        val i = nodoArrastrado
                        val pos = posArrastre
                        // Se guarda una sola vez, al soltar.
                        if (i != null && pos != null) onArrastrarNodoActual?.invoke(i, pos.first, pos.second)
                        nodoArrastrado = null
                        posArrastre = null
                    },
                    onDragCancel = {
                        nodoArrastrado = null
                        posArrastre = null
                    }
                )
            }
        }

    Canvas(modifier = modifierGestos) {
        val geo = geometria(size.width, size.height)
        val radioPx = RADIO_NODO.toPx()

        // Precalcular posiciones absolutas en pixeles
        val posPixels = Array(grafo.sedes.size) { i ->
            val s = grafo.sedes[i]
            // El nodo que se está arrastrando se dibuja en su posición provisional.
            val (x, y) = posArrastre.takeIf { i == nodoArrastrado } ?: (s.x to s.y)
            geo.aPixeles(x, y)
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
                style = TextStyle(fontSize = 13.sp, color = ColoresAnimacion.TEXTO, fontWeight = FontWeight.Bold)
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
                style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ColoresAnimacion.TEXTO)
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
                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColoresAnimacion.ACTUAL)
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

/** Radio de cada sede en el lienzo. */
private val RADIO_NODO = 26.dp

/**
 * Rectángulo útil del lienzo donde se ubican los centros de las sedes, y conversión entre
 * coordenadas relativas (0..1, lo que se guarda en la BD) y píxeles.
 *
 * x en píxeles = izquierda + x · anchoUtil (igual para y). Al revés: x = (px − izquierda) / anchoUtil.
 */
private class Geometria(val izquierda: Float, val arriba: Float, val anchoUtil: Float, val altoUtil: Float) {
    fun aPixeles(x: Double, y: Double) = Offset(
        x = (izquierda + x * anchoUtil).toFloat(),
        y = (arriba + y * altoUtil).toFloat()
    )

    /** Posición relativa limitada a 0..1, o null si el lienzo es demasiado chico. */
    fun aRelativo(punto: Offset): Pair<Double, Double>? {
        if (anchoUtil <= 0f || altoUtil <= 0f) return null
        val x = ((punto.x - izquierda) / anchoUtil).toDouble().coerceIn(0.0, 1.0)
        val y = ((punto.y - arriba) / altoUtil).toDouble().coerceIn(0.0, 1.0)
        return x to y
    }
}

/**
 * Márgenes según el tamaño real del lienzo. Antes eran 44 dp fijos por lado: en un lienzo bajo
 * casi no quedaba alto útil y las sedes con la misma x (Norte y Sur, Este y Feria) se dibujaban
 * una encima de otra. Ahora arriba solo se reserva el círculo, y abajo el círculo más el nombre y
 * la etiqueta "d = …", que van debajo; si el lienzo es chico, los márgenes se achican en proporción.
 */
private fun Density.geometria(ancho: Float, alto: Float): Geometria {
    val radio = RADIO_NODO.toPx()
    val margenX = minOf(60.dp.toPx(), ancho * 0.1f).coerceAtLeast(radio)
    val arriba = minOf(radio + 10.dp.toPx(), alto * 0.15f)
    val abajo = minOf(radio + 50.dp.toPx(), alto * 0.3f)
    return Geometria(margenX, arriba, ancho - 2 * margenX, alto - arriba - abajo)
}

/** Devuelve el índice del primer nodo cuyo centro está a lo más [radio] px de [punto], o null. */
private fun nodoEn(grafo: GrafoSedes, punto: Offset, geo: Geometria, radio: Float): Int? =
    grafo.sedes.indices.firstOrNull { i ->
        val centro = geo.aPixeles(grafo.sedes[i].x, grafo.sedes[i].y)
        val dx = punto.x - centro.x
        val dy = punto.y - centro.y
        dx * dx + dy * dy <= radio * radio
    }
