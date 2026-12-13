package mercadito.inventario

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mercadito.animacion.ColoresAnimacion
import mercadito.animacion.ControladorAnimacion
import mercadito.animacion.ItemLeyenda
import mercadito.animacion.PlantillaVisualizacion

private val LEYENDA_SEGMENT_TREE = listOf(
    ItemLeyenda(ColoresAnimacion.ACTUAL, "Visitando"),
    ItemLeyenda(ColoresAnimacion.ACEPTADO, "Totalmente dentro (aporta st[nodo])"),
    ItemLeyenda(ColoresAnimacion.DESCARTADO, "Fuera de rango (aporta el neutro)"),
    ItemLeyenda(ColoresAnimacion.PARCIAL, "Parcial (se divide)"),
    ItemLeyenda(ColoresAnimacion.CAMINO, "Recalculado"),
)

/** Color de cada estado del nodo (mismo significado en toda la app, ver ColoresAnimacion). */
private fun colorDe(estado: EstadoNodo): Color = when (estado) {
    EstadoNodo.VISITANDO -> ColoresAnimacion.ACTUAL
    EstadoNodo.DENTRO_DEL_RANGO, EstadoNodo.HOJA_ASIGNADA, EstadoNodo.ACTUALIZADO -> ColoresAnimacion.ACEPTADO
    EstadoNodo.FUERA_DE_RANGO -> ColoresAnimacion.DESCARTADO
    EstadoNodo.PARCIAL -> ColoresAnimacion.PARCIAL
    EstadoNodo.RECALCULADO -> ColoresAnimacion.CAMINO
    EstadoNodo.NORMAL -> ColoresAnimacion.INACTIVO
}

/** El neutro del mínimo (Int.MAX_VALUE) significa "infinito". */
private fun texto(valor: Int): String = if (valor == Int.MAX_VALUE) "∞" else valor.toString()

/** Profundidad del nodo en un árbol 1-indexado: la raíz (1) está en 0, sus hijos (2, 3) en 1, etc. */
private fun profundidad(nodo: Int): Int = 31 - Integer.numberOfLeadingZeros(nodo) // ⌊log₂ nodo⌋

/**
 * Columna derecha de Inventario: selector del árbol animado, botón "Ver construcción" y la
 * plantilla común con el dibujo del Segment Tree y del arreglo de estantes.
 */
@Composable
fun VistaSegmentTree(
    estado: EstadoInventario,
    controlador: ControladorAnimacion<PasoSegmentTree>,
    intentar: (() -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SingleChoiceSegmentedButtonRow {
                Operacion.entries.forEachIndexed { i, op ->
                    SegmentedButton(
                        selected = estado.arbolAnimado == op,
                        onClick = {
                            if (estado.arbolAnimado != op) {
                                estado.arbolAnimado = op
                                // Los pasos cargados eran del otro árbol: se descartan.
                                controlador.cargar(emptyList(), reproducir = false)
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = Operacion.entries.size),
                    ) { Text("Árbol de ${op.etiqueta}") }
                }
            }
            OutlinedButton(
                onClick = { intentar { controlador.cargar(estado.trazaConstruccion()) } },
                enabled = estado.estantes.isNotEmpty(),
            ) { Text("Ver construcción") }
        }

        PlantillaVisualizacion(
            controlador = controlador,
            titulo = "Segment Tree",
            lineasCodigo = CODIGO_SEGMENT_TREE,
            leyenda = LEYENDA_SEGMENT_TREE,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            anchoPanelLateral = 300.dp,
            panelExtra = { paso -> PanelExtraSegmentTree(paso, controlador, estado.arbolAnimado) },
        ) { paso ->
            // Sin pasos todavía: se dibuja el árbol actual, todo en gris.
            val foto = paso ?: estado.arbol(estado.arbolAnimado).let { arbol ->
                PasoSegmentTree(
                    arbol = arbol.st.toList(), valores = arbol.v.toList(), estados = emptyMap(),
                    nodoActual = null, rangoConsulta = null, posicionActualizada = null,
                    resultadoParcial = null, nodosVisitados = 0, descripcion = "", lineaCodigo = 0,
                )
            }
            LienzoSegmentTree(foto, estado.estantes.map { it.categoria })
        }
    }
}

/** Datos numéricos bajo el lienzo: cuánto trabajo hizo el árbol comparado con un recorrido lineal. */
@Composable
private fun PanelExtraSegmentTree(
    paso: PasoSegmentTree?,
    controlador: ControladorAnimacion<PasoSegmentTree>,
    operacion: Operacion,
) {
    val estilo = MaterialTheme.typography.bodyLarge
    if (paso == null) {
        Text(
            "Consulta, vende o pulsa \"Ver construcción\" para animar el árbol.",
            style = estilo,
            color = MaterialTheme.colorScheme.outline,
        )
        return
    }
    val rango = paso.rangoConsulta
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        when {
            rango != null -> {
                Text(
                    "Nodos visitados: ${paso.nodosVisitados} " +
                        "(un recorrido lineal revisaría ${rango.last - rango.first + 1} estantes)",
                    style = estilo,
                    fontWeight = FontWeight.SemiBold,
                )
                // Acumulado = combinación de lo que aportaron los nodos "totalmente dentro" hasta ahora.
                val aportes = controlador.pasos.take(controlador.indice + 1)
                    .filter { p ->
                        val nodo = p.nodoActual
                        nodo != null && p.esHito && p.estados[nodo] == EstadoNodo.DENTRO_DEL_RANGO
                    }
                    .mapNotNull { it.resultadoParcial }
                val acumulado = aportes.fold(operacion.neutro) { a, b -> operacion.combinar(a, b) }
                val detalle = when {
                    aportes.isEmpty() -> "todavía ningún nodo aporta"
                    operacion == Operacion.SUMA -> aportes.joinToString(" + ") { texto(it) } + " = ${texto(acumulado)}"
                    else -> "mín(" + aportes.joinToString(", ") { texto(it) } + ") = ${texto(acumulado)}"
                }
                Text("Resultado parcial acumulado: $detalle", style = estilo)
            }
            paso.posicionActualizada != null -> Text(
                "Nodos visitados: ${paso.nodosVisitados} (solo el camino de la raíz a la hoja " +
                    "${paso.posicionActualizada}: un nodo por nivel, O(log n))",
                style = estilo,
                fontWeight = FontWeight.SemiBold,
            )
            else -> Text(
                "Construcción: cada uno de los ${2 * paso.valores.size - 1} nodos se calcula una sola vez, O(n)",
                style = estilo,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/**
 * Dibuja el árbol de la foto y, debajo, el arreglo de estantes.
 * x de un nodo = centro de las hojas que cubre; y = profundidad × alto de nivel.
 */
@Composable
private fun LienzoSegmentTree(paso: PasoSegmentTree, categorias: List<String>) {
    val n = paso.valores.size
    if (n == 0) return
    // La forma del árbol solo depende de n; nodos() da (nodo, izq, der) de cada nodo existente.
    val nodos = remember(n) { SegmentTree(List(n) { 0 }, Operacion.SUMA).nodos() }
    val medidor = rememberTextMeasurer()

    // Un color animado por nodo: al cambiar de estado se funde suavemente en ~350 ms.
    val colores: Map<Int, Color> = nodos.associate { (nodo, _, _) ->
        nodo to key(nodo) {
            animateColorAsState(
                targetValue = colorDe(paso.estados[nodo] ?: EstadoNodo.NORMAL),
                animationSpec = tween(350),
                label = "colorNodo",
            ).value
        }
    }

    Canvas(Modifier.fillMaxSize()) {
        val margen = 12.dp.toPx()
        val anchoHoja = (size.width - 2 * margen) / n
        val altoArreglo = minOf(size.height * 0.22f, 86.dp.toPx())
        val altoArbol = size.height - altoArreglo - 3 * margen
        val niveles = nodos.maxOf { profundidad(it.first) } + 1
        val altoNivel = altoArbol / niveles
        val radio = minOf(anchoHoja * 0.42f, altoNivel * 0.32f, 30.dp.toPx())

        // Posición de cada nodo: x en el centro de su rango de hojas [izq, der].
        val centros = nodos.associate { (nodo, izq, der) ->
            val x = margen + (izq + der + 1) / 2f * anchoHoja
            val y = margen + profundidad(nodo) * altoNivel + radio
            nodo to Offset(x, y)
        }

        // 1) Aristas padre–hijo (primero, para que queden debajo de los círculos).
        for ((nodo, centro) in centros) {
            val padre = centros[nodo / 2] ?: continue
            if (nodo > 1) drawLine(ColoresAnimacion.BORDE.copy(alpha = 0.5f), padre, centro, strokeWidth = 2.dp.toPx())
        }

        // 2) Nodos: círculo, valor y rango [izq,der] debajo.
        for ((nodo, izq, der) in nodos) {
            val centro = centros.getValue(nodo)
            val relleno = colores[nodo] ?: ColoresAnimacion.INACTIVO
            val esActual = nodo == paso.nodoActual
            drawCircle(relleno, radio, centro)
            drawCircle(
                color = if (esActual) ColoresAnimacion.TEXTO else ColoresAnimacion.BORDE,
                radius = radio,
                center = centro,
                style = Stroke(if (esActual) 4.dp.toPx() else 1.5.dp.toPx()),
            )
            val colorTexto = if (relleno.luminance() > 0.45f) ColoresAnimacion.TEXTO else Color.White
            textoCentrado(
                medidor, texto(paso.arbol.getOrElse(nodo) { 0 }), centro,
                tamanoMax = radio * 0.8f, anchoMax = radio * 1.7f, color = colorTexto, negrita = true,
            )
            val etiqueta = medir(medidor, "[$izq,$der]", minOf(13.sp.toPx(), anchoHoja * 0.28f), ColoresAnimacion.TEXTO, false, anchoHoja * 0.95f)
            drawText(etiqueta, topLeft = Offset(centro.x - etiqueta.size.width / 2f, centro.y + radio + 2.dp.toPx()))
        }

        // 3) Arreglo de estantes debajo, cada celda alineada con su hoja.
        val arriba = size.height - altoArreglo - margen
        val hueco = minOf(anchoHoja * 0.08f, 6.dp.toPx())
        for (k in 0 until n) {
            val esquina = Offset(margen + k * anchoHoja + hueco / 2, arriba)
            val tamano = Size(anchoHoja - hueco, altoArreglo)
            val enRango = paso.rangoConsulta?.contains(k) == true
            val actualizada = paso.posicionActualizada == k
            val (fondo, borde, grosor) = when {
                actualizada -> Triple(ColoresAnimacion.ACEPTADO.copy(alpha = 0.25f), ColoresAnimacion.ACEPTADO, 3.dp.toPx())
                enRango -> Triple(ColoresAnimacion.ACTUAL.copy(alpha = 0.15f), ColoresAnimacion.ACTUAL, 2.dp.toPx())
                else -> Triple(Color.White, ColoresAnimacion.BORDE.copy(alpha = 0.6f), 1.dp.toPx())
            }
            val esquinas = CornerRadius(6.dp.toPx())
            drawRoundRect(fondo, esquina, tamano, esquinas)
            drawRoundRect(borde, esquina, tamano, esquinas, style = Stroke(grosor))

            val chico = minOf(13.sp.toPx(), anchoHoja * 0.26f)
            val centroX = esquina.x + tamano.width / 2
            val categoria = categorias.getOrNull(k)?.let { if (it.length > 3) it.take(3) + "." else it } ?: ""
            val stock = paso.valores[k]
            val lineas = listOf(
                medir(medidor, "[$k]", chico, ColoresAnimacion.BORDE, false, tamano.width),
                medir(medidor, categoria, chico, ColoresAnimacion.BORDE, false, tamano.width),
                medir(medidor, 
                    stock.toString(), minOf(20.sp.toPx(), anchoHoja * 0.38f),
                    if (stock < EstadoInventario.UMBRAL_REPONER) ColoresAnimacion.DESCARTADO else ColoresAnimacion.TEXTO,
                    true, tamano.width,
                ),
            )
            // Reparte las 3 líneas en el alto de la celda.
            val libre = (tamano.height - lineas.sumOf { it.size.height }) / (lineas.size + 1)
            var y = esquina.y + libre
            for (linea in lineas) {
                drawText(linea, topLeft = Offset(centroX - linea.size.width / 2f, y))
                y += linea.size.height + libre
            }
        }
    }
}

/**
 * Mide un texto con tamaño de fuente en píxeles. Si no cabe en [anchoMax], lo vuelve a medir
 * más chico, en proporción: así los números grandes (p. ej. 1000) no se salen del círculo.
 */
private fun DrawScope.medir(
    medidor: TextMeasurer,
    texto: String,
    tamanoPx: Float,
    color: Color,
    negrita: Boolean,
    anchoMax: Float,
): TextLayoutResult {
    fun con(px: Float) = medidor.measure(
        texto,
        TextStyle(fontSize = px.toSp(), color = color, fontWeight = if (negrita) FontWeight.Bold else FontWeight.Normal),
    )
    val primero = con(tamanoPx)
    if (primero.size.width <= anchoMax || primero.size.width == 0) return primero
    return con(tamanoPx * anchoMax / primero.size.width)
}

private fun DrawScope.textoCentrado(
    medidor: TextMeasurer,
    texto: String,
    centro: Offset,
    tamanoMax: Float,
    anchoMax: Float,
    color: Color,
    negrita: Boolean,
) {
    val medido = medir(medidor, texto, tamanoMax, color, negrita, anchoMax)
    drawText(medido, topLeft = Offset(centro.x - medido.size.width / 2f, centro.y - medido.size.height / 2f))
}
