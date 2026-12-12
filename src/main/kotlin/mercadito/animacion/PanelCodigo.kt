package mercadito.animacion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Muestra el código del algoritmo con números de línea y resalta [lineaActiva].
 *
 * @param lineas una entrada por línea de código.
 * @param lineaActiva número de línea desde 1 (el `lineaCodigo` del paso), o null para no resaltar.
 */
@Composable
fun PanelCodigo(lineas: List<String>, lineaActiva: Int?, modifier: Modifier = Modifier) {
    val estadoLista = rememberLazyListState()
    val indiceActivo = lineaActiva?.minus(1)

    // Cada vez que cambia la línea activa, se desplaza suavemente para que quede a la vista,
    // dejando 2 líneas de contexto por encima.
    LaunchedEffect(indiceActivo) {
        if (indiceActivo != null && indiceActivo in lineas.indices) {
            estadoLista.animateScrollToItem((indiceActivo - 2).coerceAtLeast(0))
        }
    }

    OutlinedCard(modifier = modifier) {
        LazyColumn(state = estadoLista, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            itemsIndexed(lineas) { i, linea ->
                LineaCodigo(numero = i + 1, texto = linea, activa = i == indiceActivo)
            }
        }
    }
}

@Composable
private fun LineaCodigo(numero: Int, texto: String, activa: Boolean) {
    val fondo = if (activa) ColoresAnimacion.ACTUAL.copy(alpha = 0.15f) else Color.Transparent
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(fondo),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Barra lateral de color: se ve aunque el fondo claro se pierda en el proyector.
        Box(
            Modifier
                .width(5.dp)
                .fillMaxHeight()
                .background(if (activa) ColoresAnimacion.ACTUAL else Color.Transparent)
        )
        Text(
            text = numero.toString().padStart(2),
            fontFamily = FontFamily.Monospace,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(start = 8.dp, end = 10.dp),
        )
        Text(
            text = texto,
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            fontWeight = if (activa) FontWeight.Bold else FontWeight.Normal,
            color = if (activa) ColoresAnimacion.ACTUAL else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(vertical = 2.dp, horizontal = 4.dp),
        )
    }
}
