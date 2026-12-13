package mercadito.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mercadito.datos.BaseDeDatos

/** Datos que muestra cada tarjeta de módulo en la pantalla de inicio. */
private data class InfoModulo(
    val pantalla: Pantalla,
    val icono: ImageVector,
    val problema: String,
    val algoritmo: String,
    val complejidad: String,
    val responsable: String,
    val integrante: String,
)

private val modulos = listOf(
    InfoModulo(
        pantalla = Pantalla.INVENTARIO,
        icono = Icons.Filled.Inventory2,
        problema = "Stock total o mínimo en los estantes [a, b], con ventas y reposiciones.",
        algoritmo = "Segment Tree (suma y mínimo) con actualización puntual",
        complejidad = "O(log n) por consulta y actualización",
        responsable = "A",
        integrante = "Alvin Alejo",
    ),
    InfoModulo(
        pantalla = Pantalla.ENVIOS,
        icono = Icons.Filled.LocalShipping,
        problema = "Capacidad mínima del camión para despachar los paquetes, en orden, en D días.",
        algoritmo = "Búsqueda binaria sobre la respuesta + factibilidad",
        complejidad = "O(n·log(suma − máx))",
        responsable = "B",
        integrante = "Diego Machicao",
    ),
    InfoModulo(
        pantalla = Pantalla.SEDES,
        icono = Icons.Filled.Hub,
        problema = "Distancia mínima entre sedes y matriz completa de distancias.",
        algoritmo = "Dijkstra con set<pair> (TreeSet)",
        complejidad = "O((V + E)·log V)",
        responsable = "C",
        integrante = "Paolo Elias",
    ),
)

/**
 * Pantalla de bienvenida: presenta el sistema, enlaza a los 3 módulos, permite restaurar
 * los datos de ejemplo antes de una demostración y muestra a los integrantes.
 */
@Composable
fun PantallaInicio(onNavegar: (Pantalla) -> Unit) {
    var confirmando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            "Sistema Mercadito",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Gestión de un mercadito con tres algoritmos de Algorítmica II. " +
                "Cada módulo resuelve un problema real del negocio con datos en SQLite " +
                "y anima la ejecución del algoritmo paso a paso.",
            style = MaterialTheme.typography.bodyLarge,
        )

        // Altura intrínseca máxima: las 3 tarjetas miden lo mismo y sus botones quedan alineados abajo.
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        ) {
            for (modulo in modulos) {
                TarjetaModulo(modulo, onIr = { onNavegar(modulo.pantalla) }, modifier = Modifier.weight(1f))
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { confirmando = true }) {
                Icon(Icons.Filled.RestartAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Restaurar datos de ejemplo")
            }
            mensaje?.let {
                Spacer(Modifier.width(16.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
        }

        SeccionIntegrantes()
    }

    if (confirmando) {
        AlertDialog(
            onDismissRequest = { confirmando = false },
            title = { Text("¿Restaurar datos de ejemplo?") },
            text = {
                Text(
                    "Se borrarán todos los estantes, movimientos, paquetes, cálculos, sedes y rutas, " +
                        "y se cargarán de nuevo los datos de ejemplo."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmando = false
                    mensaje = try {
                        BaseDeDatos.restaurarDatosDeEjemplo()
                        "Datos de ejemplo restaurados."
                    } catch (e: Exception) {
                        "No se pudo restaurar: ${e.message}"
                    }
                }) { Text("Restaurar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmando = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun TarjetaModulo(modulo: InfoModulo, onIr: () -> Unit, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier.padding(20.dp).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    modulo.icono,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(36.dp),
                )
                Spacer(Modifier.width(12.dp))
                Text(modulo.pantalla.titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Dato("Problema", modulo.problema)
            Dato("Algoritmo", modulo.algoritmo)
            Dato("Complejidad", modulo.complejidad)
            Dato("Responsable", modulo.integrante)
            Spacer(Modifier.weight(1f))
            Button(onClick = onIr) {
                Text("Ir a ${modulo.pantalla.titulo}")
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(valor, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Integrantes del equipo, con el módulo que desarrolló cada uno (los mismos nombres que en el README). */
@Composable
private fun SeccionIntegrantes() {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Integrantes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            HorizontalDivider()
            for (modulo in modulos) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        modulo.integrante,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.width(220.dp),
                    )
                    Text(
                        "${modulo.pantalla.titulo} · ${modulo.algoritmo}" +
                            if (modulo.responsable == "A") " · base del proyecto e integración" else "",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}
