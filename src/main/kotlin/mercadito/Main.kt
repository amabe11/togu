package mercadito

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import mercadito.app.App
import mercadito.datos.BaseDeDatos

fun main() {
    // La BD se prepara antes de abrir la ventana, así ninguna pantalla encuentra tablas vacías.
    BaseDeDatos.inicializar()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Sistema Mercadito",
            state = rememberWindowState(size = DpSize(1280.dp, 800.dp)),
        ) {
            App()
        }
    }
}
