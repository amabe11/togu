package mercadito.sedes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mercadito.animacion.ColoresAnimacion

/**
 * Pantalla principal del Módulo de Sedes (Logística de distribución y caminos mínimos).
 */
@Composable
fun PantallaSedes() {
    var grafo by remember { mutableStateOf<GrafoSedes?>(null) }
    var errorCarga by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Estados de cálculo de la ruta más corta (guardan ids de la BD, no posiciones)
    var origenSeleccionadoId by remember { mutableStateOf<Int?>(null) }
    var destinoSeleccionadoId by remember { mutableStateOf<Int?>(null) }
    var resultadoCalculo by remember { mutableStateOf<ResultadoCalculo?>(null) }

    // Pestaña derecha (0: Grafo, 1: Animación, 2: Matriz)
    var pestanaSeleccionada by remember { mutableStateOf(0) }

    // Estado del modo "Agregar Sede" mediante clic en el mapa
    var modoAgregarSede by remember { mutableStateOf(false) }
    var posNuevaSede by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var mostrarDialogoNombreSede by remember { mutableStateOf(false) }
    var nuevoNombreSedeText by remember { mutableStateOf("") }

    // Diálogos de edición y borrado
    var sedeARenombrar by remember { mutableStateOf<Sede?>(null) }
    var nuevoNombreRenombrar by remember { mutableStateOf("") }

    var sedeAEliminar by remember { mutableStateOf<Sede?>(null) }
    var rutaAEliminar by remember { mutableStateOf<Ruta?>(null) }

    // Formulario para agregar/actualizar ruta
    var rutaOrigenId by remember { mutableStateOf<Int?>(null) }
    var rutaDestinoId by remember { mutableStateOf<Int?>(null) }
    var rutaDistanciaText by remember { mutableStateOf("") }

    /**
     * Recarga el grafo desde la BD y deja el resto del estado coherente con él.
     *
     * Las listas del resultado (distancias, pasos de la animación) se indexan por posición
     * 0..V-1 del grafo con que se calcularon. Si se agrega o elimina una sede, esas posiciones
     * cambian y mostrar el resultado viejo leía fuera de la lista (la app se cerraba). Por eso
     * el resultado se vuelve a calcular con el grafo nuevo, y las selecciones que apuntan a una
     * sede que ya no existe se limpian.
     */
    fun cargarGrafoActual() {
        val nuevo = try {
            SedesRepositorio.cargarGrafo()
        } catch (e: Exception) {
            errorCarga = e.message ?: e.toString()
            scope.launch { snackbarHostState.showSnackbar("Error al cargar datos: ${e.message}") }
            return
        }
        errorCarga = null
        grafo = nuevo

        val ids = nuevo.sedes.map { it.id }.toSet()
        if (origenSeleccionadoId !in ids) origenSeleccionadoId = null
        if (destinoSeleccionadoId !in ids) destinoSeleccionadoId = null
        if (rutaOrigenId !in ids) rutaOrigenId = null
        if (rutaDestinoId !in ids) rutaDestinoId = null
        resultadoCalculo = resultadoCalculo?.let { calcularRuta(nuevo, it.origenId, it.destinoId) }
    }

    LaunchedEffect(Unit) {
        cargarGrafoActual()
    }

    val g = grafo

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (g == null) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                val error = errorCarga
                if (error == null) {
                    Text("Cargando grafo de sedes...")
                } else {
                    // Sin esto, un error al leer la BD dejaba la pantalla en "Cargando..." para siempre.
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("No se pudieron cargar las sedes: $error", color = MaterialTheme.colorScheme.error)
                        Button(onClick = { cargarGrafoActual() }) { Text("Reintentar") }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ==========================================
                // COLUMNA IZQUIERDA (~35%): GESTIÓN Y CÁLCULO
                // ==========================================
                Column(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Sedes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

                    // --- SECCIÓN 1: SEDES ---
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Sedes (${g.sedes.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = {
                                        modoAgregarSede = !modoAgregarSede
                                    }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (modoAgregarSede) "Cancelar" else "Agregar sede")
                                }
                            }

                            if (modoAgregarSede) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ColoresAnimacion.PARCIAL.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                        .border(1.dp, ColoresAnimacion.PARCIAL, RoundedCornerShape(6.dp))
                                        .padding(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = ColoresAnimacion.ACTUAL)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "Haz clic sobre el mapa para ubicar la nueva sede.",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            HorizontalDivider()

                            // Lista de sedes
                            for (sede in g.sedes) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(sede.nombre, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Row {
                                        IconButton(onClick = {
                                            sedeARenombrar = sede
                                            nuevoNombreRenombrar = sede.nombre
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Renombrar", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(onClick = {
                                            sedeAEliminar = sede
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- SECCIÓN 2: RUTAS ---
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Rutas (${g.rutas.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            // Formulario para agregar/actualizar ruta
                            Text("Agregar o modificar ruta:", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                SelectorSede(
                                    etiqueta = "Sede A",
                                    sedes = g.sedes,
                                    seleccionadoId = rutaOrigenId,
                                    onSeleccionar = { rutaOrigenId = it },
                                    modifier = Modifier.weight(1f)
                                )
                                SelectorSede(
                                    etiqueta = "Sede B",
                                    sedes = g.sedes,
                                    seleccionadoId = rutaDestinoId,
                                    onSeleccionar = { rutaDestinoId = it },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = rutaDistanciaText,
                                onValueChange = { rutaDistanciaText = it },
                                label = { Text("Distancia (km)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val orig = rutaOrigenId
                                    val dest = rutaDestinoId
                                    val distVal = rutaDistanciaText.toIntOrNull()

                                    if (orig == null || dest == null) {
                                        scope.launch { snackbarHostState.showSnackbar("Selecciona ambas sedes") }
                                        return@Button
                                    }
                                    if (orig == dest) {
                                        scope.launch { snackbarHostState.showSnackbar("Las sedes deben ser distintas") }
                                        return@Button
                                    }
                                    if (distVal == null || distVal <= 0) {
                                        scope.launch { snackbarHostState.showSnackbar("Ingresa una distancia entera > 0") }
                                        return@Button
                                    }

                                    try {
                                        SedesRepositorio.agregarRuta(orig, dest, distVal)
                                        cargarGrafoActual()
                                        rutaDistanciaText = ""
                                        scope.launch { snackbarHostState.showSnackbar("Ruta guardada exitosamente") }
                                    } catch (e: Exception) {
                                        scope.launch { snackbarHostState.showSnackbar("Error: ${e.message}") }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Guardar ruta")
                            }

                            HorizontalDivider()

                            // Lista de rutas existentes
                            for (ruta in g.rutas) {
                                val sOrig = g.sedes.find { it.id == ruta.origenId }?.nombre ?: "ID ${ruta.origenId}"
                                val sDest = g.sedes.find { it.id == ruta.destinoId }?.nombre ?: "ID ${ruta.destinoId}"

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("$sOrig — $sDest: ${ruta.distancia} km", style = MaterialTheme.typography.bodySmall)
                                    IconButton(onClick = { rutaAEliminar = ruta }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar Ruta", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }

                    // --- SECCIÓN 3: RUTA MÁS CORTA ---
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Ruta más corta (Dijkstra)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                SelectorSede(
                                    etiqueta = "Origen",
                                    sedes = g.sedes,
                                    seleccionadoId = origenSeleccionadoId,
                                    onSeleccionar = { origenSeleccionadoId = it },
                                    modifier = Modifier.weight(1f)
                                )
                                SelectorSede(
                                    etiqueta = "Destino",
                                    sedes = g.sedes,
                                    seleccionadoId = destinoSeleccionadoId,
                                    onSeleccionar = { destinoSeleccionadoId = it },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Button(
                                onClick = {
                                    val origId = origenSeleccionadoId
                                    val destId = destinoSeleccionadoId
                                    if (origId == null || destId == null) {
                                        scope.launch { snackbarHostState.showSnackbar("Selecciona origen y destino") }
                                        return@Button
                                    }

                                    val resultado = calcularRuta(g, origId, destId)
                                    if (resultado == null) {
                                        scope.launch { snackbarHostState.showSnackbar("La sede elegida ya no existe") }
                                        return@Button
                                    }
                                    resultadoCalculo = resultado
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Calcular")
                            }

                            val res = resultadoCalculo
                            if (res != null) {
                                HorizontalDivider()
                                val sOrigenNom = g.sedes.find { it.id == res.origenId }?.nombre ?: ""
                                val sDestinoNom = g.sedes.find { it.id == res.destinoId }?.nombre ?: ""

                                if (res.distanciaTotal == Int.MAX_VALUE || res.caminoNodos.isEmpty()) {
                                    Text("No existe ruta entre $sOrigenNom y $sDestinoNom", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                } else {
                                    Text(
                                        "$sOrigenNom → $sDestinoNom: ${res.distanciaTotal} km",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ColoresAnimacion.ACEPTADO,
                                        fontWeight = FontWeight.Bold
                                    )

                                    val cadenaNombres = res.caminoNodos.joinToString(" → ") { g.sedes[it].nombre }
                                    Text(cadenaNombres, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)

                                    HorizontalDivider()

                                    // Tabla "Distancias desde el origen"
                                    Text("Distancias desde $sOrigenNom:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Sede", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f))
                                            Text("Distancia", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                            Text("Predecesor", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f))
                                        }
                                        HorizontalDivider()
                                        for (i in g.sedes.indices) {
                                            val dVal = res.distancias[i]
                                            val dTexto = if (dVal == Int.MAX_VALUE) "∞" else "$dVal km"
                                            val pIdx = res.predecesores[i]
                                            val pTexto = if (pIdx == -1) "-" else g.sedes[pIdx].nombre

                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(g.sedes[i].nombre, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f))
                                                Text(dTexto, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                                Text(pTexto, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // COLUMNA DERECHA (~65%): LIENZO Y PESTAÑAS
                // ==========================================
                Column(
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxHeight()
                ) {
                    PrimaryTabRow(selectedTabIndex = pestanaSeleccionada) {
                        Tab(
                            selected = pestanaSeleccionada == 0,
                            onClick = { pestanaSeleccionada = 0 },
                            text = { Text("Grafo") }
                        )
                        Tab(
                            selected = pestanaSeleccionada == 1,
                            onClick = { pestanaSeleccionada = 1 },
                            text = { Text("Animación") }
                        )
                        Tab(
                            selected = pestanaSeleccionada == 2,
                            onClick = { pestanaSeleccionada = 2 },
                            text = { Text("Matriz") }
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        when (pestanaSeleccionada) {
                            0 -> {
                                val res = resultadoCalculo
                                VistaGrafo(
                                    grafo = g,
                                    modifier = Modifier.fillMaxSize(),
                                    colorNodo = { idx ->
                                        if (res?.caminoNodos?.contains(idx) == true) {
                                            ColoresAnimacion.CAMINO
                                        } else {
                                            ColoresAnimacion.INACTIVO
                                        }
                                    },
                                    colorArista = { a, b ->
                                        if (res?.caminoAristas?.contains(Pair(a, b)) == true) {
                                            ColoresAnimacion.CAMINO
                                        } else {
                                            ColoresAnimacion.INACTIVO
                                        }
                                    },
                                    grosorArista = { a, b ->
                                        if (res?.caminoAristas?.contains(Pair(a, b)) == true) {
                                            6f
                                        } else {
                                            3f
                                        }
                                    },
                                    etiquetaNodo = { idx ->
                                        if (res != null) {
                                            val dVal = res.distancias[idx]
                                            if (dVal == Int.MAX_VALUE) "d = ∞" else "d = $dVal km"
                                        } else {
                                            null
                                        }
                                    },
                                    nodoResaltado = if (res != null && res.caminoNodos.isNotEmpty()) res.caminoNodos.last() else null,
                                    onClickVacio = { x, y ->
                                        if (modoAgregarSede) {
                                            posNuevaSede = Pair(x, y)
                                            nuevoNombreSedeText = ""
                                            mostrarDialogoNombreSede = true
                                        }
                                    },
                                    onArrastrarNodo = { idx, x, y ->
                                        try {
                                            val s = g.sedes[idx]
                                            SedesRepositorio.moverSede(s.id, x, y)
                                            cargarGrafoActual()
                                        } catch (e: Exception) {
                                            scope.launch { snackbarHostState.showSnackbar("Error al mover: ${e.message}") }
                                        }
                                    }
                                )
                            }
                            1 -> {
                                val res = resultadoCalculo
                                ConAltoMinimo { modificador ->
                                    VistaDijkstra(
                                        grafo = g,
                                        origenSedeId = res?.origenId,
                                        pasos = res?.pasos ?: emptyList(),
                                        caminoFinal = res?.caminoNodos ?: emptyList(),
                                        modifier = modificador
                                    )
                                }
                            }
                            2 -> {
                                ConAltoMinimo { modificador ->
                                    VistaMatriz(
                                        grafo = g,
                                        onVerAnimacion = { origenId, destinoId ->
                                            // La celda elegida (origen, destino) pasa a ser el cálculo actual.
                                            val resultado = calcularRuta(g, origenId, destinoId)
                                            if (resultado != null) {
                                                origenSeleccionadoId = origenId
                                                destinoSeleccionadoId = destinoId
                                                resultadoCalculo = resultado
                                                pestanaSeleccionada = 1
                                            }
                                        },
                                        modifier = modificador
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIÁLOGO: AGREGAR NUEVA SEDE ---
    if (mostrarDialogoNombreSede && posNuevaSede != null) {
        AlertDialog(
            onDismissRequest = {
                mostrarDialogoNombreSede = false
                modoAgregarSede = false
            },
            title = { Text("Nueva Sede") },
            text = {
                Column {
                    Text("Ingresa el nombre para la sede en la posición elegida:")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nuevoNombreSedeText,
                        onValueChange = { nuevoNombreSedeText = it },
                        label = { Text("Nombre de la sede") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nom = nuevoNombreSedeText.trim()
                        val pos = posNuevaSede
                        if (nom.isNotEmpty() && pos != null) {
                            try {
                                SedesRepositorio.agregarSede(nom, pos.first, pos.second)
                                cargarGrafoActual()
                                scope.launch { snackbarHostState.showSnackbar("Sede '$nom' agregada correctamente") }
                            } catch (e: Exception) {
                                scope.launch { snackbarHostState.showSnackbar("Error al agregar sede: ${e.message}") }
                            }
                        }
                        mostrarDialogoNombreSede = false
                        modoAgregarSede = false
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarDialogoNombreSede = false
                        modoAgregarSede = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // --- DIÁLOGO: RENOMBRAR SEDE ---
    val sRenombrar = sedeARenombrar
    if (sRenombrar != null) {
        AlertDialog(
            onDismissRequest = { sedeARenombrar = null },
            title = { Text("Renombrar Sede") },
            text = {
                Column {
                    Text("Nuevo nombre para ${sRenombrar.nombre}:")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nuevoNombreRenombrar,
                        onValueChange = { nuevoNombreRenombrar = it },
                        label = { Text("Nombre") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nom = nuevoNombreRenombrar.trim()
                        if (nom.isNotEmpty()) {
                            try {
                                SedesRepositorio.renombrarSede(sRenombrar.id, nom)
                                cargarGrafoActual()
                                scope.launch { snackbarHostState.showSnackbar("Sede renombrada a '$nom'") }
                            } catch (e: Exception) {
                                scope.launch { snackbarHostState.showSnackbar("Error al renombrar: ${e.message}") }
                            }
                        }
                        sedeARenombrar = null
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { sedeARenombrar = null }) { Text("Cancelar") }
            }
        )
    }

    // --- DIÁLOGO: ELIMINAR SEDE ---
    val sEliminar = sedeAEliminar
    if (sEliminar != null) {
        AlertDialog(
            onDismissRequest = { sedeAEliminar = null },
            title = { Text("Eliminar Sede") },
            text = { Text("¿Estás seguro de eliminar '${sEliminar.nombre}'? Se borrarán automáticamente todas sus rutas conectadas.") },
            confirmButton = {
                Button(
                    onClick = {
                        try {
                            SedesRepositorio.eliminarSede(sEliminar.id)
                            cargarGrafoActual()
                            scope.launch { snackbarHostState.showSnackbar("Sede eliminada correctamente") }
                        } catch (e: Exception) {
                            scope.launch { snackbarHostState.showSnackbar("Error al eliminar sede: ${e.message}") }
                        }
                        sedeAEliminar = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { sedeAEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    // --- DIÁLOGO: ELIMINAR RUTA ---
    val rEliminar = rutaAEliminar
    if (rEliminar != null) {
        AlertDialog(
            onDismissRequest = { rutaAEliminar = null },
            title = { Text("Eliminar Ruta") },
            text = { Text("¿Deseas eliminar la ruta de ${rEliminar.distancia} km?") },
            confirmButton = {
                Button(
                    onClick = {
                        try {
                            SedesRepositorio.eliminarRuta(rEliminar.id)
                            cargarGrafoActual()
                            scope.launch { snackbarHostState.showSnackbar("Ruta eliminada") }
                        } catch (e: Exception) {
                            scope.launch { snackbarHostState.showSnackbar("Error al eliminar ruta: ${e.message}") }
                        }
                        rutaAEliminar = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { rutaAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

/**
 * Da a [contenido] todo el alto disponible, pero nunca menos de [altoMinimo]; si la ventana es
 * más baja, la pestaña se desplaza con la rueda del mouse.
 *
 * Sin esto, en una ventana baja la leyenda, el panel de la cola y los controles se comían el alto
 * y el lienzo del grafo quedaba de unos 140 px, con las sedes dibujadas unas encima de otras.
 */
@Composable
private fun ConAltoMinimo(
    altoMinimo: Dp = 660.dp,
    contenido: @Composable (Modifier) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val alto = maxOf(maxHeight, altoMinimo)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            contenido(Modifier.fillMaxWidth().height(alto))
        }
    }
}

/** Componente de selector desplegable (Dropdown) de sedes. */
@Composable
private fun SelectorSede(
    etiqueta: String,
    sedes: List<Sede>,
    seleccionadoId: Int?,
    onSeleccionar: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    val nombreSeleccionado = sedes.find { it.id == seleccionadoId }?.nombre ?: etiqueta

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expandido = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(nombreSeleccionado, maxLines = 1)
        }
        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            for (s in sedes) {
                DropdownMenuItem(
                    text = { Text(s.nombre) },
                    onClick = {
                        onSeleccionar(s.id)
                        expandido = false
                    }
                )
            }
        }
    }
}

