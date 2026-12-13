package mercadito.sedes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mercadito.animacion.ColoresAnimacion

/**
 * Resultado completo del cálculo de la ruta más corta con Dijkstra.
 */
data class ResultadoCalculo(
    val origenId: Int,
    val destinoId: Int,
    val distancias: List<Int>,
    val predecesores: List<Int>,
    val caminoNodos: List<Int>,
    val caminoAristas: Set<Pair<Int, Int>>,
    val distanciaTotal: Int,
    val pasos: List<PasoDijkstra>
)

/**
 * Pantalla principal del Módulo de Sedes (Logística de distribución y caminos mínimos).
 */
@Composable
fun PantallaSedes() {
    var grafo by remember { mutableStateOf<GrafoSedes?>(null) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    fun cargarGrafoActual() {
        try {
            grafo = SedesRepositorio.cargarGrafo()
        } catch (e: Exception) {
            scope.launch { snackbarHostState.showSnapshot("Error al cargar datos: ${e.message}") }
        }
    }

    LaunchedEffect(Unit) {
        cargarGrafoActual()
    }

    // Estados de cálculo de la ruta más corta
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

    val g = grafo

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (g == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Cargando grafo de sedes...")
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
                                        scope.launch { snackbarHostState.showSnapshot("Selecciona ambas sedes") }
                                        return@Button
                                    }
                                    if (orig == dest) {
                                        scope.launch { snackbarHostState.showSnapshot("Las sedes deben ser distintas") }
                                        return@Button
                                    }
                                    if (distVal == null || distVal <= 0) {
                                        scope.launch { snackbarHostState.showSnapshot("Ingresa una distancia entera > 0") }
                                        return@Button
                                    }

                                    try {
                                        SedesRepositorio.agregarRuta(orig, dest, distVal)
                                        cargarGrafoActual()
                                        rutaDistanciaText = ""
                                        scope.launch { snackbarHostState.showSnapshot("Ruta guardada exitosamente") }
                                    } catch (e: Exception) {
                                        scope.launch { snackbarHostState.showSnapshot("Error: ${e.message}") }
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
                                        scope.launch { snackbarHostState.showSnapshot("Selecciona origen y destino") }
                                        return@Button
                                    }

                                    val idxOrig = g.indiceDe(origId)
                                    val idxDest = g.indiceDe(destId)

                                    val solver = Dijkstra(g.G, g.nombres)
                                    val pasos = mutableListOf<PasoDijkstra>()
                                    solver.dijkstra(idxOrig, pasos)

                                    val camino = solver.reconstruirCamino(idxDest)
                                    val distTot = solver.dist[idxDest]

                                    val aristasCamino = mutableSetOf<Pair<Int, Int>>()
                                    for (k in 0 until camino.size - 1) {
                                        val u = camino[k]
                                        val v = camino[k + 1]
                                        aristasCamino.add(Pair(u, v))
                                        aristasCamino.add(Pair(v, u))
                                    }

                                    resultadoCalculo = ResultadoCalculo(
                                        origenId = origId,
                                        destinoId = destId,
                                        distancias = solver.dist.toList(),
                                        predecesores = solver.p.toList(),
                                        caminoNodos = camino,
                                        caminoAristas = aristasCamino,
                                        distanciaTotal = distTot,
                                        pasos = pasos
                                    )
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
                    TabRow(selectedTabIndex = pestanaSeleccionada) {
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
                                            scope.launch { snackbarHostState.showSnapshot("Error al mover: ${e.message}") }
                                        }
                                    }
                                )
                            }
                            1 -> {
                                val res = resultadoCalculo
                                val pasos = res?.pasos ?: emptyList()
                                val origId = res?.origenId ?: g.sedes.firstOrNull()?.id
                                VistaDijkstra(
                                    grafo = g,
                                    origenSedeId = origId,
                                    pasos = pasos,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            2 -> {
                                VistaMatriz(
                                    grafo = g,
                                    onVerAnimacionDesdeSede = { sId ->
                                        origenSeleccionadoId = sId
                                        val idxOrig = g.indiceDe(sId)
                                        val solver = Dijkstra(g.G, g.nombres)
                                        val pasos = mutableListOf<PasoDijkstra>()
                                        solver.dijkstra(idxOrig, pasos)
                                        resultadoCalculo = ResultadoCalculo(
                                            origenId = sId,
                                            destinoId = destinoSeleccionadoId ?: sId,
                                            distancias = solver.dist.toList(),
                                            predecesores = solver.p.toList(),
                                            caminoNodos = solver.reconstruirCamino(destinoSeleccionadoId ?: sId),
                                            caminoAristas = emptySet(),
                                            distanciaTotal = solver.dist[destinoSeleccionadoId ?: sId],
                                            pasos = pasos
                                        )
                                        pestanaSeleccionada = 1
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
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
                                scope.launch { snackbarHostState.showSnapshot("Sede '$nom' agregada correctamente") }
                            } catch (e: Exception) {
                                scope.launch { snackbarHostState.showSnapshot("Error al agregar sede: ${e.message}") }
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
                                scope.launch { snackbarHostState.showSnapshot("Sede renombrada a '$nom'") }
                            } catch (e: Exception) {
                                scope.launch { snackbarHostState.showSnapshot("Error al renombrar: ${e.message}") }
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
                            resultadoCalculo = null
                            scope.launch { snackbarHostState.showSnapshot("Sede eliminada correctamente") }
                        } catch (e: Exception) {
                            scope.launch { snackbarHostState.showSnapshot("Error al eliminar sede: ${e.message}") }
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
                            resultadoCalculo = null
                            scope.launch { snackbarHostState.showSnapshot("Ruta eliminada") }
                        } catch (e: Exception) {
                            scope.launch { snackbarHostState.showSnapshot("Error al eliminar ruta: ${e.message}") }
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

private suspend fun SnackbarHostState.showSnapshot(message: String) {
    this.showSnackbar(message)
}
