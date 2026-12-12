package mercadito.inventario

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Estado y lógica de la pantalla de Inventario, separados de la UI para poder probarlos.
 *
 * Mantiene dos Segment Tree (suma y mínimo) sobre los stocks ordenados por posición:
 * - se RECONSTRUYEN solo cuando cambian las posiciones (agregar, eliminar o mover de categoría);
 * - en cada venta/reposición/ajuste se llama a `actualizar(pos, nuevoStock)` en O(log n),
 *   sin reconstruir: esa es justamente la gracia del segment tree.
 *
 * Todas las propiedades usan `mutableStateOf`, así la pantalla se redibuja sola cuando cambian.
 * Los métodos lanzan excepciones con mensajes en español; la pantalla los muestra en un Snackbar.
 */
class EstadoInventario {

    var estantes: List<Estante> by mutableStateOf(emptyList())
        private set
    var movimientos: List<Movimiento> by mutableStateOf(emptyList())
        private set
    var arbolSuma: SegmentTree by mutableStateOf(SegmentTree(emptyList(), Operacion.SUMA))
        private set
    var arbolMinimo: SegmentTree by mutableStateOf(SegmentTree(emptyList(), Operacion.MINIMO))
        private set

    var seleccionadoId: Int? by mutableStateOf(null)
    var rango: IntRange by mutableStateOf(0..0)
    var operacion: Operacion by mutableStateOf(Operacion.SUMA)

    /** Texto del último resultado de consulta, o null si no hay. */
    var resultado: String? by mutableStateOf(null)
        private set

    /** true si el resultado es un mínimo por debajo del umbral (hay que reponer). */
    var resultadoEsAlerta: Boolean by mutableStateOf(false)
        private set

    val estanteSeleccionado: Estante? get() = estantes.firstOrNull { it.id == seleccionadoId }

    /** Categorías en el orden en que aparecen en los estantes (cada una es un bloque contiguo). */
    val categorias: List<String> get() = estantes.map { it.categoria }.distinct()

    /** Lee todo de la BD y construye los árboles. Se llama al abrir la pantalla. */
    fun cargar() {
        estantes = InventarioRepositorio.listarEstantes()
        movimientos = InventarioRepositorio.listarMovimientos()
        if (estanteSeleccionado == null) seleccionadoId = null
        reconstruirArboles()
        resultado = null
    }

    fun agregar(categoria: String, producto: String, stock: Int) {
        val nuevo = InventarioRepositorio.agregarEstante(categoria, producto, stock)
        estantes = InventarioRepositorio.listarEstantes()
        seleccionadoId = nuevo.id
        reconstruirArboles() // cambió n: hay que reconstruir
    }

    fun editar(id: Int, categoria: String, producto: String) {
        val antes = estantes.first { it.id == id }
        InventarioRepositorio.editarEstante(id, categoria, producto)
        estantes = InventarioRepositorio.listarEstantes()
        movimientos = InventarioRepositorio.listarMovimientos() // el nombre del producto pudo cambiar
        // Si cambió de categoría, el estante se movió de posición y el arreglo del árbol cambió de orden.
        if (antes.categoria != categoria.trim()) reconstruirArboles()
    }

    fun eliminar(id: Int) {
        InventarioRepositorio.eliminarEstante(id)
        estantes = InventarioRepositorio.listarEstantes()
        movimientos = InventarioRepositorio.listarMovimientos()
        if (seleccionadoId == id) seleccionadoId = null
        reconstruirArboles() // cambió n: hay que reconstruir
    }

    /**
     * Venta, reposición o ajuste del estante seleccionado.
     * 1) guarda en la BD (transacción), 2) actualiza la hoja en los DOS árboles en O(log n),
     * 3) reemplaza ese estante en la lista para que la tabla se redibuje.
     * Devuelve el estante con su nuevo stock.
     */
    fun registrar(tipo: TipoMovimiento, cantidadTexto: String): Estante {
        val estante = estanteSeleccionado ?: throw IllegalArgumentException("Selecciona un estante")
        val cantidad = cantidadTexto.trim().toIntOrNull()
            ?: throw IllegalArgumentException("La cantidad debe ser un número entero")

        val actualizado = InventarioRepositorio.registrarMovimiento(estante.id, tipo, cantidad)

        arbolSuma.actualizar(actualizado.posicion, actualizado.stock)
        arbolMinimo.actualizar(actualizado.posicion, actualizado.stock)

        estantes = estantes.map { if (it.id == actualizado.id) actualizado else it }
        movimientos = InventarioRepositorio.listarMovimientos()
        if (resultado != null) consultar() // que el resultado mostrado no quede desactualizado
        return actualizado
    }

    /** Pone el rango de la consulta en el bloque de la categoría. */
    fun elegirCategoria(categoria: String) {
        InventarioRepositorio.rangoDeCategoria(categoria)?.let { rango = it }
    }

    /** Consulta [a, b] en el árbol de la operación elegida y arma el texto del resultado. */
    fun consultar(): Int {
        if (estantes.isEmpty()) throw IllegalArgumentException("No hay estantes para consultar")
        val a = rango.first
        val b = rango.last
        val etiquetaRango = if (a == b) "el estante $a" else "estantes $a–$b"
        return when (operacion) {
            Operacion.SUMA -> {
                val total = arbolSuma.consulta(a, b)
                resultado = "Stock total en $etiquetaRango: $total unidades"
                resultadoEsAlerta = false
                total
            }
            Operacion.MINIMO -> {
                val minimo = arbolMinimo.consulta(a, b)
                // El árbol da el valor; para nombrar el producto buscamos cuál estante lo tiene.
                val producto = estantes.subList(a, b + 1).first { it.stock == minimo }.producto
                resultadoEsAlerta = minimo < UMBRAL_REPONER
                resultado = "Stock mínimo en $etiquetaRango: $minimo ($producto)" +
                    if (resultadoEsAlerta) ". ¡Reponer!" else ""
                minimo
            }
        }
    }

    private fun reconstruirArboles() {
        val stocks = estantes.map { it.stock } // ya vienen ordenados por posición
        arbolSuma = SegmentTree(stocks, Operacion.SUMA)
        arbolMinimo = SegmentTree(stocks, Operacion.MINIMO)
        // El rango de consulta debe seguir dentro de 0..n-1.
        val ultimo = (estantes.size - 1).coerceAtLeast(0)
        val a = rango.first.coerceIn(0, ultimo)
        val b = rango.last.coerceIn(a, ultimo)
        rango = if (rango.isEmpty() || (a == 0 && b == 0)) 0..ultimo else a..b
        resultado = null
    }

    companion object {
        /** Por debajo de este stock se avisa que hay que reponer. */
        const val UMBRAL_REPONER = 10
    }
}
