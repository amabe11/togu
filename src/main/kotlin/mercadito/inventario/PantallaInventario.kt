package mercadito.inventario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mercadito.animacion.rememberControladorAnimacion
import kotlin.math.roundToInt

/**
 * Pantalla del módulo Inventario: a la izquierda los datos y las operaciones, a la derecha
 * (en A5) la animación del Segment Tree. La lógica vive en [EstadoInventario].
 */
@Composable
fun PantallaInventario() {
    val estado = remember { EstadoInventario() }
    val snackbar = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()

    /** Ejecuta una acción y, si falla, muestra el mensaje del error en el Snackbar. */
    fun intentar(accion: () -> Unit) {
        try {
            accion()
        } catch (e: Exception) {
            alcance.launch { snackbar.showSnackbar(e.message ?: "Ocurrió un error") }
        }
    }

    val controlador = rememberControladorAnimacion<PasoSegmentTree>()
    // true mientras la animación cargada es de una consulta: el resultado se muestra al final.
    var animandoConsulta by remember { mutableStateOf(false) }

    // Se relee la BD cada vez que se entra a la pantalla (por ejemplo, después de "Restaurar").
    LaunchedEffect(Unit) { intentar { estado.cargar() } }

    // Si los árboles se reconstruyen (cambió n o el orden), las fotos cargadas ya no corresponden.
    LaunchedEffect(estado.arbolSuma) {
        controlador.cargar(emptyList(), reproducir = false)
        animandoConsulta = false
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { relleno ->
        Row(
            modifier = Modifier.fillMaxSize().padding(relleno).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier.weight(0.36f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Inventario", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                SeccionEstantes(estado, ::intentar)
                SeccionMovimiento(estado) { tipo, cantidad ->
                    intentar {
                        // Guarda, actualiza los dos árboles y anima el árbol elegido.
                        controlador.cargar(estado.registrar(tipo, cantidad))
                        animandoConsulta = false
                    }
                }
                SeccionHistorial(estado)
                SeccionConsulta(
                    estado = estado,
                    intentar = ::intentar,
                    mostrarResultado = !animandoConsulta || controlador.esUltimo,
                    onConsultar = {
                        intentar {
                            controlador.cargar(estado.consultarConTraza())
                            animandoConsulta = true
                        }
                    },
                )
            }

            VistaSegmentTree(
                estado = estado,
                controlador = controlador,
                intentar = ::intentar,
                modifier = Modifier
                    .weight(0.64f)
                    .fillMaxHeight()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
            )
        }
    }
}

/** Tarjeta con título para cada sección de la columna izquierda. */
@Composable
private fun Seccion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            contenido()
        }
    }
}

// ---------------------------------------------------------------- Tabla de estantes

private const val PESO_POS = 0.12f
private const val PESO_CATEGORIA = 0.28f
private const val PESO_PRODUCTO = 0.42f
private const val PESO_STOCK = 0.18f

@Composable
private fun SeccionEstantes(estado: EstadoInventario, intentar: (() -> Unit) -> Unit) {
    var dialogoAgregar by remember { mutableStateOf(false) }
    var dialogoEditar by remember { mutableStateOf(false) }
    var dialogoEliminar by remember { mutableStateOf(false) }
    val seleccionado = estado.estanteSeleccionado

    Seccion("Estantes") {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            Encabezado("Pos.", PESO_POS)
            Encabezado("Categoría", PESO_CATEGORIA)
            Encabezado("Producto", PESO_PRODUCTO)
            Encabezado("Stock", PESO_STOCK)
        }
        HorizontalDivider()
        for (e in estado.estantes) {
            val elegido = e.id == estado.seleccionadoId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (elegido) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(6.dp),
                    )
                    .clickable { estado.seleccionadoId = if (elegido) null else e.id }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Celda(e.posicion.toString(), PESO_POS)
                Celda(e.categoria, PESO_CATEGORIA)
                Celda(e.producto, PESO_PRODUCTO)
                val bajo = e.stock < EstadoInventario.UMBRAL_REPONER
                Text(
                    e.stock.toString(),
                    modifier = Modifier.weight(PESO_STOCK),
                    color = if (bajo) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (bajo) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
        if (estado.estantes.isEmpty()) {
            Text("No hay estantes. Agrega uno.", color = MaterialTheme.colorScheme.outline)
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { dialogoAgregar = true }) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Agregar")
            }
            OutlinedButton(onClick = { dialogoEditar = true }, enabled = seleccionado != null) {
                Icon(Icons.Filled.Edit, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Editar")
            }
            OutlinedButton(onClick = { dialogoEliminar = true }, enabled = seleccionado != null) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Eliminar")
            }
        }
    }

    if (dialogoAgregar) {
        DialogoEstante(
            titulo = "Agregar estante",
            categorias = estado.categorias,
            conStock = true,
            onCancelar = { dialogoAgregar = false },
            onConfirmar = { categoria, producto, stock ->
                intentar {
                    estado.agregar(categoria, producto, stock ?: 0)
                    dialogoAgregar = false
                }
            },
        )
    }
    if (dialogoEditar && seleccionado != null) {
        DialogoEstante(
            titulo = "Editar estante",
            categorias = estado.categorias,
            conStock = false,
            categoriaInicial = seleccionado.categoria,
            productoInicial = seleccionado.producto,
            onCancelar = { dialogoEditar = false },
            onConfirmar = { categoria, producto, _ ->
                intentar {
                    estado.editar(seleccionado.id, categoria, producto)
                    dialogoEditar = false
                }
            },
        )
    }
    if (dialogoEliminar && seleccionado != null) {
        AlertDialog(
            onDismissRequest = { dialogoEliminar = false },
            title = { Text("¿Eliminar estante?") },
            text = { Text("Se eliminará \"${seleccionado.producto}\" (posición ${seleccionado.posicion}) y su historial. Los estantes siguientes se correrán una posición.") },
            confirmButton = {
                TextButton(onClick = {
                    intentar { estado.eliminar(seleccionado.id) }
                    dialogoEliminar = false
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { dialogoEliminar = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Encabezado(texto: String, peso: Float) {
    Text(
        texto,
        modifier = Modifier.weight(peso),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Celda(texto: String, peso: Float) {
    Text(texto, modifier = Modifier.weight(peso), maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** Diálogo para agregar o editar. Valida antes de habilitar "Guardar". */
@Composable
private fun DialogoEstante(
    titulo: String,
    categorias: List<String>,
    conStock: Boolean,
    onCancelar: () -> Unit,
    onConfirmar: (categoria: String, producto: String, stock: Int?) -> Unit,
    categoriaInicial: String = "",
    productoInicial: String = "",
) {
    var categoria by remember { mutableStateOf(categoriaInicial) }
    var producto by remember { mutableStateOf(productoInicial) }
    var stockTexto by remember { mutableStateOf("") }

    val errorCategoria = if (categoria.isBlank()) "Escribe una categoría" else null
    val errorProducto = if (producto.isBlank()) "Escribe el producto" else null
    val stock = stockTexto.trim().toIntOrNull()
    val errorStock = when {
        !conStock -> null
        stock == null -> "Debe ser un número entero"
        stock < 0 -> "No puede ser negativo"
        else -> null
    }
    val valido = errorCategoria == null && errorProducto == null && errorStock == null

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = categoria,
                    onValueChange = { categoria = it },
                    label = { Text("Categoría") },
                    isError = errorCategoria != null,
                    supportingText = { errorCategoria?.let { Text(it) } },
                    singleLine = true,
                )
                // Atajos: tocar una categoría existente la escribe (así no se crean "Lacteos" y "Lácteos").
                if (categorias.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in categorias) SuggestionChip(onClick = { categoria = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(
                    value = producto,
                    onValueChange = { producto = it },
                    label = { Text("Producto") },
                    isError = errorProducto != null,
                    supportingText = { errorProducto?.let { Text(it) } },
                    singleLine = true,
                )
                if (conStock) {
                    OutlinedTextField(
                        value = stockTexto,
                        onValueChange = { stockTexto = it },
                        label = { Text("Stock inicial") },
                        isError = errorStock != null,
                        supportingText = { errorStock?.let { Text(it) } },
                        singleLine = true,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirmar(categoria, producto, stock) }, enabled = valido) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } },
    )
}

// ---------------------------------------------------------------- Movimientos

/** [onRegistrar] recibe el tipo y el texto de la cantidad; la pantalla guarda y anima. */
@Composable
private fun SeccionMovimiento(estado: EstadoInventario, onRegistrar: (TipoMovimiento, String) -> Unit) {
    var cantidad by remember { mutableStateOf("") }
    val seleccionado = estado.estanteSeleccionado

    Seccion("Movimiento del estante seleccionado") {
        Text(
            if (seleccionado == null) "Selecciona un estante en la tabla."
            else "${seleccionado.producto} (pos. ${seleccionado.posicion}) · stock actual ${seleccionado.stock}",
            color = if (seleccionado == null) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
        )
        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it },
            label = { Text("Cantidad") },
            singleLine = true,
            enabled = seleccionado != null,
            modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((tipo, texto) in listOf(
                TipoMovimiento.VENTA to "Vender",
                TipoMovimiento.REPOSICION to "Reponer",
                TipoMovimiento.AJUSTE to "Ajustar",
            )) {
                Button(
                    onClick = { onRegistrar(tipo, cantidad) },
                    enabled = seleccionado != null,
                    colors = if (tipo == TipoMovimiento.VENTA) ButtonDefaults.buttonColors()
                    else ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                ) { Text(texto) }
            }
        }
    }
}

@Composable
private fun SeccionHistorial(estado: EstadoInventario) {
    Seccion("Últimos movimientos") {
        if (estado.movimientos.isEmpty()) {
            Text("Todavía no hay movimientos.", color = MaterialTheme.colorScheme.outline)
        }
        for (m in estado.movimientos) {
            val cambio = when (m.tipo) {
                TipoMovimiento.VENTA -> "Venta −${m.cantidad}"
                TipoMovimiento.REPOSICION -> "Reposición +${m.cantidad}"
                TipoMovimiento.AJUSTE -> "Ajuste a ${m.cantidad}"
            }
            Text(
                "${m.fecha} · $cambio · ${m.producto} → stock ${m.stockResultante}",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

// ---------------------------------------------------------------- Consulta por rango

/** El resultado se oculta mientras se anima la consulta y aparece al llegar al último paso. */
@Composable
private fun SeccionConsulta(
    estado: EstadoInventario,
    intentar: (() -> Unit) -> Unit,
    mostrarResultado: Boolean,
    onConsultar: () -> Unit,
) {
    val n = estado.estantes.size
    val rango = estado.rango

    Seccion("Consulta por rango") {
        if (n == 0) {
            Text("No hay estantes.", color = MaterialTheme.colorScheme.outline)
            return@Seccion
        }
        if (n > 1) {
            RangeSlider(
                value = rango.first.toFloat()..rango.last.toFloat(),
                onValueChange = { v -> estado.rango = v.start.roundToInt()..v.endInclusive.roundToInt() },
                valueRange = 0f..(n - 1).toFloat(),
                steps = (n - 2).coerceAtLeast(0), // una marca por cada posición intermedia
            )
            // Etiquetas de posición debajo del slider.
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                for (i in 0 until n) {
                    Text(
                        "$i",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (i in rango) FontWeight.Bold else FontWeight.Normal,
                        color = if (i in rango) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
        val desde = estado.estantes.getOrNull(rango.first)?.producto ?: ""
        val hasta = estado.estantes.getOrNull(rango.last)?.producto ?: ""
        Text("Rango [${rango.first}, ${rango.last}]: $desde → $hasta", style = MaterialTheme.typography.bodyMedium)

        // Cada categoría es un bloque contiguo, así que es un rango que el árbol puede consultar.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (c in estado.categorias) {
                val bloque = estado.estantes.filter { it.categoria == c }.map { it.posicion }
                FilterChip(
                    selected = bloque.isNotEmpty() && rango == bloque.min()..bloque.max(),
                    onClick = { intentar { estado.elegirCategoria(c) } },
                    label = { Text(c) },
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SingleChoiceSegmentedButtonRow {
                Operacion.entries.forEachIndexed { i, op ->
                    SegmentedButton(
                        selected = estado.operacion == op,
                        onClick = { estado.operacion = op },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = Operacion.entries.size),
                    ) { Text(op.etiqueta) }
                }
            }
            Button(onClick = onConsultar) { Text("Consultar") }
        }

        estado.resultado?.takeIf { mostrarResultado }?.let {
            Text(
                it,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (estado.resultadoEsAlerta) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        }
    }
}
