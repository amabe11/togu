package mercadito.animacion

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.TooltipArea
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LastPage
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Barra de controles del reproductor: botones de navegación, progreso arrastrable y velocidad.
 * Solo llama a métodos de [controlador]; no guarda estado propio.
 */
@Composable
fun <T : PasoAnimacion> BarraControlesAnimacion(
    controlador: ControladorAnimacion<T>,
    modifier: Modifier = Modifier,
) {
    val hayPasos = controlador.hayPasos
    val total = controlador.pasos.size

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        BotonControl(Icons.Filled.FirstPage, "Inicio", hayPasos) { controlador.irAlInicio() }
        BotonControl(Icons.Filled.FastRewind, "Hito anterior", hayPasos) { controlador.anteriorHito() }
        BotonControl(Icons.AutoMirrored.Filled.NavigateBefore, "Anterior", hayPasos) { controlador.anterior() }
        ConTooltip(if (controlador.reproduciendo) "Pausar" else "Reproducir") {
            FilledIconButton(onClick = { controlador.alternar() }, enabled = hayPasos) {
                Icon(
                    if (controlador.reproduciendo) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (controlador.reproduciendo) "Pausar" else "Reproducir",
                )
            }
        }
        BotonControl(Icons.AutoMirrored.Filled.NavigateNext, "Siguiente", hayPasos) { controlador.siguiente() }
        BotonControl(Icons.Filled.FastForward, "Hito siguiente", hayPasos) { controlador.siguienteHito() }
        BotonControl(Icons.AutoMirrored.Filled.LastPage, "Final", hayPasos) { controlador.irAlFinal() }

        Spacer(Modifier.width(12.dp))

        // Progreso: el slider va de 0 al último índice; al arrastrarlo se salta a ese paso.
        Slider(
            value = controlador.indice.toFloat(),
            onValueChange = { controlador.irA(it.roundToInt()) },
            valueRange = 0f..maxOf(1, total - 1).toFloat(),
            enabled = total > 1,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "Paso ${if (hayPasos) controlador.indice + 1 else 0} de $total",
            style = MaterialTheme.typography.bodyMedium,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp),
        )

        // Velocidad: a la izquierda Lento (2000 ms), a la derecha Rápido (100 ms).
        // Por eso el valor del slider es la velocidad "invertida".
        // softWrap = false: en ventanas angostas los textos se partían letra por letra ("Rá/pi/do").
        Text("Lento", style = MaterialTheme.typography.bodySmall, softWrap = false)
        Slider(
            value = (ControladorAnimacion.VELOCIDAD_MAX + ControladorAnimacion.VELOCIDAD_MIN - controlador.velocidadMs).toFloat(),
            onValueChange = {
                controlador.velocidadMs =
                    ControladorAnimacion.VELOCIDAD_MAX + ControladorAnimacion.VELOCIDAD_MIN - it.roundToInt()
            },
            valueRange = ControladorAnimacion.VELOCIDAD_MIN.toFloat()..ControladorAnimacion.VELOCIDAD_MAX.toFloat(),
            modifier = Modifier.width(110.dp),
        )
        Text("Rápido", style = MaterialTheme.typography.bodySmall, softWrap = false)
    }
}

@Composable
private fun BotonControl(icono: ImageVector, texto: String, habilitado: Boolean, onClick: () -> Unit) {
    ConTooltip(texto) {
        IconButton(onClick = onClick, enabled = habilitado) {
            Icon(icono, contentDescription = texto)
        }
    }
}

/** Muestra [texto] en un globo al dejar el mouse encima de [contenido] (tooltip de escritorio). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConTooltip(texto: String, contenido: @Composable () -> Unit) {
    TooltipArea(
        tooltip = {
            Surface(
                color = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                shape = MaterialTheme.shapes.small,
            ) {
                Text(texto, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(8.dp, 4.dp))
            }
        },
        delayMillis = 400,
    ) {
        contenido()
    }
}
