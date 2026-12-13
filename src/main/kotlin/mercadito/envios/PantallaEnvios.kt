package mercadito.envios

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mercadito.animacion.ColoresAnimacion
import mercadito.animacion.ItemLeyenda
import mercadito.animacion.PlantillaVisualizacion
import mercadito.animacion.rememberControladorAnimacion

/**
 * Pantalla principal del módulo Envíos (Capacidad mínima con Búsqueda Binaria).
 * Diseño en dos columnas: panel de control y gestión de datos a la izquierda (~40%),
 * y área de visualización del algoritmo a la derecha (~60%).
 */
@Composable
fun PantallaEnvios() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val controlador = rememberControladorAnimacion<PasoBusqueda>()

    var paquetes by remember { mutableStateOf<List<Paquete>>(emptyList()) }
    var calculos by remember { mutableStateOf<List<CalculoEnvio>>(emptyList()) }

    var diasTexto by remember { mutableStateOf("2") }
    var capacidadResultado by remember { mutableStateOf<Int?>(null) }
    var planResultado by remember { mutableStateOf<String?>(null) }
    var iteracionesResultado by remember { mutableStateOf<Int?>(null) }
    var pasosBusqueda by remember { mutableStateOf<List<PasoBusqueda>?>(null) }
    var pesosAnimacion by remember { mutableStateOf<List<Int>?>(null) }
    var diasAnimacion by remember { mutableStateOf<Int?>(null) }
    var mostrarPanelGestion by remember { mutableStateOf(true) }

    // Estados de diálogos
    var mostrarDialogoAgregar by remember { mutableStateOf(false) }
    var paqueteAEditar by remember { mutableStateOf<Paquete?>(null) }
    var paqueteAEliminar by remember { mutableStateOf<Paquete?>(null) }

    fun cargarDatos() {
        try {
            paquetes = EnviosRepositorio.listarPaquetes()
            calculos = EnviosRepositorio.listarCalculos()
        } catch (e: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar("Error al cargar datos: ${e.message ?: e.toString()}")
            }
        }
    }

    LaunchedEffect(Unit) {
        cargarDatos()
    }

    fun ejecutarCalculo() {
        val dias = diasTexto.toIntOrNull()
        if (dias == null || dias < 1) {
            scope.launch {
                snackbarHostState.showSnackbar("El número de días debe ser un entero mayor o igual a 1.")
            }
            return
        }

        if (paquetes.isEmpty()) {
            scope.launch {
                snackbarHostState.showSnackbar("No hay paquetes en la cola de despacho.")
            }
            return
        }

        try {
            val pesos = paquetes.map { it.peso }
            val algoritmo = CapacidadMinima(pesos, dias)
            val pasos = mutableListOf<PasoBusqueda>()
            val capMin = algoritmo.resolver(pasos)

            val totalIteraciones = pasos.lastOrNull()?.iteraciones?.size ?: 0

            // Guardar resultado del cálculo en la base de datos
            EnviosRepositorio.guardarCalculo(
                dias = dias,
                cantidadPaquetes = paquetes.size,
                capacidadMinima = capMin,
                iteraciones = totalIteraciones
            )

            // Construir plan de carga detallado por día
            val asignaciones = algoritmo.asignacionDias(capMin)
            val planTexto = construirPlanDeCarga(paquetes, asignaciones)

            capacidadResultado = capMin
            planResultado = planTexto
            iteracionesResultado = totalIteraciones
            pasosBusqueda = pasos
            pesosAnimacion = pesos
            diasAnimacion = dias

            // Cargar los pasos en el controlador de animación
            controlador.cargar(pasos)

            // Recargar lista de cálculos
            calculos = EnviosRepositorio.listarCalculos()
        } catch (e: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar("Error durante el cálculo: ${e.message ?: e.toString()}")
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Columna izquierda (~34%, con scroll vertical y opción de ocultar para ampliar la animación)
            if (mostrarPanelGestion) {
                Column(
                    modifier = Modifier
                        .weight(0.34f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Título de la sección y botón para colapsar el panel izquierdo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            "Gestión de Envíos",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { mostrarPanelGestion = false }) {
                            Icon(
                                Icons.Default.ChevronLeft,
                                contentDescription = "Ocultar panel de gestión"
                            )
                        }
                    }

                    // Sección 1: Cola de despacho
                    SeccionColaDespacho(
                        paquetes = paquetes,
                        onAgregarClick = { mostrarDialogoAgregar = true },
                        onEditarClick = { paquete -> paqueteAEditar = paquete },
                        onEliminarClick = { paquete -> paqueteAEliminar = paquete },
                        onMoverClick = { paquete, haciaArriba ->
                            try {
                                EnviosRepositorio.moverPaquete(paquete.id, haciaArriba)
                                cargarDatos()
                            } catch (e: Exception) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Error al mover paquete: ${e.message}")
                                }
                            }
                        }
                    )

                    // Sección 2: Parámetros
                    SeccionParametros(
                        diasTexto = diasTexto,
                        onDiasChange = { diasTexto = it },
                        cantPaquetes = paquetes.size,
                        onCalcularClick = { ejecutarCalculo() }
                    )

                    // Sección 3: Resultado del cálculo
                    capacidadResultado?.let { capMin ->
                        SeccionResultado(
                            capacidadMinima = capMin,
                            planDeCarga = planResultado ?: "",
                            iteraciones = iteracionesResultado ?: 0
                        )
                    }

                    // Sección 4: Historial de cálculos
                    SeccionHistorial(calculos = calculos)
                }
            } else {
                Column(
                    modifier = Modifier
                        .width(44.dp)
                        .fillMaxHeight()
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(onClick = { mostrarPanelGestion = true }) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Mostrar panel de gestión"
                        )
                    }
                }
            }

            VerticalDivider()

            // Columna derecha (~66% o 100% si el panel izquierdo está oculto): Visualización (B5)
            val pesos = pesosAnimacion ?: paquetes.map { it.peso }
            val dias = diasAnimacion ?: (diasTexto.toIntOrNull()?.coerceAtLeast(1) ?: 1)

            // Leyenda concisa para que título y leyenda quepan en una sola fila sin envolverse verticalmente.
            val leyenda = listOf(
                ItemLeyenda(ColoresAnimacion.ACTUAL, "izq"),
                ItemLeyenda(ColoresAnimacion.CAMINO, "der"),
                ItemLeyenda(ColoresAnimacion.PARCIAL, "mid"),
                ItemLeyenda(ColoresAnimacion.INACTIVO, "Descartada"),
                ItemLeyenda(ColoresAnimacion.DESCARTADO, "No entra"),
                ItemLeyenda(ColoresAnimacion.ACEPTADO, "Entra")
            )

            PlantillaVisualizacion(
                controlador = controlador,
                titulo = "Búsqueda binaria",
                lineasCodigo = CODIGO_BUSQUEDA,
                leyenda = leyenda,
                modifier = Modifier
                    .weight(if (mostrarPanelGestion) 0.66f else 1f)
                    .fillMaxHeight(),
                anchoPanelLateral = 300.dp,
                panelExtra = { paso -> PanelIteraciones(paso, pesos, dias) },
            ) { paso ->
                VistaBusquedaBinaria(paso = paso, pesos = pesos, dias = dias)
            }
        }
    }

    // Diálogo Agregar Paquete
    if (mostrarDialogoAgregar) {
        DialogoPaquete(
            titulo = "Agregar paquete",
            descripcionInicial = "",
            pesoInicial = "",
            onDismiss = { mostrarDialogoAgregar = false },
            onConfirmar = { desc, peso ->
                try {
                    EnviosRepositorio.agregarPaquete(desc, peso)
                    cargarDatos()
                    mostrarDialogoAgregar = false
                } catch (e: Exception) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Error al agregar paquete: ${e.message}")
                    }
                }
            }
        )
    }

    // Diálogo Editar Paquete
    paqueteAEditar?.let { paquete ->
        DialogoPaquete(
            titulo = "Editar paquete #${paquete.orden}",
            descripcionInicial = paquete.descripcion,
            pesoInicial = paquete.peso.toString(),
            onDismiss = { paqueteAEditar = null },
            onConfirmar = { desc, peso ->
                try {
                    EnviosRepositorio.editarPaquete(paquete.id, desc, peso)
                    cargarDatos()
                    paqueteAEditar = null
                } catch (e: Exception) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Error al editar paquete: ${e.message}")
                    }
                }
            }
        )
    }

    // Diálogo Eliminar Paquete
    paqueteAEliminar?.let { paquete ->
        AlertDialog(
            onDismissRequest = { paqueteAEliminar = null },
            title = { Text("Eliminar paquete") },
            text = { Text("¿Desea eliminar el paquete #${paquete.orden} \"${paquete.descripcion}\" (${paquete.peso} kg)?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        try {
                            EnviosRepositorio.eliminarPaquete(paquete.id)
                            cargarDatos()
                            paqueteAEliminar = null
                        } catch (e: Exception) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Error al eliminar paquete: ${e.message}")
                            }
                        }
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { paqueteAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SeccionColaDespacho(
    paquetes: List<Paquete>,
    onAgregarClick: () -> Unit,
    onEditarClick: (Paquete) -> Unit,
    onEliminarClick: (Paquete) -> Unit,
    onMoverClick: (Paquete, Boolean) -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cola de despacho", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(onClick = onAgregarClick) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Agregar")
                }
            }

            if (paquetes.isEmpty()) {
                Text("No hay paquetes registrados en la cola.", style = MaterialTheme.typography.bodyMedium)
            } else {
                // Encabezados de tabla
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("N°", modifier = Modifier.weight(0.10f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    Text("Descripción", modifier = Modifier.weight(0.41f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    Text("Peso", modifier = Modifier.weight(0.19f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    Text("Acciones", modifier = Modifier.weight(0.30f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }
                HorizontalDivider()

                // Filas
                paquetes.forEachIndexed { index, paquete ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${paquete.orden}", modifier = Modifier.weight(0.10f), style = MaterialTheme.typography.bodySmall)
                        Text(paquete.descripcion, modifier = Modifier.weight(0.41f), style = MaterialTheme.typography.bodySmall)
                        Text("${paquete.peso} kg", modifier = Modifier.weight(0.19f), style = MaterialTheme.typography.bodySmall)
                        Row(modifier = Modifier.weight(0.30f), horizontalArrangement = Arrangement.Start) {
                            IconButton(
                                onClick = { onMoverClick(paquete, true) },
                                enabled = index > 0,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "Subir", modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { onMoverClick(paquete, false) },
                                enabled = index < paquetes.lastIndex,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = "Bajar", modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { onEditarClick(paquete) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar", modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { onEliminarClick(paquete) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (index < paquetes.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    }
                }
            }

            HorizontalDivider()

            // Resumen
            val totalPeso = paquetes.sumOf { it.peso }
            val maxPeso = paquetes.maxOfOrNull { it.peso } ?: 0
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Resumen de cola:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("• Cantidad de paquetes: ${paquetes.size}", style = MaterialTheme.typography.bodyMedium)
                Text("• Peso total: $totalPeso kg", style = MaterialTheme.typography.bodyMedium)
                Text("• Paquete más pesado: $maxPeso kg", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun SeccionParametros(
    diasTexto: String,
    onDiasChange: (String) -> Unit,
    cantPaquetes: Int,
    onCalcularClick: () -> Unit
) {
    val diasInt = diasTexto.toIntOrNull()
    val parametroValido = cantPaquetes > 0 && diasInt != null && diasInt >= 1

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Parámetros", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = diasTexto,
                onValueChange = onDiasChange,
                label = { Text("Días disponibles (D)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = diasInt == null || diasInt < 1
            )

            Button(
                onClick = onCalcularClick,
                enabled = parametroValido,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Calculate, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Calcular capacidad mínima")
            }
        }
    }
}

@Composable
private fun SeccionResultado(
    capacidadMinima: Int,
    planDeCarga: String,
    iteraciones: Int
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Resultado",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                "Capacidad mínima: $capacidadMinima kg",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Plan de carga:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    planDeCarga,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(
                "Iteraciones de búsqueda binaria: $iteraciones",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SeccionHistorial(calculos: List<CalculoEnvio>) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Historial", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            if (calculos.isEmpty()) {
                Text("No hay cálculos guardados aún.", style = MaterialTheme.typography.bodyMedium)
            } else {
                calculos.take(10).forEach { calc ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            "#${calc.id} — Capacidad: ${calc.capacidadMinima} kg en ${calc.dias} días",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${calc.cantidadPaquetes} paquetes · ${calc.iteraciones} iteraciones · ${calc.fecha}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                }
            }
        }
    }
}

@Composable
private fun DialogoPaquete(
    titulo: String,
    descripcionInicial: String,
    pesoInicial: String,
    onDismiss: () -> Unit,
    onConfirmar: (descripcion: String, peso: Int) -> Unit
) {
    var descripcion by remember { mutableStateOf(descripcionInicial) }
    var pesoTexto by remember { mutableStateOf(pesoInicial) }

    val pesoInt = pesoTexto.toIntOrNull()
    val esValido = descripcion.isNotBlank() && pesoInt != null && pesoInt > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titulo) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción del paquete") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = descripcion.isBlank()
                )
                OutlinedTextField(
                    value = pesoTexto,
                    onValueChange = { pesoTexto = it },
                    label = { Text("Peso (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    isError = pesoInt == null || pesoInt <= 0
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pInt = pesoInt
                    if (descripcion.isNotBlank() && pInt != null && pInt > 0) {
                        onConfirmar(descripcion.trim(), pInt)
                    }
                },
                enabled = esValido
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

/**
 * Genera el texto explicativo del plan de despacho por días.
 * Ejemplo: "Día 1: paquetes 1–5 (150 kg) · Día 2: paquetes 6–7 (130 kg)"
 */
private fun construirPlanDeCarga(paquetes: List<Paquete>, asignaciones: List<Int>): String {
    if (paquetes.isEmpty() || asignaciones.isEmpty()) return ""
    val maxDia = asignaciones.maxOrNull() ?: 1
    val partes = mutableListOf<String>()

    for (d in 1..maxDia) {
        val indicesDia = paquetes.indices.filter { asignaciones[it] == d }
        if (indicesDia.isNotEmpty()) {
            val minOrden = paquetes[indicesDia.first()].orden
            val maxOrden = paquetes[indicesDia.last()].orden
            val rangoStr = if (minOrden == maxOrden) "paquete $minOrden" else "paquetes $minOrden–$maxOrden"
            val pesoTotalDia = indicesDia.sumOf { paquetes[it].peso }
            partes.add("Día $d: $rangoStr ($pesoTotalDia kg)")
        }
    }
    return partes.joinToString(" · ")
}
