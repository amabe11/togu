package mercadito.animacion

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Plantilla común de todas las animaciones. Cada módulo solo aporta el dibujo ([lienzo]) y,
 * si quiere, un panel extra; el código, la descripción y los controles ya vienen incluidos.
 *
 * ```
 * ┌ título ─────────────────────────── leyenda ┐
 * │ lienzo (todo el espacio)   │ PanelCodigo    │
 * │                            │                │
 * │ panelExtra (opcional)      │ PanelDescripcion│
 * ├────────────── BarraControlesAnimacion ──────┤
 * ```
 *
 * [lienzo] se llama SIEMPRE, también con `null` cuando todavía no hay pasos: así un módulo
 * puede dibujar su estado inicial (por ejemplo el grafo sin recorrer). En ese caso se muestra
 * encima el aviso "Ejecuta una operación para ver la animación".
 *
 * @param lineasCodigo código que se muestra a la derecha; `PasoAnimacion.lineaCodigo` indexa desde 1.
 * @param anchoPanelLateral ancho de la columna de código y descripción. Bájalo si la plantilla
 *   comparte la pantalla con otros paneles y el lienzo queda angosto.
 */
@Composable
fun <T : PasoAnimacion> PlantillaVisualizacion(
    controlador: ControladorAnimacion<T>,
    titulo: String,
    lineasCodigo: List<String>,
    leyenda: List<ItemLeyenda>,
    modifier: Modifier = Modifier,
    anchoPanelLateral: Dp = 380.dp,
    panelExtra: (@Composable (T?) -> Unit)? = null,
    lienzo: @Composable (T?) -> Unit,
) {
    val paso = controlador.pasoActual
    // Los 3 pasos anteriores, del más reciente al más antiguo.
    val anteriores = controlador.pasos
        .subList((controlador.indice - 3).coerceAtLeast(0), controlador.indice.coerceAtMost(controlador.pasos.size))
        .reversed()

    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(16.dp))
            LeyendaColores(leyenda, Modifier.weight(1f))
        }

        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val forma = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(forma)
                        .background(ColoresAnimacion.FONDO_LIENZO)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
                ) {
                    Box(Modifier.fillMaxSize()) { lienzo(paso) }
                    if (!controlador.hayPasos) {
                        Surface(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(8.dp),
                            tonalElevation = 2.dp,
                        ) {
                            Text(
                                "Ejecuta una operación para ver la animación",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                }
                panelExtra?.invoke(paso)
            }

            Column(
                modifier = Modifier.width(anchoPanelLateral).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PanelCodigo(lineasCodigo, paso?.lineaCodigo, Modifier.weight(1f).fillMaxWidth())
                PanelDescripcion(paso, anteriores, Modifier.fillMaxWidth())
            }
        }

        BarraControlesAnimacion(controlador)
    }
}
