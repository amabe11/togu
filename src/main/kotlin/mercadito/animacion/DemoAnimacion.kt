package mercadito.animacion

// PROVISIONAL: demo para validar el framework de animación. Se quita en A6.

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

/** Foto inmutable de un paso de la búsqueda del máximo. */
data class PasoDemo(
    val arreglo: List<Int>,
    /** Índice que se está comparando, o -1 si todavía no empieza el recorrido. */
    val i: Int,
    val iMax: Int,
    val maximo: Int,
    val terminado: Boolean,
    override val descripcion: String,
    override val lineaCodigo: Int,
    override val esHito: Boolean = false,
) : PasoAnimacion

val LINEAS_DEMO = listOf(
    "var maximo = a[0]",
    "var iMax = 0",
    "for (i in 1 until a.size) {",
    "    if (a[i] > maximo) {",
    "        maximo = a[i]; iMax = i",
    "return maximo",
)

/**
 * Busca el máximo de [a]. Si [pasos] no es null, agrega una foto del estado en cada línea:
 * la animación sale de esta misma ejecución, no de una simulación aparte.
 */
fun buscarMaximo(a: List<Int>, pasos: MutableList<PasoDemo>? = null): Int {
    var maximo = a[0]
    var iMax = 0
    pasos?.add(PasoDemo(a.toList(), -1, iMax, maximo, false, "Empezamos suponiendo que el máximo es a[0] = $maximo", 1))
    pasos?.add(PasoDemo(a.toList(), -1, iMax, maximo, false, "Guardamos su posición: iMax = 0", 2))
    for (i in 1 until a.size) {
        pasos?.add(PasoDemo(a.toList(), i, iMax, maximo, false, "Revisamos a[$i] = ${a[i]}", 3))
        pasos?.add(PasoDemo(a.toList(), i, iMax, maximo, false, "¿${a[i]} > $maximo?", 4))
        if (a[i] > maximo) {
            maximo = a[i]
            iMax = i
            pasos?.add(PasoDemo(a.toList(), i, iMax, maximo, false, "Sí: nuevo máximo $maximo en la posición $i", 5, esHito = true))
        }
    }
    pasos?.add(PasoDemo(a.toList(), -1, iMax, maximo, true, "Fin: el máximo es $maximo (posición $iMax)", 6, esHito = true))
    return maximo
}

/** Sección de la pantalla de inicio con un botón que genera un arreglo al azar y lo anima. */
@Composable
fun DemoAnimacion(modifier: Modifier = Modifier) {
    val controlador = rememberControladorAnimacion<PasoDemo>()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            val arreglo = List(8) { Random.nextInt(1, 100) }
            val pasos = mutableListOf<PasoDemo>()
            buscarMaximo(arreglo, pasos)
            controlador.cargar(pasos)
        }) { Text("Probar animación") }

        PlantillaVisualizacion(
            controlador = controlador,
            titulo = "Demo: búsqueda del máximo",
            lineasCodigo = LINEAS_DEMO,
            leyenda = listOf(
                ItemLeyenda(ColoresAnimacion.ACTUAL, "Actual"),
                ItemLeyenda(ColoresAnimacion.PARCIAL, "Máximo parcial"),
                ItemLeyenda(ColoresAnimacion.ACEPTADO, "Máximo final"),
                ItemLeyenda(ColoresAnimacion.INACTIVO, "Sin revisar"),
            ),
            // Altura fija: la pantalla de inicio tiene scroll vertical y la plantilla necesita un alto acotado.
            modifier = Modifier.fillMaxWidth().height(640.dp),
            panelExtra = { paso ->
                Text(
                    if (paso == null) "maximo = –   iMax = –" else "maximo = ${paso.maximo}   iMax = ${paso.iMax}",
                    style = MaterialTheme.typography.titleMedium,
                )
            },
        ) { paso ->
            LienzoDemo(paso)
        }
    }
}

@Composable
private fun LienzoDemo(paso: PasoDemo?) {
    val medidor = rememberTextMeasurer()
    Canvas(Modifier.fillMaxSize()) {
        val arreglo = paso?.arreglo ?: return@Canvas
        val n = arreglo.size
        val lado = minOf(size.width / (n + 1), size.height / 3)
        val separacion = lado / (n + 1)
        val inicioX = (size.width - n * lado - (n - 1) * separacion) / 2
        val y = (size.height - lado) / 2

        for (k in 0 until n) {
            // Revisado = ya pasó por el for (o el recorrido terminó).
            val revisado = paso.terminado || k == 0 || (paso.i != -1 && k <= paso.i)
            val relleno = when {
                paso.terminado && k == paso.iMax -> ColoresAnimacion.ACEPTADO
                k == paso.i -> ColoresAnimacion.ACTUAL
                k == paso.iMax -> ColoresAnimacion.PARCIAL
                revisado -> Color.White
                else -> ColoresAnimacion.INACTIVO
            }
            val esquina = Offset(inicioX + k * (lado + separacion), y)
            drawRoundRect(relleno, esquina, Size(lado, lado), CornerRadius(12f))
            drawRoundRect(ColoresAnimacion.BORDE, esquina, Size(lado, lado), CornerRadius(12f), style = Stroke(3f))

            val colorTexto = if (relleno == Color.White || relleno == ColoresAnimacion.INACTIVO) ColoresAnimacion.TEXTO else Color.White
            val valor = medidor.measure(arreglo[k].toString(), TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold, color = colorTexto))
            drawText(valor, topLeft = esquina + Offset((lado - valor.size.width) / 2, (lado - valor.size.height) / 2))

            val indice = medidor.measure("[$k]", TextStyle(fontSize = 16.sp, color = ColoresAnimacion.TEXTO))
            drawText(indice, topLeft = Offset(esquina.x + (lado - indice.size.width) / 2, y + lado + 8f))
        }
    }
}
