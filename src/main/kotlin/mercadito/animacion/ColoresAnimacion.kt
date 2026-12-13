package mercadito.animacion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Colores comunes de las animaciones. Los 3 módulos usan los mismos para que el significado
 * sea igual en toda la app (azul = lo que se procesa ahora, verde = aceptado, etc.).
 * Son tonos saturados y oscuros para que se distingan bien en un proyector.
 */
object ColoresAnimacion {
    /** Elemento que se está procesando en este paso. */
    val ACTUAL = Color(0xFF1E66D0)

    /** Elemento aceptado, resultado final o ya resuelto. */
    val ACEPTADO = Color(0xFF2E9E44)

    /** Elemento descartado o rechazado. */
    val DESCARTADO = Color(0xFFD93025)

    /** Resultado parcial: se usa, pero todavía puede cambiar. */
    val PARCIAL = Color(0xFFF2A100)

    /** Elemento que todavía no participa o ya no importa. */
    val INACTIVO = Color(0xFFB0B5AE)

    /** Camino o recorrido elegido (por ejemplo, la ruta más corta). */
    val CAMINO = Color(0xFF8E3FC4)

    /** Texto dibujado sobre el lienzo. */
    val TEXTO = Color(0xFF1B1C18)

    /** Bordes de nodos, celdas y aristas. */
    val BORDE = Color(0xFF4A4F47)

    /** Fondo del área de dibujo. */
    val FONDO_LIENZO = Color(0xFFF7F9F4)
}

/** Una entrada de la leyenda: un color y lo que significa. */
data class ItemLeyenda(val color: Color, val texto: String)

/**
 * Muestra la leyenda: un círculo de color seguido de su significado, alineada a la derecha.
 * Si no cabe en una línea, los ítems bajan a la siguiente (FlowRow) en vez de cortarse.
 */
@Composable
fun LeyendaColores(items: List<ItemLeyenda>, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.End),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (item in items) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(16.dp)
                        .background(item.color, CircleShape)
                        .border(1.dp, ColoresAnimacion.BORDE, CircleShape)
                )
                Spacer(Modifier.width(6.dp))
                Text(item.texto, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
