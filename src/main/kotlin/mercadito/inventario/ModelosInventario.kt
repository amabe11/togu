package mercadito.inventario

/** Un estante del mercadito. `posicion` es su índice 0..N-1 en el arreglo del Segment Tree. */
data class Estante(
    val id: Int,
    val posicion: Int,
    val categoria: String,
    val producto: String,
    val stock: Int,
)

/** VENTA resta, REPOSICION suma y AJUSTE fija el stock a un valor (por ejemplo tras un conteo). */
enum class TipoMovimiento { VENTA, REPOSICION, AJUSTE }

/** Un registro del historial de movimientos de inventario. */
data class Movimiento(
    val id: Int,
    val estanteId: Int,
    val producto: String,
    val tipo: TipoMovimiento,
    val cantidad: Int,
    val stockResultante: Int,
    val fecha: String,
)
