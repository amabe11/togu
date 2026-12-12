package mercadito.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import mercadito.envios.PantallaEnvios
import mercadito.inventario.PantallaInventario
import mercadito.sedes.PantallaSedes

/** Pantallas de la app. El título es el texto que aparece en la barra de navegación. */
enum class Pantalla(val titulo: String) {
    INICIO("Inicio"),
    INVENTARIO("Inventario"),
    ENVIOS("Envíos"),
    SEDES("Sedes"),
}

/** Icono de cada pantalla en la barra lateral. */
private fun Pantalla.icono(): ImageVector = when (this) {
    Pantalla.INICIO -> Icons.Filled.Home
    Pantalla.INVENTARIO -> Icons.Filled.Inventory2
    Pantalla.ENVIOS -> Icons.Filled.LocalShipping
    Pantalla.SEDES -> Icons.Filled.Hub
}

/**
 * Raíz de la interfaz: barra de navegación a la izquierda y la pantalla elegida a la derecha.
 * La navegación es solo un estado de Compose (`pantalla`): al cambiarlo, Compose redibuja
 * el contenido. No hace falta una librería de navegación para 4 pantallas.
 */
@Composable
fun App() {
    var pantalla by remember { mutableStateOf(Pantalla.INICIO) }

    TemaMercadito {
        Surface(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(modifier = Modifier.fillMaxHeight()) {
                    Spacer(Modifier.height(12.dp))
                    for (opcion in Pantalla.entries) {
                        NavigationRailItem(
                            selected = pantalla == opcion,
                            onClick = { pantalla = opcion },
                            icon = { Icon(opcion.icono(), contentDescription = opcion.titulo) },
                            label = { Text(opcion.titulo) },
                        )
                    }
                }
                VerticalDivider()
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (pantalla) {
                        Pantalla.INICIO -> PantallaInicio(onNavegar = { pantalla = it })
                        Pantalla.INVENTARIO -> PantallaInventario()
                        Pantalla.ENVIOS -> PantallaEnvios()
                        Pantalla.SEDES -> PantallaSedes()
                    }
                }
            }
        }
    }
}
