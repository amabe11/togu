package mercadito.inventario

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Pantalla provisional del módulo Inventario. La reemplaza A. */
@Composable
fun PantallaInventario() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Módulo en construcción, responsable A", style = MaterialTheme.typography.headlineMedium)
    }
}
