package mercadito.animacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Tarjeta con la descripción del paso actual en grande y, debajo, los pasos anteriores en gris
 * (el más reciente primero), para no perder el hilo de lo que pasó.
 *
 * @param pasoActual paso que se muestra, o null si no hay pasos.
 * @param anteriores hasta 3 pasos previos, del más reciente al más antiguo.
 */
@Composable
fun PanelDescripcion(
    pasoActual: PasoAnimacion?,
    anteriores: List<PasoAnimacion>,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (pasoActual?.esHito == true) {
                Text(
                    "★ Hito",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = pasoActual?.descripcion ?: "Sin pasos todavía.",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (anteriores.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                for (paso in anteriores.take(3)) {
                    Text(
                        text = paso.descripcion,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
