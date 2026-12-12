package mercadito.envios

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Pantalla provisional del módulo Envíos. La reemplaza B. */
@Composable
fun PantallaEnvios() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Módulo en construcción, responsable B", style = MaterialTheme.typography.headlineMedium)
    }
}
