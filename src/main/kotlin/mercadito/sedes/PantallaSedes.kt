package mercadito.sedes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Pantalla provisional del módulo Sedes. La reemplaza C. */
@Composable
fun PantallaSedes() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Módulo en construcción, responsable C", style = MaterialTheme.typography.headlineMedium)
    }
}
